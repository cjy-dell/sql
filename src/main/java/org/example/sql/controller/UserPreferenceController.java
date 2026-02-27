package org.example.sql.controller;

import org.example.sql.model.UserPreference;
import org.example.sql.service.UserPreferenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user/preferences")
public class UserPreferenceController {

    @Autowired
    private UserPreferenceService userPreferenceService;

    /**
     * 保存用户偏好设置
     * @param username 用户名
     * @param preference 用户偏好对象
     * @return 保存结果
     */
    @PostMapping("/save")
    public Map<String, Object> saveUserPreference(@RequestParam String username, @RequestBody UserPreference preference) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = userPreferenceService.saveUserPreference(username, preference);
            if (success) {
                result.put("status", "success");
                result.put("message", "偏好设置保存成功");
            } else {
                result.put("status", "error");
                result.put("message", "偏好设置保存失败");
            }
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "保存偏好设置时发生错误: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取用户偏好设置
     * @param username 用户名
     * @return 用户偏好设置
     */
    @GetMapping("/get")
    public Map<String, Object> getUserPreference(@RequestParam String username) {
        Map<String, Object> result = new HashMap<>();

        try {
            UserPreference preference = userPreferenceService.getUserPreference(username);
            if (preference != null) {
                result.put("status", "success");
                result.put("data", preference);
            } else {
                result.put("status", "error");
                result.put("message", "未找到用户偏好设置");
            }
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "获取偏好设置时发生错误: " + e.getMessage());
        }

        return result;
    }

    /**
     * 删除用户偏好设置
     * @param username 用户名
     * @return 删除结果
     */
    @DeleteMapping("/delete")
    public Map<String, Object> deleteUserPreference(@RequestParam String username) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = userPreferenceService.deleteUserPreference(username);
            if (success) {
                result.put("status", "success");
                result.put("message", "偏好设置删除成功");
            } else {
                result.put("status", "error");
                result.put("message", "偏好设置删除失败");
            }
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "删除偏好设置时发生错误: " + e.getMessage());
        }

        return result;
    }
}
