package org.example.sql.service.Impl;

import org.example.sql.mapper.AttractionMapper;
import org.example.sql.pojo.Attraction;
import org.example.sql.service.AttractionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AttractionServiceImpl implements AttractionService {

    @Autowired
    private AttractionMapper attractionMapper;

    @Override
    public boolean addAttraction(Attraction attraction) {
        return attractionMapper.insert(attraction) > 0;
    }

    @Override
    public boolean batchAddAttractions(List<Attraction> attractions) {
        return attractionMapper.batchInsert(attractions) > 0;
    }

    @Override
    public Attraction getAttractionById(Long id) {
        return attractionMapper.selectById(id);
    }

    @Override
    public List<Attraction> getAllAttractions() {
        return attractionMapper.selectAll();
    }

    @Override
    public boolean updateAttraction(Attraction attraction) {
        return attractionMapper.update(attraction) > 0;
    }

    @Override
    public boolean deleteAttractionById(Long id) {
        return attractionMapper.deleteById(id) > 0;
    }

    @Override
    public int getAttractionCount() {
        return attractionMapper.count();
    }
}
