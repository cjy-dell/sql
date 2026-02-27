package org.example.sql.service;

import org.example.sql.pojo.Hotel;
import java.util.List;
import java.util.Map;

public interface HotelService {
    // 插入酒店数据
    boolean addHotel(Hotel hotel);
    
    // 批量插入酒店数据
    boolean batchAddHotels(List<Hotel> hotels);
    
    // 根据ID获取酒店
    Hotel getHotelById(Integer id);
    
    // 根据城市获取酒店列表
    List<Hotel> getHotelsByCity(String city);
    
    // 获取所有酒店
    List<Hotel> getAllHotels();
    
    // 根据条件查询酒店（支持分页）
    List<Hotel> getHotelsByCondition(
            String city, 
            String type, 
            Double minRating, 
            Double minPrice, 
            Double maxPrice,
            Integer page,
            Integer size
    );
    
    // 统计符合条件的酒店数量
    int countHotelsByCondition(
            String city, 
            String type, 
            Double minRating, 
            Double minPrice, 
            Double maxPrice
    );
    
    // 更新酒店信息
    boolean updateHotel(Hotel hotel);
    
    // 删除酒店
    boolean deleteHotel(Integer id);
    
    // 统计城市酒店数量
    int countHotelsByCity(String city);
    
    // 根据经纬度获取附近酒店
    List<Map<String, Object>> getNearbyHotels(
            Double longitude, 
            Double latitude, 
            Double radius, 
            Integer limit
    );
    
    // 清空所有酒店数据
    boolean clearAllHotels();
}
