package org.example.sql.controller;

import org.example.sql.pojo.Itinerary;
import org.example.sql.pojo.ItineraryLocation;
import org.example.sql.service.ItineraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/itinerary")
public class ItineraryController {

    @Autowired
    private ItineraryService itineraryService;

    // 行程相关API
    @PostMapping
    public Map<String, Object> createItinerary(@RequestBody Itinerary itinerary) {
        Map<String, Object> result = new HashMap<>();
        try {
            int id = itineraryService.createItinerary(itinerary);
            result.put("success", true);
            result.put("data", id);
            result.put("message", "行程创建成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "行程创建失败: " + e.getMessage());
        }
        return result;
    }

    @PutMapping
    public Map<String, Object> updateItinerary(@RequestBody Itinerary itinerary) {
        Map<String, Object> result = new HashMap<>();
        try {
            int rows = itineraryService.updateItinerary(itinerary);
            if (rows > 0) {
                result.put("success", true);
                result.put("message", "行程更新成功");
            } else {
                result.put("success", false);
                result.put("message", "行程更新失败: 未找到指定行程或无权限修改");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "行程更新失败: " + e.getMessage());
        }
        return result;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> deleteItinerary(@PathVariable Integer id, @RequestParam Integer userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            int rows = itineraryService.deleteItinerary(id, userId);
            if (rows > 0) {
                result.put("success", true);
                result.put("message", "行程删除成功");
            } else {
                result.put("success", false);
                result.put("message", "行程删除失败: 未找到指定行程");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "行程删除失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getItineraryById(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Itinerary itinerary = itineraryService.getItineraryById(id);
            if (itinerary != null) {
                // 增加浏览次数
                itineraryService.incrementViewCount(id);
                result.put("success", true);
                result.put("data", itinerary);
                result.put("message", "获取行程成功");
            } else {
                result.put("success", false);
                result.put("message", "未找到指定行程");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取行程失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/user/{userId}")
    public Map<String, Object> getItinerariesByUserId(@PathVariable Integer userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Itinerary> itineraries = itineraryService.getItinerariesByUserId(userId);
            result.put("success", true);
            result.put("data", itineraries);
            result.put("message", "获取行程列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取行程列表失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/user/{userId}/status/{status}")
    public Map<String, Object> getItinerariesByUserIdAndStatus(@PathVariable Integer userId, @PathVariable String status) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Itinerary> itineraries = itineraryService.getItinerariesByUserIdAndStatus(userId, status);
            result.put("success", true);
            result.put("data", itineraries);
            result.put("message", "获取行程列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取行程列表失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/published")
    public Map<String, Object> getPublishedItineraries() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Itinerary> itineraries = itineraryService.getPublishedItineraries();
            result.put("success", true);
            result.put("data", itineraries);
            result.put("message", "获取公开行程成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取公开行程失败: " + e.getMessage());
        }
        return result;
    }
    
    // 搜索行程
    @GetMapping("/search")
    public Map<String, Object> searchItineraries(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Itinerary> itineraries = itineraryService.searchItineraries(keyword, page, pageSize);
            result.put("success", true);
            result.put("data", itineraries);
            result.put("message", "搜索行程成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "搜索行程失败: " + e.getMessage());
            result.put("data", new ArrayList<>());
        }
        return result;
    }

    // 行程地点相关API
    @PostMapping("/location")
    public Map<String, Object> addItineraryLocation(@RequestBody ItineraryLocation location) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 验证行程ID是否存在
            Itinerary itinerary = itineraryService.getItineraryById(location.getItineraryId());
            if (itinerary == null) {
                result.put("success", false);
                result.put("message", "地点添加失败: 未找到指定的行程");
                return result;
            }
            
            int id = itineraryService.addItineraryLocation(location);
            result.put("success", true);
            result.put("data", id);
            result.put("message", "地点添加成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "地点添加失败: " + e.getMessage());
            e.printStackTrace(); // 添加错误日志
        }
        return result;
    }

    @PutMapping("/location")
    public Map<String, Object> updateItineraryLocation(@RequestBody ItineraryLocation location) {
        Map<String, Object> result = new HashMap<>();
        try {
            int rows = itineraryService.updateItineraryLocation(location);
            if (rows > 0) {
                result.put("success", true);
                result.put("message", "地点更新成功");
            } else {
                result.put("success", false);
                result.put("message", "地点更新失败: 未找到指定地点");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "地点更新失败: " + e.getMessage());
        }
        return result;
    }

    @DeleteMapping("/location/{id}")
    public Map<String, Object> deleteItineraryLocation(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            int rows = itineraryService.deleteItineraryLocation(id);
            if (rows > 0) {
                result.put("success", true);
                result.put("message", "地点删除成功");
            } else {
                result.put("success", false);
                result.put("message", "地点删除失败: 未找到指定地点");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "地点删除失败: " + e.getMessage());
        }
        return result;
    }

    @DeleteMapping("/locations/{itineraryId}")
    public Map<String, Object> deleteLocationsByItineraryId(@PathVariable Integer itineraryId) {
        Map<String, Object> result = new HashMap<>();
        try {
            int rows = itineraryService.deleteLocationsByItineraryId(itineraryId);
            result.put("success", true);
            result.put("message", "地点删除成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "地点删除失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/location/{itineraryId}")
    public Map<String, Object> getLocationsByItineraryId(@PathVariable Integer itineraryId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ItineraryLocation> locations = itineraryService.getLocationsByItineraryId(itineraryId);
            result.put("success", true);
            result.put("data", locations);
            result.put("message", "获取地点列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取地点列表失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/location/{itineraryId}/day/{day}")
    public Map<String, Object> getLocationsByItineraryIdAndDay(@PathVariable Integer itineraryId, @PathVariable Integer day) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ItineraryLocation> locations = itineraryService.getLocationsByItineraryIdAndDay(itineraryId, day);
            result.put("success", true);
            result.put("data", locations);
            result.put("message", "获取地点列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取地点列表失败: " + e.getMessage());
        }
        return result;
    }
}
