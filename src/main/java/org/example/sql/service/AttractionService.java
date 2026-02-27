package org.example.sql.service;

import org.example.sql.pojo.Attraction;

import java.util.List;

public interface AttractionService {
    boolean addAttraction(Attraction attraction);
    boolean batchAddAttractions(List<Attraction> attractions);
    Attraction getAttractionById(Long id);
    List<Attraction> getAllAttractions();
    boolean updateAttraction(Attraction attraction);
    boolean deleteAttractionById(Long id);
    int getAttractionCount();
}
