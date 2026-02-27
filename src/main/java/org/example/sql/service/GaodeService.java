package org.example.sql.service;

import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * 高德地图服务类
 * 实现高德地图v3 API的驾车路径规划功能
 */
@Service
public class GaodeService {

    @Value("${api.gaode.baseUrl}")
    private String baseUrl;

    @Value("${api.gaode.key}")
    private String key;

    @Value("${api.baidu.baseUrl}")
    private String baiduBaseUrl;

    @Value("${api.baidu.ak}")
    private String baiduAk;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * 高德驾车路径规划
     * @param origin 起点经纬度，格式为"经度,纬度"
     * @param destination 终点经纬度，格式为"经度,纬度"
     * @return JSONObject 高德地图API响应
     */
    public JSONObject drivingRoute(String origin, String destination) {
        // 构建请求URL
        String url = baseUrl + "/v3/direction/driving?"
                + "key=" + key
                + "&origin=" + origin
                + "&destination=" + destination
                + "&extensions=all"
                + "&output=json";

        System.out.println("驾车规划请求URL: " + url);
        
        // 发送请求
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        
        // 解析响应
        if (response.getStatusCode().is2xxSuccessful()) {
            String responseBody = response.getBody();
            System.out.println("驾车规划响应: " + responseBody);
            return JSONObject.parseObject(responseBody);
        } else {
            System.err.println("驾车规划请求失败，状态码: " + response.getStatusCode());
            JSONObject error = new JSONObject();
            error.put("status", "0");
            error.put("info", "请求失败");
            error.put("infocode", "500");
            return error;
        }
    }

    /**
     * 高德驾车路径规划，支持途经点和避让区域
     * @param origin 起点经纬度，格式为"经度,纬度"
     * @param destination 终点经纬度，格式为"经度,纬度"
     * @param waypoints 途经点，格式为"经度,纬度;经度,纬度"
     * @param avoidPolygons 避让区域，格式为"经度,纬度;经度,纬度;经度,纬度;经度,纬度"
     * @param avoidRoad 避让道路，格式为"道路名称"
     * @param strategy 驾车策略，可选值：0（最快路线）、1（最短路线）、2（躲避拥堵）、3（不走高速）、4（高速优先）、5（躲避收费）、6（躲避拥堵和收费）
     * @return JSONObject 高德地图API响应
     */
    public JSONObject drivingRoute(String origin, String destination, String waypoints, String avoidPolygons, String avoidRoad, String strategy) {
        // 构建请求URL
        StringBuilder urlBuilder = new StringBuilder(baseUrl)
                .append("/v3/direction/driving?")
                .append("key=").append(key)
                .append("&origin=").append(origin)
                .append("&destination=").append(destination)
                .append("&extensions=all");

        // 添加途经点
        if (waypoints != null && !waypoints.isEmpty()) {
            urlBuilder.append("&waypoints=").append(waypoints);
        }

        // 添加避让区域
        if (avoidPolygons != null && !avoidPolygons.isEmpty()) {
            urlBuilder.append("&avoidpolygons=").append(avoidPolygons);
        }

        // 添加避让道路
        if (avoidRoad != null && !avoidRoad.isEmpty()) {
            urlBuilder.append("&avoidroad=").append(avoidRoad);
        }

        // 添加驾车策略
        if (strategy != null && !strategy.isEmpty()) {
            urlBuilder.append("&strategy=").append(strategy);
        }

        // 发送请求
        ResponseEntity<String> response = restTemplate.getForEntity(urlBuilder.toString(), String.class);
        
        // 解析响应
        if (response.getStatusCode().is2xxSuccessful()) {
            return JSONObject.parseObject(response.getBody());
        } else {
            JSONObject error = new JSONObject();
            error.put("status", "0");
            error.put("info", "请求失败");
            error.put("infocode", "500");
            return error;
        }
    }

    /**
     * 高德POI搜索
     * @param keywords 搜索关键词
     * @param city 城市名称
     * @param page 页码
     * @param offset 每页结果数
     * @return JSONObject 高德地图API响应
     */
    public JSONObject searchPoi(String keywords, String city, int page, int offset) {
        try {
            // 直接构建请求URL，不进行URL编码，因为RestTemplate会自动处理
            String url = baseUrl + "/v3/place/text?"
                    + "key=" + key
                    + "&keywords=" + keywords
                    + "&city=" + (city != null ? city : "")
                    + "&page=" + page
                    + "&offset=" + offset
                    + "&extensions=base"
                    + "&output=json";

            System.out.println("POI搜索请求URL: " + url);
            
            // 发送请求，使用默认请求头
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            
            // 解析响应
            if (response.getStatusCode().is2xxSuccessful()) {
                String responseBody = response.getBody();
                System.out.println("POI搜索响应: " + responseBody);
                return JSONObject.parseObject(responseBody);
            } else {
                System.err.println("POI搜索请求失败，状态码: " + response.getStatusCode());
                JSONObject error = new JSONObject();
                error.put("status", "0");
                error.put("info", "请求失败");
                error.put("infocode", "500");
                return error;
            }
        } catch (Exception e) {
            System.err.println("POI搜索异常: " + e.getMessage());
            e.printStackTrace();
            JSONObject error = new JSONObject();
            error.put("status", "0");
            error.put("info", "搜索异常: " + e.getMessage());
            error.put("infocode", "500");
            return error;
        }
    }

    /**
     * 高德逆地理编码
     * @param location 经纬度坐标，格式为"经度,纬度"
     * @param radius 查询POI的半径范围，单位：米
     * @param extensions 返回结果控制，可选值：base、all
     * @return JSONObject 高德地图API响应
     */
    public JSONObject regeo(String location, Integer radius, String extensions) {
        // 构建请求URL
        StringBuilder urlBuilder = new StringBuilder(baseUrl)
                .append("/v3/geocode/regeo?")
                .append("key=").append(key)
                .append("&location=").append(location);

        if (radius != null) {
            urlBuilder.append("&radius=").append(radius);
        }

        if (extensions != null) {
            urlBuilder.append("&extensions=").append(extensions);
        }

        // 发送请求
        ResponseEntity<String> response = restTemplate.getForEntity(urlBuilder.toString(), String.class);
        
        // 解析响应
        if (response.getStatusCode().is2xxSuccessful()) {
            return JSONObject.parseObject(response.getBody());
        } else {
            JSONObject error = new JSONObject();
            error.put("status", "0");
            error.put("info", "请求失败");
            error.put("infocode", "500");
            return error;
        }
    }

    // 请求限流相关变量
    private static final long MIN_REQUEST_INTERVAL = 2000; // 最小请求间隔（毫秒）
    private static long lastRequestTime = 0; // 上次请求时间
    
    /**
     * 高德静态地图
     * @param location 中心点经纬度，格式为"经度,纬度"
     * @param zoom 地图缩放级别，范围：3-19
     * @param size 地图尺寸，格式为"宽度*高度"
     * @param markers 标记点，格式为"markersStyle:location1;location2.."
     * @param paths 路线，格式为"pathsStyle:location1;location2.."
     * @return String 静态地图URL
     * @throws Exception 如果请求频率超过限制
     */
    public String staticMap(String location, Integer zoom, String size, String markers, String paths) throws Exception {
        // 检查请求频率
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastRequestTime < MIN_REQUEST_INTERVAL) {
            Thread.sleep(MIN_REQUEST_INTERVAL - (currentTime - lastRequestTime));
        }
        lastRequestTime = System.currentTimeMillis();
        
        // 构建请求URL
        StringBuilder urlBuilder = new StringBuilder(baseUrl)
                .append("/v3/staticmap?")
                .append("key=").append(key);

        if (location != null) {
            urlBuilder.append("&location=").append(location);
        }

        if (zoom != null) {
            urlBuilder.append("&zoom=").append(zoom);
        }

        if (size != null) {
            urlBuilder.append("&size=").append(size);
        }

        if (markers != null) {
            urlBuilder.append("&markers=").append(markers);
        }

        if (paths != null) {
            urlBuilder.append("&paths=").append(paths);
        }

        String url = urlBuilder.toString();
        System.out.println("生成的静态地图URL：" + url);
        return url;
    }

    /**
     * 高德天气查询
     * @param city 城市编码，输入城市的adcode
     * @param extensions 气象类型，可选值：base/all  base:返回实况天气  all:返回预报天气
     * @return JSONObject 高德地图API响应
     */
    public JSONObject weatherInfo(String city, String extensions) {
        // 构建请求URL
        StringBuilder urlBuilder = new StringBuilder(baseUrl)
                .append("/v3/weather/weatherInfo?")
                .append("key=").append(key)
                .append("&city=").append(city);

        if (extensions != null) {
            urlBuilder.append("&extensions=").append(extensions);
        }

        // 发送请求
        ResponseEntity<String> response = restTemplate.getForEntity(urlBuilder.toString(), String.class);
        
        // 解析响应
        if (response.getStatusCode().is2xxSuccessful()) {
            return JSONObject.parseObject(response.getBody());
        } else {
            JSONObject error = new JSONObject();
            error.put("status", "0");
            error.put("info", "请求失败");
            error.put("infocode", "500");
            return error;
        }
    }

    /**
     * 百度天气查询
     * @param districtId 区县ID，例如：130200
     * @param dataType 数据类型，可选值：now/all  now:返回实况天气  all:返回预报天气
     * @return JSONObject 百度地图API响应
     */
    public JSONObject baiduWeatherInfo(String districtId, String dataType) {
        // 构建请求URL
        StringBuilder urlBuilder = new StringBuilder(baiduBaseUrl)
                .append("/weather/v1/?")
                .append("district_id=").append(districtId)
                .append("&data_type=").append(dataType)
                .append("&ak=").append(baiduAk);

        // 发送请求
        ResponseEntity<String> response = restTemplate.getForEntity(urlBuilder.toString(), String.class);
        
        // 解析响应
        if (response.getStatusCode().is2xxSuccessful()) {
            return JSONObject.parseObject(response.getBody());
        } else {
            JSONObject error = new JSONObject();
            error.put("status", 1);
            error.put("message", "请求失败");
            return error;
        }
    }
}
