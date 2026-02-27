package org.example.sql.service;

import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * 高德地图公交路径规划服务类
 * 实现高德地图v3 API的公交路径规划功能
 */
@Service
public class GaodeTransitService {

    @Value("${api.gaode.baseUrl}")
    private String baseUrl;

    @Value("${api.gaode.key}")
    private String key;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * 公交路径规划
     * @param origin 起点经纬度，格式为"经度,纬度"
     * @param destination 终点经纬度，格式为"经度,纬度"
     * @return JSONObject 高德地图API响应
     */
    public JSONObject transitRoute(String origin, String destination) {
        String url = baseUrl + "/v3/direction/transit/integrated?"
                + "key=" + key
                + "&origin=" + origin
                + "&destination=" + destination
                + "&extensions=all"
                + "&output=json";

        System.out.println("公交规划请求URL: " + url);
        
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

        if (response.getStatusCode().is2xxSuccessful()) {
            String responseBody = response.getBody();
            System.out.println("公交规划响应: " + responseBody);
            return JSONObject.parseObject(responseBody);
        } else {
            System.err.println("公交规划请求失败，状态码: " + response.getStatusCode());
            JSONObject error = new JSONObject();
            error.put("status", "0");
            error.put("info", "请求失败");
            error.put("infocode", "500");
            return error;
        }
    }

    /**
     * 公交路径规划（带更多参数）
     * @param origin 起点经纬度，格式为"经度,纬度"
     * @param destination 终点经纬度，格式为"经度,纬度"
     * @param city 城市名称
     * @param strategy 策略，可选值：0（最快捷方案）、1（最经济方案）、2（最少换乘）、3（最少步行）、4（最舒适方案）、5（不乘地铁）
     * @return JSONObject 高德地图API响应
     */
    public JSONObject transitRoute(String origin, String destination, String city, String strategy) {
        StringBuilder urlBuilder = new StringBuilder(baseUrl)
                .append("/v3/direction/transit/integrated?")
                .append("key=").append(key)
                .append("&origin=").append(origin)
                .append("&destination=").append(destination)
                .append("&extensions=all")
                .append("&output=json");

        if (city != null && !city.isEmpty()) {
            urlBuilder.append("&city=").append(city);
        }

        if (strategy != null && !strategy.isEmpty()) {
            urlBuilder.append("&strategy=").append(strategy);
        }

        System.out.println("公交规划请求URL: " + urlBuilder.toString());
        
        ResponseEntity<String> response = restTemplate.getForEntity(urlBuilder.toString(), String.class);

        if (response.getStatusCode().is2xxSuccessful()) {
            String responseBody = response.getBody();
            System.out.println("公交规划响应: " + responseBody);
            return JSONObject.parseObject(responseBody);
        } else {
            System.err.println("公交规划请求失败，状态码: " + response.getStatusCode());
            JSONObject error = new JSONObject();
            error.put("status", "0");
            error.put("info", "请求失败");
            error.put("infocode", "500");
            return error;
        }
    }
}
