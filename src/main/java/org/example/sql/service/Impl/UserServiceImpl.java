package org.example.sql.service.Impl;

import org.example.sql.mapper.UserMapper;
import org.example.sql.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class UserServiceImpl implements UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    
    @Autowired
    private UserMapper userMapper;

    @Override
    public boolean register(String username, String password, String email, String phone) {
        logger.info("UserServiceImpl.register 开始执行");
        logger.info("参数: username={}, password={}, email={}, phone={}", username, password, email, phone);
        
        // 直接插入用户数据，实际项目中应该对密码进行加密处理
        int count = userMapper.insertUser(username, password, email, phone);
        
        logger.info("userMapper.insertUser 返回结果: {}", count);
        
        boolean result = count > 0;
        logger.info("UserServiceImpl.register 返回结果: {}", result);
        
        return result;
    }

    @Override
    public Map<String, Object> getUserInfo(String username) {
        logger.info("UserServiceImpl.getUserInfo 开始执行");
        logger.info("参数: username={}", username);
        
        Map<String, Object> userInfo = userMapper.getUserInfoByUsername(username);
        
        logger.info("userMapper.getUserInfoByUsername 返回结果: {}", userInfo);
        
        return userInfo;
    }

    @Override
    public boolean updateUserInfo(String username, String email, String phone) {
        logger.info("UserServiceImpl.updateUserInfo 开始执行");
        logger.info("参数: username={}, email={}, phone={}", username, email, phone);
        
        int count = userMapper.updateUserInfo(username, email, phone);
        
        logger.info("userMapper.updateUserInfo 返回结果: {}", count);
        
        boolean result = count > 0;
        logger.info("UserServiceImpl.updateUserInfo 返回结果: {}", result);
        
        return result;
    }

    @Override
    public boolean updatePassword(String username, String oldPassword, String newPassword) {
        logger.info("UserServiceImpl.updatePassword 开始执行");
        logger.info("参数: username={}, oldPassword={}, newPassword={}", username, oldPassword, newPassword);
        
        int count = userMapper.updatePassword(username, oldPassword, newPassword);
        
        logger.info("userMapper.updatePassword 返回结果: {}", count);
        
        boolean result = count > 0;
        logger.info("UserServiceImpl.updatePassword 返回结果: {}", result);
        
        return result;
    }
}