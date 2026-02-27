package org.example.sql.mapper;

import org.example.sql.pojo.Itinerary;
import org.example.sql.pojo.ItineraryLocation;

import java.util.List;

public interface ItineraryMapper {
    // 行程相关方法
    int insertItinerary(Itinerary itinerary);
    int updateItinerary(Itinerary itinerary);
    int deleteItinerary(Integer id);
    Itinerary selectItineraryById(Integer id);
    List<Itinerary> selectItinerariesByUserId(Integer userId);
    List<Itinerary> selectItinerariesByUserIdAndStatus(Integer userId, String status);
    List<Itinerary> selectPublishedItineraries();
    int incrementViewCount(Integer id);
    List<Itinerary> searchItineraries(String keyword, int offset, int pageSize);

    // 行程地点相关方法
    int insertItineraryLocation(ItineraryLocation location);
    int updateItineraryLocation(ItineraryLocation location);
    int deleteItineraryLocation(Integer id);
    int deleteLocationsByItineraryId(Integer itineraryId);
    List<ItineraryLocation> selectLocationsByItineraryId(Integer itineraryId);
    List<ItineraryLocation> selectLocationsByItineraryIdAndDay(Integer itineraryId, Integer day);
}
