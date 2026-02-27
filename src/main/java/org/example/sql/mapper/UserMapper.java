package org.example.sql.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

@Mapper
public interface UserMapper {
    int insertUser(@Param("username") String username,
                   @Param("password") String password,
                   @Param("email") String email,
                   @Param("phone") String phone);
    
    Map<String, Object> getUserInfoByUsername(@Param("username") String username);
    
    int updateUserInfo(@Param("username") String username,
                      @Param("email") String email,
                      @Param("phone") String phone);
    
    int updatePassword(@Param("username") String username,
                      @Param("oldPassword") String oldPassword,
                      @Param("newPassword") String newPassword);
}