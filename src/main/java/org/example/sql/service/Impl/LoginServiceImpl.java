package org.example.sql.service.Impl;

import org.example.sql.mapper.LoginMapper;
import org.example.sql.service.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LoginServiceImpl implements LoginService {
    @Autowired
    private LoginMapper loginMapper;

    @Override
    public boolean validateLogin(String username, String password) {
        Integer count = loginMapper.validateLogin(username, password);
        return count != null && count > 0;
    }
}