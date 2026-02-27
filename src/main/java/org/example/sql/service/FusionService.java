package org.example.sql.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.example.sql.model.FusedData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FusionService {

    @Autowired
    private GaodeService gaodeService;

    public List<FusedData> fuseData(String keywords, String city) {
        List<FusedData> fusedDataList = new ArrayList<>();

        JSONObject gaodeResponse = gaodeService.searchPoi(keywords, city, 1, 20);

        if (gaodeResponse != null && "1".equals(gaodeResponse.getString("status"))) {
            JSONArray pois = gaodeResponse.getJSONArray("pois");
            if (pois != null && pois.size() > 0) {
                for (int i = 0; i < pois.size(); i++) {
                    JSONObject poi = pois.getJSONObject(i);
                    FusedData fusedData = new FusedData();
                    fusedData.setLocationName(poi.getString("name"));
                    fusedData.setAddress(poi.getString("address"));
                    fusedData.setLocation(poi.getString("location"));
                    fusedData.setType(poi.getString("type"));
                    fusedData.setTel(poi.getString("tel"));

                    FusedData.GeoInfo geoInfo = new FusedData.GeoInfo();
                    String location = poi.getString("location");
                    if (location != null && !location.isEmpty()) {
                        String[] locationArray = location.split(",");
                        if (locationArray.length >= 2) {
                            geoInfo.setLongitude(locationArray[0]);
                            geoInfo.setLatitude(locationArray[1]);

                            // 暂时注释掉Qweather相关代码
                            /*
                            QweatherResponse qweatherResponse = qweatherService.getRealTimeWeather(locationArray[0], locationArray[1]);
                            if (qweatherResponse != null && "200".equals(qweatherResponse.getCode()) && qweatherResponse.getNow() != null) {
                                FusedData.WeatherInfo weatherInfo = new FusedData.WeatherInfo();
                                weatherInfo.setTemperature(qweatherResponse.getNow().getTemp());
                                weatherInfo.setFeelsLike(qweatherResponse.getNow().getFeelsLike());
                                weatherInfo.setWeatherText(qweatherResponse.getNow().getText());
                                weatherInfo.setWeatherIcon(qweatherResponse.getNow().getIcon());
                                weatherInfo.setWindDirection(qweatherResponse.getNow().getWindDir());
                                weatherInfo.setWindScale(qweatherResponse.getNow().getWindScale());
                                weatherInfo.setHumidity(qweatherResponse.getNow().getHumidity());
                                weatherInfo.setUpdateTime(qweatherResponse.getUpdateTime());
                                fusedData.setWeatherInfo(weatherInfo);
                            }
                            */
                        }
                    }
                    geoInfo.setDistance(poi.getString("distance"));
                    geoInfo.setTypeCode(poi.getString("typecode"));
                    fusedData.setGeoInfo(geoInfo);

                    fusedDataList.add(fusedData);
                }
            }
        }

        return fusedDataList;
    }

    public FusedData fuseDataByLocation(String longitude, String latitude, String locationName) {
        FusedData fusedData = new FusedData();
        fusedData.setLocationName(locationName);
        fusedData.setLocation(longitude + "," + latitude);

        FusedData.GeoInfo geoInfo = new FusedData.GeoInfo();
        geoInfo.setLongitude(longitude);
        geoInfo.setLatitude(latitude);
        fusedData.setGeoInfo(geoInfo);

        // 暂时注释掉Qweather相关代码
        /*
        QweatherResponse qweatherResponse = qweatherService.getRealTimeWeather(longitude, latitude);
        if (qweatherResponse != null && "200".equals(qweatherResponse.getCode()) && qweatherResponse.getNow() != null) {
            FusedData.WeatherInfo weatherInfo = new FusedData.WeatherInfo();
            weatherInfo.setTemperature(qweatherResponse.getNow().getTemp());
            weatherInfo.setFeelsLike(qweatherResponse.getNow().getFeelsLike());
            weatherInfo.setWeatherText(qweatherResponse.getNow().getText());
            weatherInfo.setWeatherIcon(qweatherResponse.getNow().getIcon());
            weatherInfo.setWindDirection(qweatherResponse.getNow().getWindDir());
            weatherInfo.setWindScale(qweatherResponse.getNow().getWindScale());
            weatherInfo.setHumidity(qweatherResponse.getNow().getHumidity());
            weatherInfo.setUpdateTime(qweatherResponse.getUpdateTime());
            fusedData.setWeatherInfo(weatherInfo);
        }
        */

        return fusedData;
    }

    public Object getDrivingRoute(String origin, String destination, Integer strategy, String waypoints) {
        return gaodeService.drivingRoute(origin, destination, waypoints, null, null, strategy != null ? strategy.toString() : null);
    }

    /**
     * 融合高德和百度天气数据
     * @param city 城市名称或编码
     * @return FusedData.WeatherInfo 融合后的天气信息
     */
    public FusedData.WeatherInfo fuseWeatherData(String city) {
        FusedData.WeatherInfo weatherInfo = new FusedData.WeatherInfo();
        
        try {
            // 1. 获取高德天气数据
            JSONObject gaodeWeather = gaodeService.weatherInfo(city, "base");
            JSONObject baiduWeather = null;
            
            // 2. 尝试获取百度天气数据（需要district_id，这里简化处理）
            try {
                // 假设city是district_id格式
                baiduWeather = gaodeService.baiduWeatherInfo(city, "now");
            } catch (Exception e) {
                // 百度天气获取失败，继续使用高德数据
                System.err.println("获取百度天气失败: " + e.getMessage());
            }
            
            // 3. 融合数据
            if (gaodeWeather != null && "1".equals(gaodeWeather.getString("status"))) {
                JSONArray lives = gaodeWeather.getJSONArray("lives");
                if (lives != null && lives.size() > 0) {
                    JSONObject live = lives.getJSONObject(0);
                    // 温度：优先使用高德数据
                    weatherInfo.setTemperature(live.getString("temperature"));
                    // 天气状况：优先使用高德数据
                    weatherInfo.setWeatherText(live.getString("weather"));
                    // 风向：优先使用高德数据
                    weatherInfo.setWindDirection(live.getString("winddirection"));
                    // 风力：优先使用高德数据
                    weatherInfo.setWindScale(live.getString("windpower"));
                    // 湿度：优先使用高德数据
                    weatherInfo.setHumidity(live.getString("humidity"));
                    // 更新时间：使用高德数据
                    weatherInfo.setUpdateTime(live.getString("reporttime"));
                }
            }
            
            // 4. 补充百度天气数据
            if (baiduWeather != null && baiduWeather.getInteger("status") == 0) {
                JSONObject result = baiduWeather.getJSONObject("result");
                if (result != null) {
                    JSONObject now = result.getJSONObject("now");
                    if (now != null) {
                        // 体感温度：使用百度数据
                        if (now.containsKey("feels_like")) {
                            weatherInfo.setFeelsLike(now.getString("feels_like"));
                        }
                        // 天气图标：使用百度数据
                        if (now.containsKey("icon")) {
                            weatherInfo.setWeatherIcon(now.getString("icon"));
                        }
                        // 如果高德数据缺失，使用百度数据补充
                        if (weatherInfo.getTemperature() == null && now.containsKey("temp")) {
                            weatherInfo.setTemperature(now.getString("temp"));
                        }
                        if (weatherInfo.getWeatherText() == null && now.containsKey("text")) {
                            weatherInfo.setWeatherText(now.getString("text"));
                        }
                        if (weatherInfo.getWindDirection() == null && now.containsKey("wind_dir")) {
                            weatherInfo.setWindDirection(now.getString("wind_dir"));
                        }
                        if (weatherInfo.getWindScale() == null && now.containsKey("wind_scale")) {
                            weatherInfo.setWindScale(now.getString("wind_scale"));
                        }
                    }
                }
            }
            
        } catch (Exception e) {
            System.err.println("融合天气数据异常: " + e.getMessage());
            e.printStackTrace();
        }
        
        return weatherInfo;
    }

    /**
     * 通过城市名称搜索并获取融合天气数据
     * @param cityName 城市名称
     * @return FusedData 包含融合天气数据的位置信息
     */
    public FusedData searchCityWithWeather(String cityName) {
        FusedData fusedData = new FusedData();
        
        try {
            // 1. 通过POI搜索获取城市信息
            JSONObject poiResult = gaodeService.searchPoi(cityName, null, 1, 1);
            if (poiResult != null && "1".equals(poiResult.getString("status"))) {
                JSONArray pois = poiResult.getJSONArray("pois");
                if (pois != null && pois.size() > 0) {
                    JSONObject poi = pois.getJSONObject(0);
                    fusedData.setLocationName(poi.getString("name"));
                    fusedData.setAddress(poi.getString("address"));
                    fusedData.setLocation(poi.getString("location"));
                    
                    // 2. 获取城市编码
                    String citycode = poi.getString("citycode");
                    if (citycode != null && !citycode.isEmpty()) {
                        // 3. 获取融合天气数据
                        FusedData.WeatherInfo weatherInfo = fuseWeatherData(citycode);
                        fusedData.setWeatherInfo(weatherInfo);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("搜索城市天气异常: " + e.getMessage());
            e.printStackTrace();
        }
        
        return fusedData;
    }
}
