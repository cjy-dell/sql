package org.example.sql.service;

import java.util.Map;

public interface UserService {
    boolean register(String username, String password, String email, String phone);
    
    Map<String, Object> getUserInfo(String username);
    
    boolean updateUserInfo(String username, String email, String phone);
    
    boolean updatePassword(String username, String oldPassword, String newPassword);
}