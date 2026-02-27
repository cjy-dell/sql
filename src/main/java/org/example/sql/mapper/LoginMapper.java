package org.example.sql.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LoginMapper {
    Integer validateLogin(@Param("username") String username,
                          @Param("password") String password);
}