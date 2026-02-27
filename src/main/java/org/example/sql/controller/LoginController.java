package org.example.sql.controller;

import org.example.sql.service.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class LoginController {

    @Autowired
    private LoginService service;

    @RequestMapping(value = "/login", method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseBody
    public String login(@RequestBody(required = false) Map<String, String> loginData,
                        @RequestParam(required = false) String username,
                        @RequestParam(required = false) String password) {
        try {
            if (loginData != null) {
                username = loginData.get("username");
                password = loginData.get("password");
            }

            if (username == null || password == null) {
                return "error";
            }

            System.out.println("接收到的登录信息 => username:" + username + ", password:" + password);

            if (service.validateLogin(username, password)) {
                return "success";
            } else {
                return "error";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "error";
        }
    }
}