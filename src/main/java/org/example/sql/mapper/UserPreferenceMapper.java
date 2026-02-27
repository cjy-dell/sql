package org.example.sql.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.sql.model.UserPreference;

import java.util.Map;

@Mapper
public interface UserPreferenceMapper {
    int insertUserPreference(@Param("username") String username,
                             @Param("preferredCities") String preferredCities,
                             @Param("preferredCategories") String preferredCategories,
                             @Param("preferredThemes") String preferredThemes,
                             @Param("travelStyle") String travelStyle,
                             @Param("accommodationPreference") String accommodationPreference);

    int updateUserPreference(@Param("username") String username,
                             @Param("preferredCities") String preferredCities,
                             @Param("preferredCategories") String preferredCategories,
                             @Param("preferredThemes") String preferredThemes,
                             @Param("travelStyle") String travelStyle,
                             @Param("accommodationPreference") String accommodationPreference);

    Map<String, Object> getUserPreferenceByUsername(@Param("username") String username);

    int deleteUserPreference(@Param("username") String username);
}
