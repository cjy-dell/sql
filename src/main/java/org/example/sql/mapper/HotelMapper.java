package org.example.sql.mapper;

import org.example.sql.pojo.Hotel;
import java.util.List;

public interface HotelMapper {
    // 插入酒店数据
    int insertHotel(Hotel hotel);
    
    // 批量插入酒店数据
    int batchInsertHotels(List<Hotel> hotels);
    
    // 根据ID查询酒店
    Hotel selectHotelById(Integer id);
    
    // 根据城市查询酒店列表
    List<Hotel> selectHotelsByCity(String city);
    
    // 查询所有酒店
    List<Hotel> selectAllHotels();
    
    // 根据条件查询酒店（支持分页）
    List<Hotel> selectHotelsByCondition(
            String city, 
            String type, 
            Double minRating, 
            Double minPrice, 
            Double maxPrice,
            Integer offset,
            Integer limit
    );
    
    // 统计符合条件的酒店数量
    int countHotelsByCondition(
            String city, 
            String type, 
            Double minRating, 
            Double minPrice, 
            Double maxPrice
    );
    
    // 更新酒店数据
    int updateHotel(Hotel hotel);
    
    // 删除酒店
    int deleteHotel(Integer id);
    
    // 统计城市酒店数量
    int countHotelsByCity(String city);
    
    // 删除所有酒店数据
    int deleteAllHotels();
}
