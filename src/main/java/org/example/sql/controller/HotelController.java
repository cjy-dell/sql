package org.example.sql.controller;

import org.example.sql.pojo.Hotel;
import org.example.sql.service.HotelService;
import org.example.sql.service.GaodeService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/hotel")
public class HotelController {
    
    @Autowired
    private HotelService hotelService;
    
    
    @Autowired
    private GaodeService gaodeService;
    
    // 获取酒店列表（支持分页）
    @GetMapping("/list")
    public Map<String, Object> getHotelList(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        List<Hotel> hotels = hotelService.getHotelsByCondition(
                city, 
                type, 
                minRating, 
                minPrice, 
                maxPrice,
                page,
                size
        );
        int total = hotelService.countHotelsByCondition(city, type, minRating, minPrice, maxPrice);
        
        Map<String, Object> result = new HashMap<>();
        result.put("hotels", hotels);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        result.put("pages", (total + size - 1) / size);
        
        return result;
    }
    
    // 获取所有酒店
    @GetMapping("/all")
    public List<Hotel> getAllHotels() {
        return hotelService.getAllHotels();
    }
    
    // 根据城市获取酒店列表
    @GetMapping("/city/{city}")
    public List<Hotel> getHotelsByCity(@PathVariable String city) {
        return hotelService.getHotelsByCity(city);
    }
    
    // 获取酒店详情
    @GetMapping("/detail/{id}")
    public Hotel getHotelDetail(@PathVariable Integer id) {
        return hotelService.getHotelById(id);
    }
    
    // 添加酒店（用于测试）
    @PostMapping("/add")
    public Map<String, Object> addHotel(@RequestBody Hotel hotel) {
        Map<String, Object> result = new HashMap<>();
        boolean success = hotelService.addHotel(hotel);
        result.put("success", success);
        result.put("message", success ? "酒店添加成功" : "酒店添加失败");
        return result;
    }
    
    // 批量添加酒店（用于测试）
    @PostMapping("/batchAdd")
    public Map<String, Object> batchAddHotels(@RequestBody List<Hotel> hotels) {
        Map<String, Object> result = new HashMap<>();
        boolean success = hotelService.batchAddHotels(hotels);
        result.put("success", success);
        result.put("message", success ? "酒店批量添加成功" : "酒店批量添加失败");
        result.put("count", hotels.size());
        return result;
    }
    
    // 统计城市酒店数量
    @GetMapping("/count/{city}")
    public Map<String, Object> countHotelsByCity(@PathVariable String city) {
        Map<String, Object> result = new HashMap<>();
        int count = hotelService.countHotelsByCity(city);
        result.put("city", city);
        result.put("count", count);
        return result;
    }
    
    // 行程规划 - 获取附近酒店推荐
    @GetMapping("/recommend")
    public Map<String, Object> getRecommendedHotels(
            @RequestParam Double longitude, 
            @RequestParam Double latitude, 
            @RequestParam(defaultValue = "5.0") Double radius, 
            @RequestParam(defaultValue = "10") Integer limit
    ) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, Object>> hotels = hotelService.getNearbyHotels(longitude, latitude, radius, limit);
            result.put("success", true);
            result.put("message", "酒店推荐成功");
            result.put("hotels", hotels);
            result.put("count", hotels.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "酒店推荐失败: " + e.getMessage());
        }
        return result;
    }
    
    // 清空所有酒店数据
    @DeleteMapping("/clear")
    public Map<String, Object> clearAllHotels() {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = hotelService.clearAllHotels();
            result.put("success", success);
            result.put("message", success ? "酒店数据清空成功" : "酒店数据清空失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "酒店数据清空失败: " + e.getMessage());
        }
        return result;
    }



    // 根据景点名称搜索附近酒店
    @GetMapping("/nearby-by-attraction")
    public Map<String, Object> getNearbyHotelsByAttraction(
            @RequestParam String attraction, 
            @RequestParam(defaultValue = "5.0") Double radius, 
            @RequestParam(defaultValue = "20") Integer limit) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 调用高德地图API搜索景点
            com.alibaba.fastjson.JSONObject poiResult = gaodeService.searchPoi(attraction, "", 1, 1);
            
            if ("1".equals(poiResult.getString("status")) && poiResult.containsKey("pois")) {
                com.alibaba.fastjson.JSONArray pois = poiResult.getJSONArray("pois");
                if (pois.size() > 0) {
                    com.alibaba.fastjson.JSONObject firstPoi = pois.getJSONObject(0);
                    String location = firstPoi.getString("location");
                    
                    if (location != null && !location.isEmpty()) {
                        // 解析经纬度
                        String[] coords = location.split(",");
                        if (coords.length == 2) {
                            Double longitude = Double.parseDouble(coords[0]);
                            Double latitude = Double.parseDouble(coords[1]);
                            
                            // 获取附近酒店
                            List<Map<String, Object>> hotels = hotelService.getNearbyHotels(longitude, latitude, radius, limit);
                            result.put("success", true);
                            result.put("message", "酒店推荐成功");
                            result.put("hotels", hotels);
                            result.put("count", hotels.size());
                            result.put("attraction", firstPoi.getString("name"));
                            result.put("attractionLocation", location);
                            result.put("attractionAddress", firstPoi.getString("address"));
                            return result;
                        }
                    }
                }
                result.put("success", false);
                result.put("message", "未找到景点信息");
            } else {
                result.put("success", false);
                result.put("message", "景点搜索失败: " + poiResult.getString("info"));
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "酒店推荐失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
}
