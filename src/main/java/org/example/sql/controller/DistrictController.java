package org.example.sql.controller;

import org.example.sql.model.District;
import org.example.sql.service.DistrictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 地区数据控制器
 * 提供地区编码和天气查询相关的API接口
 */
@RestController
@RequestMapping("/api/district")
public class DistrictController {
    
    @Autowired
    private DistrictService districtService;
    
    /**
     * 获取所有省份列表
     */
    @GetMapping("/provinces")
    public Map<String, Object> getProvinces() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<District> provinces = districtService.getProvinces();
            result.put("success", true);
            result.put("data", provinces);
            result.put("message", "获取省份列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取省份列表失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 根据省份编码获取城市列表
     */
    @GetMapping("/cities")
    public Map<String, Object> getCitiesByProvince(@RequestParam String provinceAdcode) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<District> cities = districtService.getCitiesByProvince(provinceAdcode);
            result.put("success", true);
            result.put("data", cities);
            result.put("message", "获取城市列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取城市列表失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 根据城市编码获取区县列表
     */
    @GetMapping("/counties")
    public Map<String, Object> getDistrictsByCity(@RequestParam String cityAdcode) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<District> districts = districtService.getDistrictsByCity(cityAdcode);
            result.put("success", true);
            result.put("data", districts);
            result.put("message", "获取区县列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取区县列表失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 根据地区编码获取地区信息
     */
    @GetMapping("/info")
    public Map<String, Object> getDistrictInfo(@RequestParam String adcode) {
        Map<String, Object> result = new HashMap<>();
        try {
            District district = districtService.getDistrictByAdcode(adcode);
            if (district != null) {
                result.put("success", true);
                result.put("data", district);
                result.put("message", "获取地区信息成功");
            } else {
                result.put("success", false);
                result.put("message", "未找到指定地区");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取地区信息失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 根据地区名称搜索地区
     */
    @GetMapping("/search")
    public Map<String, Object> searchDistricts(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<District> districts = districtService.searchDistrictsByName(keyword);
            result.put("success", true);
            result.put("data", districts);
            result.put("message", "搜索地区成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "搜索地区失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取地区数据统计信息
     */
    @GetMapping("/stats")
    public Map<String, Object> getDistrictStats() {
        Map<String, Object> result = new HashMap<>();
        try {
            int totalCount = districtService.getDistrictCount();
            int provinceCount = districtService.getProvinces().size();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalCount", totalCount);
            stats.put("provinceCount", provinceCount);
            
            result.put("success", true);
            result.put("data", stats);
            result.put("message", "获取地区数据统计成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取地区数据统计失败: " + e.getMessage());
        }
        return result;
    }
}
