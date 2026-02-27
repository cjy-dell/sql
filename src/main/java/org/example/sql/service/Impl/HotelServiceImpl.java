package org.example.sql.service.Impl;

import org.example.sql.mapper.HotelMapper;
import org.example.sql.pojo.Hotel;
import org.example.sql.service.HotelService;
import org.example.sql.util.DistanceUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class HotelServiceImpl implements HotelService {
    
    @Autowired
    private HotelMapper hotelMapper;
    
    @Override
    public boolean addHotel(Hotel hotel) {
        int result = hotelMapper.insertHotel(hotel);
        return result > 0;
    }
    
    @Override
    public boolean batchAddHotels(List<Hotel> hotels) {
        if (hotels == null || hotels.isEmpty()) {
            return false;
        }
        int result = hotelMapper.batchInsertHotels(hotels);
        return result > 0;
    }
    
    @Override
    public Hotel getHotelById(Integer id) {
        return hotelMapper.selectHotelById(id);
    }
    
    @Override
    public List<Hotel> getHotelsByCity(String city) {
        return hotelMapper.selectHotelsByCity(city);
    }
    
    @Override
    public List<Hotel> getAllHotels() {
        return hotelMapper.selectAllHotels();
    }
    
    @Override
    public List<Hotel> getHotelsByCondition(
            String city, 
            String type, 
            Double minRating, 
            Double minPrice, 
            Double maxPrice,
            Integer page,
            Integer size
    ) {
        return hotelMapper.selectHotelsByCondition(
                city, 
                type, 
                minRating, 
                minPrice, 
                maxPrice,
                (page - 1) * size,
                size
        );
    }
    
    @Override
    public int countHotelsByCondition(
            String city, 
            String type, 
            Double minRating, 
            Double minPrice, 
            Double maxPrice
    ) {
        return hotelMapper.countHotelsByCondition(
                city, 
                type, 
                minRating, 
                minPrice, 
                maxPrice
        );
    }
    
    @Override
    public boolean updateHotel(Hotel hotel) {
        int result = hotelMapper.updateHotel(hotel);
        return result > 0;
    }
    
    @Override
    public boolean deleteHotel(Integer id) {
        int result = hotelMapper.deleteHotel(id);
        return result > 0;
    }
    
    @Override
    public int countHotelsByCity(String city) {
        return hotelMapper.countHotelsByCity(city);
    }
    
    @Override
    public List<Map<String, Object>> getNearbyHotels(
            Double longitude, 
            Double latitude, 
            Double radius, 
            Integer limit
    ) {
        List<Hotel> allHotels = hotelMapper.selectAllHotels();
        List<Map<String, Object>> nearbyHotels = new ArrayList<>();
        
        // 计算每个酒店到目标位置的距离
        for (Hotel hotel : allHotels) {
            if (hotel.getLongitude() != null && hotel.getLatitude() != null) {
                double distance = DistanceUtil.calculateDistance(
                        latitude, longitude, 
                        hotel.getLatitude(), hotel.getLongitude()
                );
                
                // 过滤距离在指定范围内的酒店
                if (distance <= radius) {
                    Map<String, Object> hotelInfo = new HashMap<>();
                    hotelInfo.put("name", hotel.getName());
                    hotelInfo.put("distance", distance);
                    hotelInfo.put("id", hotel.getId());
                    hotelInfo.put("address", hotel.getAddress());
                    hotelInfo.put("price", hotel.getPrice());
                    hotelInfo.put("image", hotel.getImage());
                    hotelInfo.put("rating", hotel.getRating());
                    hotelInfo.put("reviews", hotel.getReviews());
                    hotelInfo.put("province", hotel.getProvince());
                    hotelInfo.put("city", hotel.getCity());
                    hotelInfo.put("type", hotel.getType());
                    nearbyHotels.add(hotelInfo);
                }
            }
        }
        
        // 按距离排序
        nearbyHotels.sort(Comparator.comparingDouble(o -> (double) o.get("distance")));
        
        // 限制返回数量
        if (nearbyHotels.size() > limit) {
            nearbyHotels = nearbyHotels.subList(0, limit);
        }
        
        return nearbyHotels;
    }
    
    @Override
    public boolean clearAllHotels() {
        int result = hotelMapper.deleteAllHotels();
        return result >= 0;
    }
}
