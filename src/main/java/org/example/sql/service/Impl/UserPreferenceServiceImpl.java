package org.example.sql.service.Impl;

import com.alibaba.fastjson.JSON;
import org.example.sql.mapper.UserPreferenceMapper;
import org.example.sql.model.UserPreference;
import org.example.sql.service.UserPreferenceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class UserPreferenceServiceImpl implements UserPreferenceService {
    private static final Logger logger = LoggerFactory.getLogger(UserPreferenceServiceImpl.class);

    @Autowired
    private UserPreferenceMapper userPreferenceMapper;

    @Override
    public boolean saveUserPreference(String username, UserPreference preference) {
        logger.info("UserPreferenceServiceImpl.saveUserPreference 开始执行");
        logger.info("参数: username={}, preference={}", username, preference);

        try {
            // 检查用户偏好是否已存在
            Map<String, Object> existingPreference = userPreferenceMapper.getUserPreferenceByUsername(username);

            // 将List转换为JSON字符串
            String preferredCities = JSON.toJSONString(preference.getPreferredCities());
            String preferredCategories = JSON.toJSONString(preference.getPreferredCategories());
            String preferredThemes = JSON.toJSONString(preference.getPreferredThemes());

            int count;
            if (existingPreference == null) {
                // 插入新记录
                count = userPreferenceMapper.insertUserPreference(
                        username,
                        preferredCities,
                        preferredCategories,
                        preferredThemes,
                        preference.getTravelStyle(),
                        preference.getAccommodationPreference()
                );
            } else {
                // 更新现有记录
                count = userPreferenceMapper.updateUserPreference(
                        username,
                        preferredCities,
                        preferredCategories,
                        preferredThemes,
                        preference.getTravelStyle(),
                        preference.getAccommodationPreference()
                );
            }

            boolean result = count > 0;
            logger.info("保存用户偏好返回结果: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("保存用户偏好失败: {}", e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public UserPreference getUserPreference(String username) {
        logger.info("UserPreferenceServiceImpl.getUserPreference 开始执行");
        logger.info("参数: username={}", username);

        try {
            Map<String, Object> preferenceMap = userPreferenceMapper.getUserPreferenceByUsername(username);
            if (preferenceMap == null) {
                logger.info("用户偏好不存在: {}", username);
                return null;
            }

            UserPreference preference = new UserPreference();
            preference.setId((Integer) preferenceMap.get("id"));
            preference.setUsername((String) preferenceMap.get("username"));
            preference.setPreferredCities(JSON.parseArray((String) preferenceMap.get("preferred_cities"), String.class));
            preference.setPreferredCategories(JSON.parseArray((String) preferenceMap.get("preferred_categories"), String.class));
            preference.setPreferredThemes(JSON.parseArray((String) preferenceMap.get("preferred_themes"), String.class));
            preference.setTravelStyle((String) preferenceMap.get("travel_style"));
            preference.setAccommodationPreference((String) preferenceMap.get("accommodation_preference"));
            // 处理时间戳类型
            if (preferenceMap.get("created_at") != null) {
                preference.setCreatedAt(preferenceMap.get("created_at").toString());
            }
            if (preferenceMap.get("updated_at") != null) {
                preference.setUpdatedAt(preferenceMap.get("updated_at").toString());
            }

            logger.info("获取用户偏好返回结果: {}", preference);
            return preference;
        } catch (Exception e) {
            logger.error("获取用户偏好失败: {}", e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean deleteUserPreference(String username) {
        logger.info("UserPreferenceServiceImpl.deleteUserPreference 开始执行");
        logger.info("参数: username={}", username);

        try {
            int count = userPreferenceMapper.deleteUserPreference(username);
            boolean result = count > 0;
            logger.info("删除用户偏好返回结果: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("删除用户偏好失败: {}", e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
