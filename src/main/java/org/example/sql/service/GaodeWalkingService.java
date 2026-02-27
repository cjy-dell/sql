package org.example.sql.service;

import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * 高德地图步行路径规划服务类
 * 实现高德地图v3 API的步行路径规划功能
 */
@Service
public class GaodeWalkingService {

    @Value("${api.gaode.baseUrl}")
    private String baseUrl;

    @Value("${api.gaode.key}")
    private String key;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * 步行路径规划
     * @param origin 起点经纬度，格式为"经度,纬度"
     * @param destination 终点经纬度，格式为"经度,纬度"
     * @return JSONObject 高德地图API响应
     */
    public JSONObject walkingRoute(String origin, String destination) {
        String url = baseUrl + "/v3/direction/walking?"
                + "key=" + key
                + "&origin=" + origin
                + "&destination=" + destination
                + "&extensions=all"
                + "&output=json";

        System.out.println("步行规划请求URL: " + url);
        
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

        if (response.getStatusCode().is2xxSuccessful()) {
            String responseBody = response.getBody();
            System.out.println("步行规划响应: " + responseBody);
            return JSONObject.parseObject(responseBody);
        } else {
            System.err.println("步行规划请求失败，状态码: " + response.getStatusCode());
            JSONObject error = new JSONObject();
            error.put("status", "0");
            error.put("info", "请求失败");
            error.put("infocode", "500");
            return error;
        }
    }

    /**
     * 步行路径规划（带POI ID优化）
     * @param origin 起点经纬度，格式为"经度,纬度"
     * @param destination 终点经纬度，格式为"经度,纬度"
     * @param originId 起点POI ID（可选，可提升路线规划准确性）
     * @param destinationId 终点POI ID（可选，可提升路线规划准确性）
     * @return JSONObject 高德地图API响应
     */
    public JSONObject walkingRoute(String origin, String destination, String originId, String destinationId) {
        StringBuilder urlBuilder = new StringBuilder(baseUrl)
                .append("/v3/direction/walking?")
                .append("key=").append(key)
                .append("&origin=").append(origin)
                .append("&destination=").append(destination)
                .append("&extensions=all")
                .append("&output=json");

        if (originId != null && !originId.isEmpty()) {
            urlBuilder.append("&origin_id=").append(originId);
        }

        if (destinationId != null && !destinationId.isEmpty()) {
            urlBuilder.append("&destination_id=").append(destinationId);
        }

        System.out.println("步行规划请求URL: " + urlBuilder.toString());
        
        ResponseEntity<String> response = restTemplate.getForEntity(urlBuilder.toString(), String.class);

        if (response.getStatusCode().is2xxSuccessful()) {
            String responseBody = response.getBody();
            System.out.println("步行规划响应: " + responseBody);
            return JSONObject.parseObject(responseBody);
        } else {
            System.err.println("步行规划请求失败，状态码: " + response.getStatusCode());
            JSONObject error = new JSONObject();
            error.put("status", "0");
            error.put("info", "请求失败");
            error.put("infocode", "500");
            return error;
        }
    }
}
