package org.example.sql.mapper;

import org.example.sql.pojo.Attraction;

import java.util.List;

public interface AttractionMapper {
    int insert(Attraction attraction);
    int batchInsert(List<Attraction> attractions);
    Attraction selectById(Long id);
    List<Attraction> selectAll();
    int update(Attraction attraction);
    int deleteById(Long id);
    int count();
}
