package org.example.sql.service;

import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * 高德地图骑行路径规划服务类
 * 实现高德地图v4 API的骑行路径规划功能
 */
@Service
public class GaodeBicyclingService {

    @Value("${api.gaode.baseUrl}")
    private String baseUrl;

    @Value("${api.gaode.key}")
    private String key;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * 骑行路径规划
     * @param origin 起点经纬度，格式为"经度,纬度"
     * @param destination 终点经纬度，格式为"经度,纬度"
     * @return JSONObject 高德地图API响应
     */
    public JSONObject bicyclingRoute(String origin, String destination) {
        String url = baseUrl + "/v4/direction/bicycling?"
                + "key=" + key
                + "&origin=" + origin
                + "&destination=" + destination;

        System.out.println("骑行规划请求URL: " + url);
        
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

        if (response.getStatusCode().is2xxSuccessful()) {
            String responseBody = response.getBody();
            System.out.println("骑行规划响应: " + responseBody);
            return JSONObject.parseObject(responseBody);
        } else {
            System.err.println("骑行规划请求失败，状态码: " + response.getStatusCode());
            JSONObject error = new JSONObject();
            error.put("status", "0");
            error.put("info", "请求失败");
            error.put("infocode", "500");
            return error;
        }
    }
}
