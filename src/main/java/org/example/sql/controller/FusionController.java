package org.example.sql.controller;

import com.alibaba.fastjson.JSONObject;
import org.example.sql.model.FusedData;
import org.example.sql.service.FusionService;
import org.example.sql.service.GaodeBicyclingService;
import org.example.sql.service.GaodeService;
import org.example.sql.service.GaodeTransitService;
import org.example.sql.service.GaodeWalkingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 融合数据控制器
 * 提供多源数据融合的RESTful接口
 */
@Controller
@RequestMapping("/fusion")
public class FusionController {

    @Autowired
    private GaodeService gaodeService;

    @Autowired
    private GaodeWalkingService gaodeWalkingService;

    @Autowired
    private GaodeTransitService gaodeTransitService;

    @Autowired
    private GaodeBicyclingService gaodeBicyclingService;

    @Autowired
    private FusionService fusionService;

    /**
     * 获取驾车路径规划
     * @param origin 起点经纬度，格式为"经度,纬度"
     * @param destination 终点经纬度，格式为"经度,纬度"
     * @param waypoints 途经点，格式为"经度,纬度;经度,纬度"
     * @param avoidPolygons 避让区域，格式为"经度,纬度;经度,纬度;经度,纬度;经度,纬度"
     * @param avoidRoad 避让道路，格式为"道路名称"
     * @param strategy 驾车策略，可选值：0（最快路线）、1（最短路线）、2（躲避拥堵）、3（不走高速）、4（高速优先）、5（躲避收费）、6（躲避拥堵和收费）
     * @return Map<String, Object> 包含驾车路径规划信息的响应
     */
    @GetMapping("/driving")
    @ResponseBody
    public Map<String, Object> getDrivingRoute(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam(required = false) String waypoints,
            @RequestParam(required = false) String avoidPolygons,
            @RequestParam(required = false) String avoidRoad,
            @RequestParam(required = false, defaultValue = "0") String strategy) {

        Map<String, Object> result = new HashMap<>();

        try {
            JSONObject drivingRoute = gaodeService.drivingRoute(origin, destination, waypoints, avoidPolygons, avoidRoad, strategy);

            if ("1".equals(drivingRoute.getString("status"))) {
                result.put("success", true);
                result.put("data", drivingRoute);
                result.put("message", "获取驾车路径规划成功");
            } else {
                result.put("success", false);
                result.put("message", "获取驾车路径规划失败：" + drivingRoute.getString("info"));
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取驾车路径规划异常：" + e.getMessage());
        }

        return result;
    }

    /**
     * 获取简单的驾车路径规划（仅起点和终点）
     * @param origin 起点经纬度，格式为"经度,纬度"
     * @param destination 终点经纬度，格式为"经度,纬度"
     * @return Map<String, Object> 包含驾车路径规划信息的响应
     */
    @GetMapping("/driving/simple")
    @ResponseBody
    public Map<String, Object> getSimpleDrivingRoute(
            @RequestParam String origin,
            @RequestParam String destination) {

        Map<String, Object> result = new HashMap<>();

        try {
            JSONObject drivingRoute = gaodeService.drivingRoute(origin, destination);

            if ("1".equals(drivingRoute.getString("status"))) {
                result.put("success", true);
                result.put("data", drivingRoute);
                result.put("message", "获取驾车路径规划成功");
            } else {
                result.put("success", false);
                result.put("message", "获取驾车路径规划失败：" + drivingRoute.getString("info"));
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取驾车路径规划异常：" + e.getMessage());
        }

        return result;
    }

    /**
     * 获取步行路径规划
     * @param origin 起点经纬度，格式为"经度,纬度"
     * @param destination 终点经纬度，格式为"经度,纬度"
     * @param originId 起点POI ID（可选，可提升路线规划准确性）
     * @param destinationId 终点POI ID（可选，可提升路线规划准确性）
     * @return Map<String, Object> 包含步行路径规划信息的响应
     */
    @GetMapping("/walking")
    @ResponseBody
    public Map<String, Object> getWalkingRoute(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam(required = false) String originId,
            @RequestParam(required = false) String destinationId) {

        Map<String, Object> result = new HashMap<>();

        try {
            JSONObject walkingRoute;
            if (originId != null || destinationId != null) {
                walkingRoute = gaodeWalkingService.walkingRoute(origin, destination, originId, destinationId);
            } else {
                walkingRoute = gaodeWalkingService.walkingRoute(origin, destination);
            }

            if ("1".equals(walkingRoute.getString("status"))) {
                result.put("success", true);
                result.put("data", walkingRoute);
                result.put("message", "获取步行路径规划成功");
            } else {
                result.put("success", false);
                result.put("message", "获取步行路径规划失败：" + walkingRoute.getString("info"));
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取步行路径规划异常：" + e.getMessage());
        }

        return result;
    }

    /**
     * 获取公交路径规划
     * @param origin 起点经纬度，格式为"经度,纬度"
     * @param destination 终点经纬度，格式为"经度,纬度"
     * @param city 城市名称
     * @param strategy 策略，可选值：0（最快捷方案）、1（最经济方案）、2（最少换乘）、3（最少步行）、4（最舒适方案）、5（不乘地铁）
     * @return Map<String, Object> 包含公交路径规划信息的响应
     */
    @GetMapping("/transit")
    @ResponseBody
    public Map<String, Object> getTransitRoute(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam(required = false) String city,
            @RequestParam(required = false, defaultValue = "0") String strategy) {

        Map<String, Object> result = new HashMap<>();

        try {
            JSONObject transitRoute = gaodeTransitService.transitRoute(origin, destination, city, strategy);

            if ("1".equals(transitRoute.getString("status"))) {
                result.put("success", true);
                result.put("data", transitRoute);
                result.put("message", "获取公交路径规划成功");
            } else {
                result.put("success", false);
                result.put("message", "获取公交路径规划失败：" + transitRoute.getString("info"));
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取公交路径规划异常：" + e.getMessage());
        }

        return result;
    }

    /**
     * 获取简单的公交路径规划（仅起点和终点）
     * @param origin 起点经纬度，格式为"经度,纬度"
     * @param destination 终点经纬度，格式为"经度,纬度"
     * @return Map<String, Object> 包含公交路径规划信息的响应
     */
    @GetMapping("/transit/simple")
    @ResponseBody
    public Map<String, Object> getSimpleTransitRoute(
            @RequestParam String origin,
            @RequestParam String destination) {

        Map<String, Object> result = new HashMap<>();

        try {
            JSONObject transitRoute = gaodeTransitService.transitRoute(origin, destination);

            if ("1".equals(transitRoute.getString("status"))) {
                result.put("success", true);
                result.put("data", transitRoute);
                result.put("message", "获取公交路径规划成功");
            } else {
                result.put("success", false);
                result.put("message", "获取公交路径规划失败：" + transitRoute.getString("info"));
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取公交路径规划异常：" + e.getMessage());
        }

        return result;
    }

    /**
     * 获取骑行路径规划
     * @param origin 起点经纬度，格式为"经度,纬度"
     * @param destination 终点经纬度，格式为"经度,纬度"
     * @return Map<String, Object> 包含骑行路径规划信息的响应
     */
    @GetMapping("/bicycling")
    @ResponseBody
    public Map<String, Object> getBicyclingRoute(
            @RequestParam String origin,
            @RequestParam String destination) {

        Map<String, Object> result = new HashMap<>();

        try {
            JSONObject bicyclingRoute = gaodeBicyclingService.bicyclingRoute(origin, destination);

            if (bicyclingRoute.containsKey("data")) {
                result.put("success", true);
                result.put("data", bicyclingRoute);
                result.put("message", "获取骑行路径规划成功");
            } else {
                result.put("success", false);
                result.put("message", "获取骑行路径规划失败：" + bicyclingRoute.getString("info"));
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取骑行路径规划异常：" + e.getMessage());
        }

        return result;
    }

    /**
     * 获取逆地理编码
     * @param location 经纬度坐标，格式为"经度,纬度"
     * @param radius 查询POI的半径范围，单位：米
     * @param extensions 返回结果控制，可选值：base、all
     * @return Map<String, Object> 包含逆地理编码信息的响应
     */
    @GetMapping("/regeo")
    @ResponseBody
    public Map<String, Object> getRegeo(
            @RequestParam String location,
            @RequestParam(required = false) Integer radius,
            @RequestParam(required = false, defaultValue = "base") String extensions) {

        Map<String, Object> result = new HashMap<>();

        try {
            JSONObject regeoResult = gaodeService.regeo(location, radius, extensions);

            if ("1".equals(regeoResult.getString("status"))) {
                result.put("success", true);
                result.put("data", regeoResult);
                result.put("message", "获取逆地理编码成功");
            } else {
                result.put("success", false);
                result.put("message", "获取逆地理编码失败：" + regeoResult.getString("info"));
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取逆地理编码异常：" + e.getMessage());
        }

        return result;
    }

    /**
     * 获取静态地图
     * @param location 中心点经纬度，格式为"经度,纬度"
     * @param zoom 地图缩放级别，范围：3-19
     * @param size 地图尺寸，格式为"宽度*高度"
     * @param markers 标记点，格式为"markersStyle:location1;location2.."
     * @param paths 路线，格式为"pathsStyle:location1;location2.."
     * @return ResponseEntity<byte[]> 静态地图图片数据
     */
    @GetMapping("/staticmap")
    public ResponseEntity<byte[]> getStaticMap(
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer zoom,
            @RequestParam(required = false, defaultValue = "600*400") String size,
            @RequestParam(required = false) String markers,
            @RequestParam(required = false) String paths) {

        try {
            System.out.println("获取静态地图请求参数：");
            System.out.println("location: " + location);
            System.out.println("zoom: " + zoom);
            System.out.println("size: " + size);
            System.out.println("markers: " + markers);
            System.out.println("paths: " + paths);
            
            // 生成高德地图静态地图URL
            String staticMapUrl = gaodeService.staticMap(location, zoom, size, markers, paths);
            System.out.println("高德静态地图URL：" + staticMapUrl);
            
            // 获取静态地图图片数据
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<byte[]> response = restTemplate.getForEntity(staticMapUrl, byte[].class);
            
            // 检查响应状态码
            if (!response.getStatusCode().is2xxSuccessful()) {
                System.err.println("获取静态地图失败：HTTP状态码 " + response.getStatusCode());
                return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
            }
            
            // 获取响应体
            byte[] imageBytes = response.getBody();
            
            // 检查imageBytes是否为null
            if (imageBytes == null || imageBytes.length == 0) {
                System.err.println("获取静态地图图片数据失败：返回数据为空");
                return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
            }
            
            // 检查响应是否为JSON格式的错误响应
            String responseStr = new String(imageBytes, StandardCharsets.UTF_8);
            if (responseStr.startsWith("{") && responseStr.contains("status") && responseStr.contains("info")) {
                System.err.println("获取静态地图失败：API返回错误响应 " + responseStr);
                return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
            }
            
            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            headers.setContentLength(imageBytes.length);
            
            // 返回图片数据
            return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            System.err.println("获取静态地图异常：" + e.getMessage());
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * POI搜索
     * @param keywords 搜索关键词
     * @param city 城市名称
     * @param page 页码
     * @param offset 每页结果数
     * @return Map<String, Object> 包含POI搜索结果的响应
     */
    @GetMapping("/poi")
    @ResponseBody
    public Map<String, Object> searchPoi(
            @RequestParam String keywords,
            @RequestParam(required = false) String city,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int offset) {

        Map<String, Object> result = new HashMap<>();

        try {
            JSONObject searchResult = gaodeService.searchPoi(keywords, city, page, offset);

            if ("1".equals(searchResult.getString("status"))) {
                result.put("success", true);
                result.put("data", searchResult);
                result.put("message", "POI搜索成功");
            } else {
                result.put("success", false);
                result.put("message", "POI搜索失败：" + searchResult.getString("info"));
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "POI搜索异常：" + e.getMessage());
        }

        return result;
    }

    /**
     * 天气查询（使用高德地图API）
     * @param city 城市编码，输入城市的adcode
     * @param extensions 气象类型，可选值：base/all  base:返回实况天气  all:返回预报天气
     * @return Map<String, Object> 包含天气信息的响应
     */
    @GetMapping("/weather")
    @ResponseBody
    public Map<String, Object> getWeather(
            @RequestParam String city,
            @RequestParam(required = false, defaultValue = "base") String extensions) {

        Map<String, Object> result = new HashMap<>();

        try {
            // 使用高德地图API
            JSONObject weatherResult = gaodeService.weatherInfo(city, extensions);
            if ("1".equals(weatherResult.getString("status"))) {
                result.put("success", true);
                result.put("data", weatherResult);
                result.put("message", "获取天气信息成功");
                result.put("source", "gaode");
            } else {
                result.put("success", false);
                result.put("message", "获取天气信息失败：" + weatherResult.getString("info"));
                result.put("source", "gaode");
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取天气信息异常：" + e.getMessage());
            result.put("source", "gaode");
        }

        return result;
    }

    /**
     * 天气查询（使用百度地图API）
     * @param district_id 区县ID，例如：130200
     * @param data_type 数据类型，可选值：now/all  now:返回实况天气  all:返回预报天气
     * @return Map<String, Object> 包含天气信息的响应
     */
    @GetMapping("/weather/baidu")
    @ResponseBody
    public Map<String, Object> getBaiduWeather(
            @RequestParam String district_id,
            @RequestParam(required = false, defaultValue = "all") String data_type) {

        Map<String, Object> result = new HashMap<>();

        try {
            // 使用百度地图API
            JSONObject weatherResult = gaodeService.baiduWeatherInfo(district_id, data_type);
            if (weatherResult.getInteger("status") == 0) {
                result.put("success", true);
                result.put("data", weatherResult);
                result.put("message", "获取天气信息成功");
                result.put("source", "baidu");
            } else {
                result.put("success", false);
                result.put("message", "获取天气信息失败：" + (weatherResult.containsKey("message") ? weatherResult.getString("message") : "未知错误"));
                result.put("source", "baidu");
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取天气信息异常：" + e.getMessage());
            result.put("source", "baidu");
        }

        return result;
    }

    /**
     * 融合天气数据查询（高德+百度）
     * @param city 城市编码或名称
     * @return Map<String, Object> 包含融合天气信息的响应
     */
    @GetMapping("/weather/fused")
    @ResponseBody
    public Map<String, Object> getFusedWeather(
            @RequestParam String city) {

        Map<String, Object> result = new HashMap<>();

        try {
            // 使用融合服务获取融合天气数据
            FusedData.WeatherInfo weatherInfo = fusionService.fuseWeatherData(city);
            if (weatherInfo != null) {
                result.put("success", true);
                result.put("data", weatherInfo);
                result.put("message", "获取融合天气信息成功");
                result.put("source", "fused");
            } else {
                result.put("success", false);
                result.put("message", "获取融合天气信息失败");
                result.put("source", "fused");
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取融合天气信息异常：" + e.getMessage());
            result.put("source", "fused");
        }

        return result;
    }

    /**
     * 通过城市名称搜索并获取融合天气数据
     * @param cityName 城市名称
     * @return Map<String, Object> 包含城市信息和融合天气数据的响应
     */
    @GetMapping("/city/search")
    @ResponseBody
    public Map<String, Object> searchCityWithWeather(
            @RequestParam String cityName) {

        Map<String, Object> result = new HashMap<>();

        try {
            // 使用融合服务搜索城市并获取天气数据
            FusedData cityData = fusionService.searchCityWithWeather(cityName);
            if (cityData != null) {
                result.put("success", true);
                result.put("data", cityData);
                result.put("message", "搜索城市并获取天气信息成功");
            } else {
                result.put("success", false);
                result.put("message", "搜索城市失败");
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "搜索城市异常：" + e.getMessage());
        }

        return result;
    }
}
