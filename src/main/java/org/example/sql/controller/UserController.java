package org.example.sql.controller;

import org.example.sql.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @RequestMapping(value = "/register", method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseBody
    public String register(@RequestBody(required = false) Map<String, String> registerData,
                          @RequestParam(required = false) String username,
                          @RequestParam(required = false) String password,
                          @RequestParam(required = false) String email,
                          @RequestParam(required = false) String phone,
                          @RequestParam(required = false) String confirmPassword) {
        try {
            logger.info("注册请求开始处理");
            logger.info("registerData: {}", registerData);
            logger.info("username: {}", username);
            logger.info("password: {}", password);
            logger.info("email: {}", email);
            logger.info("phone: {}", phone);
            logger.info("confirmPassword: {}", confirmPassword);
            
            String userPassword = null;
            String userEmail = null;
            String userPhone = null;
            String userConfirmPassword = null;
            String userUsername = null;
            
            if (registerData != null) {
                userUsername = registerData.get("username");
                userPassword = registerData.get("password");
                userEmail = registerData.get("email");
                userPhone = registerData.get("phone");
                userConfirmPassword = registerData.get("confirmPassword");
                
                logger.info("从registerData中获取的参数:");
                logger.info("username: {}", userUsername);
                logger.info("password: {}", userPassword);
                logger.info("email: {}", userEmail);
                logger.info("phone: {}", userPhone);
                logger.info("confirmPassword: {}", userConfirmPassword);
            } else {
                userUsername = username;
                userPassword = password;
                userEmail = email;
                userPhone = phone;
                userConfirmPassword = confirmPassword;
            }

            if (userUsername == null || userPassword == null || userEmail == null || userPhone == null || userConfirmPassword == null) {
                logger.info("参数校验失败: 缺少必要参数");
                return "error";
            }

            if (!userPassword.equals(userConfirmPassword)) {
                logger.info("参数校验失败: 密码不一致");
                return "error";
            }

            logger.info("接收到的注册信息 => username:{}, password:{}, email:{}, phone:{}", userUsername, userPassword, userEmail, userPhone);

            logger.info("调用userService.register方法");
            boolean result = userService.register(userUsername, userPassword, userEmail, userPhone);
            logger.info("userService.register返回结果: {}", result);
            
            if (result) {
                logger.info("注册成功");
                return "success";
            } else {
                logger.info("注册失败: userService.register返回false");
                return "error";
            }
        } catch (Exception e) {
            logger.error("注册过程中发生异常: ", e);
            return "error";
        }
    }
    
    @RequestMapping(value = "/user/info", method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseBody
    public Map<String, Object> getUserInfo(@RequestParam String username) {
        try {
            logger.info("获取用户信息请求开始处理");
            logger.info("username: {}", username);
            
            Map<String, Object> userInfo = userService.getUserInfo(username);
            logger.info("userService.getUserInfo返回结果: {}", userInfo);
            
            return userInfo;
        } catch (Exception e) {
            logger.error("获取用户信息过程中发生异常: ", e);
            return null;
        }
    }
    
    @RequestMapping(value = "/user/update", method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseBody
    public String updateUserInfo(@RequestBody Map<String, String> updateData) {
        try {
            logger.info("更新用户信息请求开始处理");
            logger.info("updateData: {}", updateData);
            
            String username = updateData.get("username");
            String email = updateData.get("email");
            String phone = updateData.get("phone");
            
            logger.info("接收到的更新信息 => username:{}, email:{}, phone:{}", username, email, phone);
            
            if (username == null || email == null || phone == null) {
                logger.info("参数校验失败: 缺少必要参数");
                return "error";
            }
            
            boolean result = userService.updateUserInfo(username, email, phone);
            logger.info("userService.updateUserInfo返回结果: {}", result);
            
            if (result) {
                logger.info("更新用户信息成功");
                return "success";
            } else {
                logger.info("更新用户信息失败: userService.updateUserInfo返回false");
                return "error";
            }
        } catch (Exception e) {
            logger.error("更新用户信息过程中发生异常: ", e);
            return "error";
        }
    }
    
    @RequestMapping(value = "/user/updatePassword", method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseBody
    public String updatePassword(@RequestBody Map<String, String> passwordData) {
        try {
            logger.info("修改密码请求开始处理");
            logger.info("passwordData: {}", passwordData);
            
            String username = passwordData.get("username");
            String oldPassword = passwordData.get("oldPassword");
            String newPassword = passwordData.get("newPassword");
            String confirmPassword = passwordData.get("confirmPassword");
            
            logger.info("接收到的密码修改信息 => username:{}, oldPassword:{}, newPassword:{}, confirmPassword:{}", 
                      username, oldPassword, newPassword, confirmPassword);
            
            if (username == null || oldPassword == null || newPassword == null || confirmPassword == null) {
                logger.info("参数校验失败: 缺少必要参数");
                return "error";
            }
            
            if (!newPassword.equals(confirmPassword)) {
                logger.info("参数校验失败: 新密码与确认密码不一致");
                return "error";
            }
            
            boolean result = userService.updatePassword(username, oldPassword, newPassword);
            logger.info("userService.updatePassword返回结果: {}", result);
            
            if (result) {
                logger.info("修改密码成功");
                return "success";
            } else {
                logger.info("修改密码失败: userService.updatePassword返回false");
                return "error";
            }
        } catch (Exception e) {
            logger.error("修改密码过程中发生异常: ", e);
            return "error";
        }
    }
}