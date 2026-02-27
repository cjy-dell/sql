package org.example.sql.service.Impl;

import org.example.sql.mapper.ItineraryMapper;
import org.example.sql.pojo.Itinerary;
import org.example.sql.pojo.ItineraryLocation;
import org.example.sql.service.ItineraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ItineraryServiceImpl implements ItineraryService {

    @Autowired
    private ItineraryMapper itineraryMapper;

    // 行程相关方法
    @Override
    public int createItinerary(Itinerary itinerary) {
        System.out.println("开始创建行程，基本信息: " + itinerary.getTitle());
        System.out.println("行程安排数量: " + (itinerary.getLocations() != null ? itinerary.getLocations().size() : 0));
        
        // 插入行程基本信息
        int result = itineraryMapper.insertItinerary(itinerary);
        System.out.println("插入行程基本信息结果: " + result);
        System.out.println("生成的行程ID: " + itinerary.getId());
        
        // 插入关联的行程地点
        if (itinerary.getLocations() != null && !itinerary.getLocations().isEmpty()) {
            System.out.println("开始插入行程安排，数量: " + itinerary.getLocations().size());
            for (ItineraryLocation loc : itinerary.getLocations()) {
                System.out.println("插入行程安排: Day " + loc.getDay() + ", Time " + loc.getTime() + ", Title " + loc.getTitle());
                loc.setItineraryId(itinerary.getId());
                System.out.println("设置行程ID为: " + itinerary.getId());
                try {
                    itineraryMapper.insertItineraryLocation(loc);
                    System.out.println("插入行程安排成功");
                } catch (Exception e) {
                    System.out.println("插入行程安排失败: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        } else {
            System.out.println("没有行程安排数据需要插入");
            // 即使没有行程安排数据，也添加一个默认的行程安排
            System.out.println("添加默认行程安排");
            ItineraryLocation defaultLocation = new ItineraryLocation();
            defaultLocation.setItineraryId(itinerary.getId());
            defaultLocation.setDay(1);
            defaultLocation.setSequence(1);
            defaultLocation.setTime("09:00");
            defaultLocation.setTitle("默认行程项");
            defaultLocation.setDescription("请编辑行程安排");
            try {
                itineraryMapper.insertItineraryLocation(defaultLocation);
                System.out.println("插入默认行程安排成功");
            } catch (Exception e) {
                System.out.println("插入默认行程安排失败: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        System.out.println("行程创建完成，返回行程ID: " + itinerary.getId());
        return itinerary.getId();
    }

    @Override
    public int updateItinerary(Itinerary itinerary) {
        System.out.println("开始更新行程，行程ID: " + itinerary.getId());
        System.out.println("行程标题: " + itinerary.getTitle());
        System.out.println("行程安排数量: " + (itinerary.getLocations() != null ? itinerary.getLocations().size() : 0));
        
        // 先更新行程基本信息
        int result = itineraryMapper.updateItinerary(itinerary);
        System.out.println("更新行程基本信息结果: " + result);
        
        // 删除现有的行程地点
        System.out.println("开始删除现有行程地点，行程ID: " + itinerary.getId());
        try {
            int deleteResult = itineraryMapper.deleteLocationsByItineraryId(itinerary.getId());
            System.out.println("删除现有行程地点结果: " + deleteResult);
        } catch (Exception e) {
            System.out.println("删除现有行程地点失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        // 插入新的行程地点
        if (itinerary.getLocations() != null && !itinerary.getLocations().isEmpty()) {
            System.out.println("开始插入新的行程安排，数量: " + itinerary.getLocations().size());
            for (ItineraryLocation loc : itinerary.getLocations()) {
                System.out.println("插入行程安排: Day " + loc.getDay() + ", Time " + loc.getTime() + ", Title " + loc.getTitle());
                loc.setItineraryId(itinerary.getId());
                System.out.println("设置行程ID为: " + itinerary.getId());
                try {
                    itineraryMapper.insertItineraryLocation(loc);
                    System.out.println("插入行程安排成功");
                } catch (Exception e) {
                    System.out.println("插入行程安排失败: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        } else {
            System.out.println("没有行程安排数据需要插入");
        }
        
        System.out.println("行程更新完成，返回结果: " + result);
        return result;
    }

    @Override
    public int deleteItinerary(Integer id, Integer userId) {
        // 先删除关联的地点
        itineraryMapper.deleteLocationsByItineraryId(id);
        // 再删除行程
        return itineraryMapper.deleteItinerary(id);
    }

    @Override
    public Itinerary getItineraryById(Integer id) {
        Itinerary itinerary = itineraryMapper.selectItineraryById(id);
        if (itinerary != null) {
            List<ItineraryLocation> locations = itineraryMapper.selectLocationsByItineraryId(id);
            itinerary.setLocations(locations);
        }
        return itinerary;
    }

    @Override
    public List<Itinerary> getItinerariesByUserId(Integer userId) {
        return itineraryMapper.selectItinerariesByUserId(userId);
    }

    @Override
    public List<Itinerary> getItinerariesByUserIdAndStatus(Integer userId, String status) {
        return itineraryMapper.selectItinerariesByUserIdAndStatus(userId, status);
    }

    @Override
    public List<Itinerary> getPublishedItineraries() {
        return itineraryMapper.selectPublishedItineraries();
    }

    @Override
    public int incrementViewCount(Integer id) {
        return itineraryMapper.incrementViewCount(id);
    }

    // 行程地点相关方法
    @Override
    public int addItineraryLocation(ItineraryLocation location) {
        try {
            itineraryMapper.insertItineraryLocation(location);
            return location.getId();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("添加行程地点失败: " + e.getMessage());
        }
    }

    @Override
    public int updateItineraryLocation(ItineraryLocation location) {
        return itineraryMapper.updateItineraryLocation(location);
    }

    @Override
    public int deleteItineraryLocation(Integer id) {
        return itineraryMapper.deleteItineraryLocation(id);
    }

    @Override
    public List<ItineraryLocation> getLocationsByItineraryId(Integer itineraryId) {
        return itineraryMapper.selectLocationsByItineraryId(itineraryId);
    }

    @Override
    public List<ItineraryLocation> getLocationsByItineraryIdAndDay(Integer itineraryId, Integer day) {
        return itineraryMapper.selectLocationsByItineraryIdAndDay(itineraryId, day);
    }

    @Override
    public int deleteLocationsByItineraryId(Integer itineraryId) {
        return itineraryMapper.deleteLocationsByItineraryId(itineraryId);
    }
    
    @Override
    public List<Itinerary> searchItineraries(String keyword, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        return itineraryMapper.searchItineraries(keyword, offset, pageSize);
    }
    
}
