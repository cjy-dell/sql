package org.example.sql.controller;

import org.example.sql.model.UserPreference;
import org.example.sql.service.UserPreferenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Arrays;

@RestController
@RequestMapping("/api/recommendations")
public class PersonalizedRecommendationController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserPreferenceService userPreferenceService;

    // 获取个性化推荐的景点
    @GetMapping("/attractions")
    public Map<String, Object> getPersonalizedAttractions(
            @RequestParam String username,
            @RequestParam(defaultValue = "10") int limit
    ) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 获取用户偏好
            UserPreference preference = userPreferenceService.getUserPreference(username);
            
            // 获取偏好推荐的景点
            List<Map<String, Object>> preferenceAttractions = new ArrayList<>();
            if (preference != null) {
                // 构建查询条件
                StringBuilder whereClause = new StringBuilder();
                List<Object> params = new ArrayList<>();

                // 地区作为主要筛选条件
                if (preference.getPreferredCities() != null && !preference.getPreferredCities().isEmpty()) {
                    whereClause.append("WHERE (");
                    for (int i = 0; i < preference.getPreferredCities().size(); i++) {
                        if (i > 0) {
                            whereClause.append(" OR ");
                        }
                        whereClause.append("a.address LIKE ?");
                        params.add("%" + preference.getPreferredCities().get(i) + "%");
                    }
                    whereClause.append(")");
                }

                // 景点类型作为次要筛选条件
                if (preference.getPreferredThemes() != null && !preference.getPreferredThemes().isEmpty()) {
                    if (whereClause.length() == 0) {
                        whereClause.append("WHERE (");
                    } else {
                        whereClause.append(" AND (");
                    }
                    for (int i = 0; i < preference.getPreferredThemes().size(); i++) {
                        if (i > 0) {
                            whereClause.append(" OR ");
                        }
                        whereClause.append("a.name LIKE ? OR d.description LIKE ?");
                        params.add("%" + preference.getPreferredThemes().get(i) + "%");
                        params.add("%" + preference.getPreferredThemes().get(i) + "%");
                    }
                    whereClause.append(")");
                }

                // 查询景点数据
                String sql = "SELECT " +
                        "a.attraction_id as id, " +
                        "a.name, " +
                        "a.rating, " +
                        "a.review_count as reviewCount, " +
                        "a.address, " +
                        "d.description, " +
                        "MIN(i.image_url) as imageUrl " +
                        "FROM " +
                        "attractions a " +
                        "LEFT JOIN " +
                        "attraction_details d ON a.attraction_id = d.attraction_id " +
                        "LEFT JOIN " +
                        "attraction_images i ON a.attraction_id = i.attraction_id " +
                        whereClause.toString() +
                        "GROUP BY " +
                        "a.attraction_id, a.name, a.rating, a.review_count, a.address, d.description " +
                        "ORDER BY " +
                        "a.rating DESC " +
                        "LIMIT ?";

                params.add(limit);
                preferenceAttractions = jdbcTemplate.queryForList(sql, params.toArray());
            }
            
            // 如果没有偏好推荐，使用默认推荐
            if (preferenceAttractions.isEmpty()) {
                preferenceAttractions = getDefaultAttractions(limit);
            }
            
            // 获取用户收藏的景点
            List<Map<String, Object>> collectedAttractions = new ArrayList<>();
            try {
                collectedAttractions = getUserCollectedAttractions(username, limit);
            } catch (Exception e) {
                // 如果获取收藏失败，忽略错误，继续使用偏好推荐
                e.printStackTrace();
            }
            
            // 融合推荐结果
            List<Map<String, Object>> mergedAttractions = new ArrayList<>();
            Set<Long> addedIds = new HashSet<>();
            
            // 先添加收藏的景点（优先级高）
            for (Map<String, Object> attraction : collectedAttractions) {
                Long id = ((Number) attraction.get("id")).longValue();
                if (!addedIds.contains(id) && mergedAttractions.size() < limit) {
                    mergedAttractions.add(attraction);
                    addedIds.add(id);
                }
            }
            
            // 再添加偏好推荐的景点，补充到总数
            for (Map<String, Object> attraction : preferenceAttractions) {
                Long id = ((Number) attraction.get("id")).longValue();
                if (!addedIds.contains(id) && mergedAttractions.size() < limit) {
                    mergedAttractions.add(attraction);
                    addedIds.add(id);
                }
            }
            
            // 如果还是不够，添加默认推荐
            if (mergedAttractions.size() < limit) {
                List<Map<String, Object>> defaultAttractions = getDefaultAttractions(limit - mergedAttractions.size());
                for (Map<String, Object> attraction : defaultAttractions) {
                    Long id = ((Number) attraction.get("id")).longValue();
                    if (!addedIds.contains(id) && mergedAttractions.size() < limit) {
                        mergedAttractions.add(attraction);
                        addedIds.add(id);
                    }
                }
            }

            result.put("status", "success");
            result.put("attractions", mergedAttractions);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("status", "error");
            result.put("message", "获取个性化推荐失败：" + e.getMessage());
            result.put("attractions", getDefaultAttractions(limit));
        }

        return result;
    }

    // 获取个性化推荐的攻略
    @GetMapping("/strategies")
    public Map<String, Object> getPersonalizedStrategies(
            @RequestParam String username,
            @RequestParam(defaultValue = "10") int limit
    ) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 获取用户偏好
            UserPreference preference = userPreferenceService.getUserPreference(username);
            
            // 获取偏好推荐的攻略
            List<Map<String, Object>> preferenceStrategies = new ArrayList<>();
            if (preference != null) {
                // 构建查询条件
                StringBuilder whereClause = new StringBuilder();
                List<Object> params = new ArrayList<>();

                // 地区作为主要筛选条件
                if (preference.getPreferredCities() != null && !preference.getPreferredCities().isEmpty()) {
                    whereClause.append("WHERE (");
                    for (int i = 0; i < preference.getPreferredCities().size(); i++) {
                        if (i > 0) {
                            whereClause.append(" OR ");
                        }
                        whereClause.append("destination LIKE ?");
                        params.add("%" + preference.getPreferredCities().get(i) + "%");
                    }
                    whereClause.append(")");
                }

                // 旅游类型作为次要筛选条件，匹配攻略的theme字段
                if (preference.getPreferredCategories() != null && !preference.getPreferredCategories().isEmpty()) {
                    if (whereClause.length() == 0) {
                        whereClause.append("WHERE (");
                    } else {
                        whereClause.append(" AND (");
                    }
                    for (int i = 0; i < preference.getPreferredCategories().size(); i++) {
                        if (i > 0) {
                            whereClause.append(" OR ");
                        }
                        whereClause.append("theme LIKE ?");
                        params.add("%" + preference.getPreferredCategories().get(i) + "%");
                    }
                    whereClause.append(")");
                }

                // 出行方式作为策略特有筛选条件
                if (preference.getTravelStyle() != null && !preference.getTravelStyle().isEmpty()) {
                    if (whereClause.length() == 0) {
                        whereClause.append("WHERE ");
                    } else {
                        whereClause.append(" AND ");
                    }
                    whereClause.append("transportation LIKE ?");
                    params.add("%" + preference.getTravelStyle() + "%");
                }

                // 住宿偏好作为策略特有筛选条件
                if (preference.getAccommodationPreference() != null && !preference.getAccommodationPreference().isEmpty()) {
                    if (whereClause.length() == 0) {
                        whereClause.append("WHERE ");
                    } else {
                        whereClause.append(" AND ");
                    }
                    whereClause.append("accommodation LIKE ?");
                    params.add("%" + preference.getAccommodationPreference() + "%");
                }

                // 查询攻略数据
                String sql = "SELECT " +
                        "id as id, " +
                        "theme, " +
                        "destination, " +
                        "experience as content, " +
                        "views as view_count, " +
                        "comment_count, " +
                        "likes " +
                        "FROM " +
                        "travel_guide " +
                        whereClause.toString() +
                        "ORDER BY " +
                        "views DESC " +
                        "LIMIT ?";

                params.add(limit);

                preferenceStrategies = jdbcTemplate.queryForList(sql, params.toArray());

                // 为每个攻略获取标签
                for (Map<String, Object> strategy : preferenceStrategies) {
                    Integer id = (Integer) strategy.get("id");
                    List<String> tags = getTagsByGuideId(id.longValue());
                    strategy.put("tags", String.join(",", tags));
                }
            }
            
            // 如果没有偏好推荐，使用默认推荐
            if (preferenceStrategies.isEmpty()) {
                preferenceStrategies = getDefaultStrategies(limit);
            }
            
            // 获取用户收藏的攻略
            List<Map<String, Object>> collectedStrategies = new ArrayList<>();
            try {
                collectedStrategies = getUserCollectedStrategies(username, limit);
            } catch (Exception e) {
                // 如果获取收藏失败，忽略错误，继续使用偏好推荐
                e.printStackTrace();
            }
            
            // 融合推荐结果
            List<Map<String, Object>> mergedStrategies = new ArrayList<>();
            Set<Long> addedIds = new HashSet<>();
            
            // 先添加收藏的攻略（优先级高）
            for (Map<String, Object> strategy : collectedStrategies) {
                Long id = ((Number) strategy.get("id")).longValue();
                if (!addedIds.contains(id) && mergedStrategies.size() < limit) {
                    mergedStrategies.add(strategy);
                    addedIds.add(id);
                }
            }
            
            // 再添加偏好推荐的攻略，补充到总数
            for (Map<String, Object> strategy : preferenceStrategies) {
                Long id = ((Number) strategy.get("id")).longValue();
                if (!addedIds.contains(id) && mergedStrategies.size() < limit) {
                    mergedStrategies.add(strategy);
                    addedIds.add(id);
                }
            }
            
            // 如果还是不够，添加默认推荐
            if (mergedStrategies.size() < limit) {
                List<Map<String, Object>> defaultStrategies = getDefaultStrategies(limit - mergedStrategies.size());
                for (Map<String, Object> strategy : defaultStrategies) {
                    Long id = ((Number) strategy.get("id")).longValue();
                    if (!addedIds.contains(id) && mergedStrategies.size() < limit) {
                        mergedStrategies.add(strategy);
                        addedIds.add(id);
                    }
                }
            }

            result.put("success", true);
            result.put("data", mergedStrategies);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取个性化推荐失败：" + e.getMessage());
            result.put("data", getDefaultStrategies(limit));
        }

        return result;
    }

    // 获取默认景点推荐
    private List<Map<String, Object>> getDefaultAttractions(int limit) {
        String sql = "SELECT " +
                "a.attraction_id as id, " +
                "a.name, " +
                "a.rating, " +
                "a.review_count as reviewCount, " +
                "a.address, " +
                "d.description, " +
                "MIN(i.image_url) as imageUrl " +
                "FROM " +
                "attractions a " +
                "LEFT JOIN " +
                "attraction_details d ON a.attraction_id = d.attraction_id " +
                "LEFT JOIN " +
                "attraction_images i ON a.attraction_id = i.attraction_id " +
                "GROUP BY " +
                "a.attraction_id, a.name, a.rating, a.review_count, a.address, d.description " +
                "ORDER BY " +
                "a.rating DESC " +
                "LIMIT ?";

        return jdbcTemplate.queryForList(sql, limit);
    }

    // 获取默认攻略推荐
    private List<Map<String, Object>> getDefaultStrategies(int limit) {
        String sql = "SELECT " +
                "id as id, " +
                "theme, " +
                "destination, " +
                "experience as content, " +
                "views as view_count, " +
                "comment_count, " +
                "likes " +
                "FROM " +
                "travel_guide " +
                "ORDER BY " +
                "views DESC " +
                "LIMIT ?";

        List<Map<String, Object>> strategies = jdbcTemplate.queryForList(sql, limit);

        // 为每个攻略获取标签
        for (Map<String, Object> strategy : strategies) {
            Integer id = (Integer) strategy.get("id");
            List<String> tags = getTagsByGuideId(id.longValue());
            strategy.put("tags", String.join(",", tags));
        }

        return strategies;
    }

    // 根据攻略ID获取标签
    private List<String> getTagsByGuideId(Long guideId) {
        String sql = "SELECT tag FROM travel_tags WHERE guide_id = ?";
        return jdbcTemplate.queryForList(sql, String.class, guideId);
    }
    
    // 获取用户收藏的景点
    private List<Map<String, Object>> getUserCollectedAttractions(String username, int limit) {
        String sql = "SELECT " +
                "a.attraction_id as id, " +
                "a.name, " +
                "a.rating, " +
                "a.review_count as reviewCount, " +
                "a.address, " +
                "d.description, " +
                "MIN(i.image_url) as imageUrl " +
                "FROM " +
                "attractions a " +
                "LEFT JOIN " +
                "attraction_details d ON a.attraction_id = d.attraction_id " +
                "LEFT JOIN " +
                "attraction_images i ON a.attraction_id = i.attraction_id " +
                "INNER JOIN " +
                "user_collections c ON a.attraction_id = c.attraction_id " +
                "WHERE " +
                "c.username = ? " +
                "GROUP BY " +
                "a.attraction_id, a.name, a.rating, a.review_count, a.address, d.description " +
                "ORDER BY " +
                "a.rating DESC " +
                "LIMIT ?";
        
        return jdbcTemplate.queryForList(sql, username, limit);
    }
    
    // 获取用户收藏的攻略
    private List<Map<String, Object>> getUserCollectedStrategies(String username, int limit) {
        String sql = "SELECT " +
                "t.id as id, " +
                "t.theme, " +
                "t.destination, " +
                "t.experience as content, " +
                "t.views as view_count, " +
                "t.comment_count, " +
                "t.likes " +
                "FROM " +
                "travel_guide t " +
                "INNER JOIN " +
                "user_strategy_collections c ON t.id = c.strategy_id " +
                "WHERE " +
                "c.username = ? " +
                "ORDER BY " +
                "t.views DESC " +
                "LIMIT ?";
        
        List<Map<String, Object>> strategies = jdbcTemplate.queryForList(sql, username, limit);
        
        // 为每个攻略获取标签
        for (Map<String, Object> strategy : strategies) {
            Integer id = (Integer) strategy.get("id");
            List<String> tags = getTagsByGuideId(id.longValue());
            strategy.put("tags", String.join(",", tags));
        }
        
        return strategies;
    }

    // 获取出行和住宿类型
    @GetMapping("/types")
    public Map<String, Object> getTravelTypes() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 获取出行方式类型
            String transportSql = "SELECT DISTINCT transportation FROM travel_guide WHERE transportation IS NOT NULL AND transportation != ''";
            List<String> transportTypes = jdbcTemplate.queryForList(transportSql, String.class);

            // 获取住宿类型
            String accommodationSql = "SELECT DISTINCT accommodation FROM travel_guide WHERE accommodation IS NOT NULL AND accommodation != ''";
            List<String> accommodationTypes = jdbcTemplate.queryForList(accommodationSql, String.class);

            // 去重并整理数据
            Set<String> uniqueTransport = new HashSet<>(transportTypes);
            Set<String> uniqueAccommodation = new HashSet<>(accommodationTypes);

            // 提取主要类型
            List<String> mainTransportTypes = extractMainTypes(uniqueTransport);
            List<String> mainAccommodationTypes = extractMainTypes(uniqueAccommodation);

            result.put("status", "success");
            result.put("transportTypes", mainTransportTypes);
            result.put("accommodationTypes", mainAccommodationTypes);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("status", "error");
            result.put("message", "获取出行和住宿类型失败：" + e.getMessage());
            // 提供默认类型
            result.put("transportTypes", Arrays.asList("飞机", "火车", "自驾", "公交/长途汽车", "骑行", "徒步"));
            result.put("accommodationTypes", Arrays.asList("酒店", "青年旅社", "民宿", "度假村", "露营"));
        }

        return result;
    }

    // 提取主要类型
    private List<String> extractMainTypes(Set<String> types) {
        List<String> mainTypes = new ArrayList<>();
        Map<String, Integer> typeCount = new HashMap<>();

        // 定义有效的交通方式关键词
        Set<String> validTransportModes = new HashSet<>(Arrays.asList(
            "飞机", "高铁", "火车", "自驾", "汽车", "公交", "地铁", "骑行", "徒步", "轮船"
        ));

        // 定义有效的住宿类型关键词
        Set<String> validAccommodationTypes = new HashSet<>(Arrays.asList(
            "酒店", "民宿", "青年旅社", "度假村", "露营", "公寓", "客栈", "旅馆"
        ));

        // 统计每种类型的出现次数
        for (String type : types) {
            if (type != null && !type.isEmpty()) {
                // 分割可能包含多个类型的字符串
                String[] parts = type.split("[,，]");
                for (String part : parts) {
                    String trimmedPart = part.trim();
                    if (!trimmedPart.isEmpty()) {
                        // 检查是否是有效的交通方式
                        boolean isTransportMode = validTransportModes.stream().anyMatch(mode -> trimmedPart.contains(mode));
                        if (isTransportMode) {
                            // 提取具体的交通方式
                            for (String mode : validTransportModes) {
                                if (trimmedPart.contains(mode)) {
                                    typeCount.put(mode, typeCount.getOrDefault(mode, 0) + 1);
                                    break;
                                }
                            }
                        } else {
                            // 检查是否是有效的住宿类型
                            boolean isAccommodationType = validAccommodationTypes.stream().anyMatch(typeName -> trimmedPart.contains(typeName));
                            if (isAccommodationType) {
                                // 提取具体的住宿类型
                                for (String typeName : validAccommodationTypes) {
                                    if (trimmedPart.contains(typeName)) {
                                        typeCount.put(typeName, typeCount.getOrDefault(typeName, 0) + 1);
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 按出现次数排序并取前几个主要类型
        List<Map.Entry<String, Integer>> sortedTypes = new ArrayList<>(typeCount.entrySet());
        sortedTypes.sort(Map.Entry.comparingByValue(Collections.reverseOrder()));

        for (int i = 0; i < Math.min(sortedTypes.size(), 6); i++) {
            mainTypes.add(sortedTypes.get(i).getKey());
        }

        // 如果没有足够的类型，添加默认值
        if (mainTypes.isEmpty()) {
            return new ArrayList<>();
        }

        return mainTypes;
    }

    // 获取热门旅游标签
    @GetMapping("/tags")
    public Map<String, Object> getPopularTags() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 获取热门标签
            String tagSql = "SELECT tag, COUNT(*) as count FROM travel_tags GROUP BY tag ORDER BY count DESC LIMIT 20";
            List<Map<String, Object>> tagResults = jdbcTemplate.queryForList(tagSql);

            List<String> popularTags = new ArrayList<>();
            for (Map<String, Object> tagResult : tagResults) {
                popularTags.add((String) tagResult.get("tag"));
            }

            result.put("status", "success");
            result.put("tags", popularTags);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("status", "error");
            result.put("message", "获取热门标签失败：" + e.getMessage());
            // 提供默认标签
            result.put("tags", Arrays.asList(
                "历史文化", "自然风光", "美食", "购物", "探险", "休闲度假", "亲子", "蜜月", "自驾", "民俗"
            ));
        }

        return result;
    }
}
