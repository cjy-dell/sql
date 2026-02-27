package org.example.sql.service;

import org.example.sql.pojo.Itinerary;
import org.example.sql.pojo.ItineraryLocation;

import java.util.List;

public interface ItineraryService {
    // 行程相关方法
    int createItinerary(Itinerary itinerary);
    int updateItinerary(Itinerary itinerary);
    int deleteItinerary(Integer id, Integer userId);
    Itinerary getItineraryById(Integer id);
    List<Itinerary> getItinerariesByUserId(Integer userId);
    List<Itinerary> getItinerariesByUserIdAndStatus(Integer userId, String status);
    List<Itinerary> getPublishedItineraries();
    int incrementViewCount(Integer id);
    List<Itinerary> searchItineraries(String keyword, int page, int pageSize);

    // 行程地点相关方法
    int addItineraryLocation(ItineraryLocation location);
    int updateItineraryLocation(ItineraryLocation location);
    int deleteItineraryLocation(Integer id);
    List<ItineraryLocation> getLocationsByItineraryId(Integer itineraryId);
    List<ItineraryLocation> getLocationsByItineraryIdAndDay(Integer itineraryId, Integer day);
    int deleteLocationsByItineraryId(Integer itineraryId);
}
