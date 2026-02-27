package org.example.sql.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Date;

@RestController
@RequestMapping("/api/strategies")
public class StrategyController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 获取所有攻略（支持分页和筛选）
    @GetMapping
    public Map<String, Object> getAllStrategies(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String heat
    ) {
        // 计算偏移量
        int offset = (page - 1) * pageSize;
        
        // 构建筛选条件
        StringBuilder whereClause = new StringBuilder();
        List<Object> params = new ArrayList<>();
        
        // 地区筛选
        if (region != null && !region.isEmpty()) {
            whereClause.append("WHERE ");
            // 处理特殊地区的匹配
            if (region.equals("内蒙古")) {
                whereClause.append("(destination LIKE ? OR destination LIKE ?) ");
                params.add("内蒙古%");
                params.add("内蒙古自治区%");
            } else if (region.equals("广西")) {
                whereClause.append("(destination LIKE ? OR destination LIKE ?) ");
                params.add("广西%");
                params.add("广西壮族自治区%");
            } else if (region.equals("新疆")) {
                whereClause.append("(destination LIKE ? OR destination LIKE ?) ");
                params.add("新疆%");
                params.add("新疆维吾尔自治区%");
            } else if (region.equals("北京")) {
                whereClause.append("destination LIKE ? ");
                params.add("北京%");
            } else if (region.equals("上海")) {
                whereClause.append("(destination LIKE ? OR destination LIKE ?) ");
                params.add("上海%");
                params.add("上海市%");
            } else if (region.equals("天津")) {
                whereClause.append("destination LIKE ? ");
                params.add("天津%");
            } else if (region.equals("重庆")) {
                whereClause.append("(destination LIKE ? OR destination LIKE ?) ");
                params.add("重庆%");
                params.add("重庆市%");
            } else {
                // 对于普通地区，匹配以地区名称开头的所有目的地
                whereClause.append("destination LIKE ? ");
                params.add(region + "%");
            }
        }
        
        // 搜索功能
        if (search != null && !search.isEmpty()) {
            if (whereClause.length() == 0) {
                whereClause.append("WHERE ");
            } else {
                whereClause.append("AND ");
            }
            whereClause.append("(theme LIKE ? OR destination LIKE ? OR experience LIKE ?) ");
            params.add("%" + search + "%");
            params.add("%" + search + "%");
            params.add("%" + search + "%");
        }
        
        // 热度筛选
        if (heat != null && !heat.isEmpty()) {
            if (whereClause.length() == 0) {
                whereClause.append("WHERE ");
            } else {
                whereClause.append("AND ");
            }
            if ("high".equals(heat)) {
                whereClause.append("views > 500 ");
            } else if ("low".equals(heat)) {
                whereClause.append("views < 500 ");
            }
        }
        
        // 查询攻略数据
        String sql = "SELECT " +
                "id as id, " +
                "theme, " +
                "destination, " +
                "experience, " +
                "views, " +
                "comment_count, " +
                "likes, " +
                "'' as imageUrl " +
                "FROM " +
                "travel_guide " +
                whereClause.toString() +
                "ORDER BY " +
                "id ASC " +
                "LIMIT ? OFFSET ?";
        
        // 添加分页参数
        params.add(pageSize);
        params.add(offset);
        
        List<Map<String, Object>> strategies = jdbcTemplate.queryForList(sql, params.toArray());
        
        // 为每个攻略获取标签
        for (Map<String, Object> strategy : strategies) {
            Integer id = (Integer) strategy.get("id");
            List<String> tags = getTagsByGuideId(id.longValue());
            strategy.put("tags", String.join(",", tags));
        }
        
        // 查询总记录数
        String countSql = "SELECT COUNT(*) as total FROM travel_guide " + whereClause.toString();
        List<Object> countParams = new ArrayList<>(params.subList(0, params.size() - 2)); // 移除分页参数
        int total = jdbcTemplate.queryForObject(countSql, countParams.toArray(), Integer.class);
        
        // 计算总页数
        int totalPages = (total + pageSize - 1) / pageSize;
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("strategies", strategies);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", totalPages);
        
        return result;
    }
    
    // 获取攻略详情
    @GetMapping("/{id}")
    public Map<String, Object> getStrategyById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 增加浏览量
            jdbcTemplate.update("UPDATE travel_guide SET views = views + 1 WHERE id = ?", id);
            
            String sql = "SELECT " +
                    "id as id, " +
                    "theme, " +
                    "destination, " +
                    "experience, " +
                    "transportation, " +
                    "accommodation, " +
                    "attractions, " +
                    "food, " +
                    "tips, " +
                    "views, " +
                    "comment_count, " +
                    "likes, " +
                    "'' as imageUrl " +
                    "FROM " +
                    "travel_guide " +
                    "WHERE " +
                    "id = ?";
            
            Map<String, Object> strategy = jdbcTemplate.queryForMap(sql, id);
            
            // 获取标签
            List<String> tags = getTagsByGuideId(id);
            strategy.put("tags", String.join(",", tags));
            
            result.put("success", true);
            result.put("data", strategy);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取攻略详情失败：" + e.getMessage());
        }
        return result;
    }
    
    // 获取所有目的地列表
    @GetMapping("/destinations")
    public List<Map<String, Object>> getDestinations() {
        String sql = "SELECT DISTINCT destination FROM travel_guide ORDER BY destination ASC";
        return jdbcTemplate.queryForList(sql);
    }
    
    // 获取所有地区列表
    @GetMapping("/regions")
    public List<Map<String, Object>> getRegions() {
        // 定义地区映射关系
        Map<String, String> regionMap = new HashMap<>();
        regionMap.put("内蒙古", "内蒙古");
        regionMap.put("内蒙古自治区", "内蒙古");
        regionMap.put("北京", "北京");
        regionMap.put("上海市", "上海");
        regionMap.put("天津", "天津");
        regionMap.put("重庆市", "重庆");
        regionMap.put("广西", "广西");
        regionMap.put("广西壮族自治区", "广西");
        regionMap.put("新疆", "新疆");
        regionMap.put("新疆维吾尔自治区", "新疆");
        
        // 获取所有目的地
        String sql = "SELECT DISTINCT destination FROM travel_guide";
        List<Map<String, Object>> destinations = jdbcTemplate.queryForList(sql);
        
        // 提取并标准化地区信息
        Set<String> regions = new HashSet<>();
        for (Map<String, Object> destination : destinations) {
            String dest = (String) destination.get("destination");
            String region = extractRegion(dest, regionMap);
            if (region != null && !region.isEmpty()) {
                regions.add(region);
            }
        }
        
        // 转换为列表并排序
        List<Map<String, Object>> result = new ArrayList<>();
        List<String> sortedRegions = new ArrayList<>(regions);
        Collections.sort(sortedRegions);
        for (String region : sortedRegions) {
            Map<String, Object> map = new HashMap<>();
            map.put("region", region);
            result.add(map);
        }
        
        return result;
    }
    
    // 提取地区信息
    private String extractRegion(String destination, Map<String, String> regionMap) {
        // 检查是否在映射表中
        for (Map.Entry<String, String> entry : regionMap.entrySet()) {
            if (destination.startsWith(entry.getKey())) {
                return entry.getValue();
            }
        }
        
        // 处理其他地区
        if (destination.contains("省")) {
            return destination.substring(0, destination.indexOf("省"));
        } else if (destination.contains("自治区")) {
            return destination.substring(0, destination.indexOf("自治区"));
        } else if (destination.contains("市") && !destination.contains("省") && !destination.contains("自治区")) {
            return destination.substring(0, destination.indexOf("市"));
        } else {
            // 对于像"云南丽江古城"这样的格式，提取地区信息
            // 常见地区名称长度为2-3个字符
            if (destination.length() >= 2) {
                // 检查是否为常见地区
                String[] commonRegions = {"云南", "四川", "广东", "广西", "湖南", "湖北", "河南", "河北", "山东", "山西", "陕西", "甘肃", "青海", "江苏", "浙江", "安徽", "福建", "江西", "贵州", "辽宁", "吉林", "黑龙江", "海南", "台湾", "西藏", "宁夏", "内蒙古", "新疆"};
                for (String region : commonRegions) {
                    if (destination.startsWith(region)) {
                        return region;
                    }
                }
                // 如果不是常见地区，返回前两个字符
                return destination.substring(0, 2);
            }
        }
        
        return destination;
    }
    
    // 根据攻略ID获取标签
    private List<String> getTagsByGuideId(Long guideId) {
        String sql = "SELECT tag FROM travel_tags WHERE guide_id = ?";
        return jdbcTemplate.queryForList(sql, String.class, guideId);
    }
    
    // 增加评论数
    @PostMapping("/{id}/comments/increment")
    public Map<String, Object> incrementComments(@PathVariable Long id) {
        jdbcTemplate.update("UPDATE travel_guide SET comments = comments + 1 WHERE id = ?", id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        return result;
    }
    
    // 增加点赞数
    @PostMapping("/{id}/likes/increment")
    public Map<String, Object> incrementLikes(@PathVariable Long id) {
        jdbcTemplate.update("UPDATE travel_guide SET likes = likes + 1 WHERE id = ?", id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        return result;
    }
    
    // 测试端点
    @GetMapping("/test")
    public String test() {
        return "Strategy API is working!";
    }
    
    // 获取热门攻略（按浏览量排序）
    @GetMapping("/hot")
    public Map<String, Object> getHotStrategies(@RequestParam(defaultValue = "6") int limit) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 查询热门攻略数据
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
            
            result.put("success", true);
            result.put("data", strategies);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取热门攻略失败：" + e.getMessage());
            result.put("data", new ArrayList<>());
        }
        
        return result;
    }
    
    // 获取攻略评论列表
    @GetMapping("/{id}/comments")
    public Map<String, Object> getStrategyComments(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 计算偏移量
            int offset = (page - 1) * pageSize;
            
            // 查询评论数据
            String sql = "SELECT " +
                    "c.comment_id as id, " +
                    "c.username, " +
                    "c.rating, " +
                    "c.content, " +
                    "c.comment_time as commentTime, " +
                    "c.likes " +
                    "FROM " +
                    "strategy_comments c " +
                    "WHERE " +
                    "c.strategy_id = ? " +
                    "ORDER BY " +
                    "c.comment_time DESC " +
                    "LIMIT ? OFFSET ?";
            
            List<Map<String, Object>> comments = jdbcTemplate.queryForList(sql, id, pageSize, offset);
            
            // 查询每条评论的图片
            for (Map<String, Object> comment : comments) {
                int commentId = (int) comment.get("id");
                String imageSql = "SELECT image_url as imageUrl FROM strategy_comment_images WHERE comment_id = ?";
                List<Map<String, Object>> images = jdbcTemplate.queryForList(imageSql, commentId);
                comment.put("images", images);
            }
            
            // 查询总记录数
            String countSql = "SELECT COUNT(*) as total FROM strategy_comments WHERE strategy_id = ?";
            int total = jdbcTemplate.queryForObject(countSql, Integer.class, id);
            
            // 计算总页数
            int totalPages = (total + pageSize - 1) / pageSize;
            
            result.put("status", "success");
            result.put("comments", comments);
            result.put("total", total);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("totalPages", totalPages);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("status", "error");
            result.put("message", "获取评论列表失败：" + e.getMessage());
            result.put("comments", new ArrayList<>());
            result.put("total", 0);
        }
        
        return result;
    }
    
    // 发表评论
    @PostMapping("/comments")
    public Map<String, Object> addStrategyComment(
            @RequestParam int strategyId,
            @RequestParam String username,
            @RequestParam float rating,
            @RequestParam String content,
            @RequestParam(value = "images", required = false) MultipartFile[] images) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 插入评论数据
            String sql = "INSERT INTO strategy_comments (strategy_id, username, rating, content) VALUES (?, ?, ?, ?)";
            jdbcTemplate.update(sql, strategyId, username, rating, content);
            
            // 获取刚插入的评论ID
            String lastInsertIdSql = "SELECT LAST_INSERT_ID() as commentId";
            int commentId = jdbcTemplate.queryForObject(lastInsertIdSql, Integer.class);
            
            // 处理图片上传
            if (images != null && images.length > 0) {
                // 创建存储目录 - 使用绝对路径
                String uploadDir = System.getProperty("user.dir") + "/src/main/resources/static/strategy_comment_images";
                File dir = new File(uploadDir);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                
                // 保存图片并插入数据库
                for (MultipartFile image : images) {
                    if (!image.isEmpty()) {
                        // 生成唯一文件名
                        String originalFilename = image.getOriginalFilename();
                        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
                        String filename = UUID.randomUUID().toString() + fileExtension;
                        
                        // 保存文件
                        File dest = new File(dir, filename);
                        image.transferTo(dest);
                        
                        // 构建图片URL
                        String imageUrl = "/strategy_comment_images/" + filename;
                        
                        // 插入图片记录
                        String imageSql = "INSERT INTO strategy_comment_images (comment_id, image_url) VALUES (?, ?)";
                        jdbcTemplate.update(imageSql, commentId, imageUrl);
                    }
                }
            }
            
            // 更新攻略的评论数
            String updateSql = "UPDATE travel_guide SET comment_count = comment_count + 1 WHERE id = ?";
            jdbcTemplate.update(updateSql, strategyId);
            
            result.put("status", "success");
            result.put("message", "评论发表成功");
        } catch (Exception e) {
            e.printStackTrace();
            result.put("status", "error");
            result.put("message", "发表评论失败：" + e.getMessage());
        }
        
        return result;
    }
    
    // 删除评论
    @DeleteMapping("/comments/{id}")
    public Map<String, Object> deleteStrategyComment(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 先获取评论信息
            String getCommentSql = "SELECT strategy_id FROM strategy_comments WHERE comment_id = ?";
            Map<String, Object> comment = jdbcTemplate.queryForMap(getCommentSql, id);
            int strategyId = (int) comment.get("strategy_id");
            
            // 删除评论图片
            String deleteImagesSql = "DELETE FROM strategy_comment_images WHERE comment_id = ?";
            jdbcTemplate.update(deleteImagesSql, id);
            
            // 删除评论
            String deleteCommentSql = "DELETE FROM strategy_comments WHERE comment_id = ?";
            int rows = jdbcTemplate.update(deleteCommentSql, id);
            
            if (rows > 0) {
                // 更新攻略的评论数
                String updateSql = "UPDATE travel_guide SET comment_count = comment_count - 1 WHERE id = ?";
                jdbcTemplate.update(updateSql, strategyId);
                
                result.put("status", "success");
                result.put("message", "评论删除成功");
            } else {
                result.put("status", "error");
                result.put("message", "评论不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("status", "error");
            result.put("message", "删除评论失败：" + e.getMessage());
        }
        
        return result;
    }
    
    // 点赞评论
    @PostMapping("/comments/{id}/like")
    public Map<String, Object> likeStrategyComment(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 更新评论的点赞数
            String sql = "UPDATE strategy_comments SET likes = likes + 1 WHERE comment_id = ?";
            int rows = jdbcTemplate.update(sql, id);
            
            if (rows > 0) {
                result.put("status", "success");
                result.put("message", "点赞成功");
            } else {
                result.put("status", "error");
                result.put("message", "评论不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("status", "error");
            result.put("message", "点赞失败：" + e.getMessage());
        }
        
        return result;
    }
    
    // 收藏攻略
    @PostMapping("/collect")
    public Map<String, Object> collectStrategy(
            @RequestParam String username,
            @RequestParam int strategyId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 检查是否已经收藏
            String checkSql = "SELECT COUNT(*) FROM user_strategy_collections WHERE username = ? AND strategy_id = ?";
            Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, username, strategyId);
            
            if (count > 0) {
                // 已经收藏，取消收藏
                String deleteSql = "DELETE FROM user_strategy_collections WHERE username = ? AND strategy_id = ?";
                jdbcTemplate.update(deleteSql, username, strategyId);
                result.put("status", "success");
                result.put("action", "uncollect");
                result.put("message", "取消收藏成功");
            } else {
                // 未收藏，添加收藏
                String insertSql = "INSERT INTO user_strategy_collections (username, strategy_id) VALUES (?, ?)";
                jdbcTemplate.update(insertSql, username, strategyId);
                result.put("status", "success");
                result.put("action", "collect");
                result.put("message", "收藏成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("status", "error");
            result.put("message", "操作失败：" + e.getMessage());
        }
        
        return result;
    }
    
    // 检查攻略是否被收藏
    @GetMapping("/is_collected")
    public Map<String, Object> isCollected(
            @RequestParam String username,
            @RequestParam int strategyId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String sql = "SELECT COUNT(*) FROM user_strategy_collections WHERE username = ? AND strategy_id = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username, strategyId);
            result.put("status", "success");
            result.put("is_collected", count > 0);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("status", "error");
            result.put("is_collected", false);
        }
        
        return result;
    }
    
    // 获取用户收藏的攻略列表
    @GetMapping("/collections")
    public Map<String, Object> getUserCollections(
            @RequestParam String username,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 计算偏移量
            int offset = (page - 1) * pageSize;
            
            // 查询收藏的攻略数据
            String sql = "SELECT " +
                    "t.id as id, " +
                    "t.theme, " +
                    "t.destination, " +
                    "t.experience, " +
                    "t.views, " +
                    "t.comment_count, " +
                    "t.likes, " +
                    "'' as imageUrl " +
                    "FROM " +
                    "travel_guide t " +
                    "INNER JOIN " +
                    "user_strategy_collections c ON t.id = c.strategy_id " +
                    "WHERE " +
                    "c.username = ? " +
                    "ORDER BY " +
                    "c.collection_time DESC " +
                    "LIMIT ? OFFSET ?";
            
            List<Map<String, Object>> strategies = jdbcTemplate.queryForList(sql, username, pageSize, offset);
            
            // 为每个攻略获取标签
            for (Map<String, Object> strategy : strategies) {
                Integer id = (Integer) strategy.get("id");
                List<String> tags = getTagsByGuideId(id.longValue());
                strategy.put("tags", String.join(",", tags));
            }
            
            // 查询总记录数
            String countSql = "SELECT COUNT(*) as total FROM user_strategy_collections WHERE username = ?";
            int total = jdbcTemplate.queryForObject(countSql, Integer.class, username);
            
            // 计算总页数
            int totalPages = (total + pageSize - 1) / pageSize;
            
            result.put("status", "success");
            result.put("strategies", strategies);
            result.put("total", total);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("totalPages", totalPages);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("status", "error");
            result.put("message", "获取收藏列表失败：" + e.getMessage());
            result.put("strategies", new ArrayList<>());
            result.put("total", 0);
        }
        
        return result;
    }
    
    // 获取相关攻略推荐
    @GetMapping("/{id}/recommendations")
    public Map<String, Object> getStrategyRecommendations(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取当前攻略信息
            String currentStrategySql = "SELECT theme, destination FROM travel_guide WHERE id = ?";
            Map<String, Object> currentStrategy = jdbcTemplate.queryForMap(currentStrategySql, id);
            
            String theme = (String) currentStrategy.get("theme");
            String destination = (String) currentStrategy.get("destination");
            
            // 提取目的地中的地区信息
            String region = extractRegion(destination, new HashMap<>());
            
            // 构建推荐查询
            String sql = "SELECT " +
                    "id as id, " +
                    "theme, " +
                    "destination, " +
                    "views, " +
                    "comment_count, " +
                    "likes, " +
                    "'' as imageUrl " +
                    "FROM " +
                    "travel_guide " +
                    "WHERE " +
                    "id != ? AND " +
                    "(destination LIKE ? OR theme LIKE ?) " +
                    "ORDER BY " +
                    "views DESC " +
                    "LIMIT 4";
            
            List<Map<String, Object>> recommendations = jdbcTemplate.queryForList(
                    sql, 
                    id, 
                    "%" + region + "%", 
                    "%" + theme + "%"
            );
            
            // 为每个推荐攻略获取标签
            for (Map<String, Object> strategy : recommendations) {
                Integer strategyId = (Integer) strategy.get("id");
                List<String> tags = getTagsByGuideId(strategyId.longValue());
                strategy.put("tags", String.join(",", tags));
            }
            
            result.put("status", "success");
            result.put("recommendations", recommendations);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("status", "error");
            result.put("message", "获取推荐攻略失败：" + e.getMessage());
            result.put("recommendations", new ArrayList<>());
        }
        
        return result;
    }
    
    // 发布新攻略
    @PostMapping
    public Map<String, Object> createStrategy(@RequestParam Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取参数
            String theme = (String) params.get("theme");
            String destination = (String) params.get("destination");
            String transportation = (String) params.get("transportation");
            String accommodation = (String) params.get("accommodation");
            String attractions = (String) params.get("attractions");
            String food = (String) params.get("food");
            String tips = (String) params.get("tips");
            String experience = (String) params.get("experience");
            String tags = (String) params.get("tags");
            String username = (String) params.get("username");
            
            // 验证参数
            if (theme == null || destination == null || transportation == null || accommodation == null || 
                attractions == null || food == null || tips == null || experience == null) {
                result.put("success", false);
                result.put("message", "缺少必要参数");
                return result;
            }
            
            // 插入攻略数据
            String sql = "INSERT INTO travel_guide (theme, destination, transportation, accommodation, attractions, food, tips, experience, created_at, views, likes, comment_count, user_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 0, 0, 0, ?)";
            int rows = jdbcTemplate.update(sql, theme, destination, transportation, accommodation, attractions, food, tips, experience, new Date(), username);
            
            if (rows > 0) {
                // 获取刚插入的攻略ID
                String lastInsertIdSql = "SELECT LAST_INSERT_ID() as id";
                Integer guideId = jdbcTemplate.queryForObject(lastInsertIdSql, Integer.class);
                
                // 处理标签
                if (tags != null && !tags.isEmpty()) {
                    String[] tagArray = tags.split(",");
                    for (String tag : tagArray) {
                        String tagSql = "INSERT INTO travel_tags (guide_id, tag) VALUES (?, ?)";
                        jdbcTemplate.update(tagSql, guideId, tag.trim());
                    }
                }
                
                result.put("success", true);
                result.put("message", "攻略发布成功");
                result.put("data", guideId);
            } else {
                result.put("success", false);
                result.put("message", "攻略发布失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "攻略发布失败：" + e.getMessage());
        }
        
        return result;
    }
    
    // 获取用户的攻略列表
    @GetMapping("/user")
    public Map<String, Object> getUserStrategies(@RequestParam String username, @RequestParam(required = false) String status) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 构建查询SQL
            String sql = "SELECT " +
                    "id as id, " +
                    "theme, " +
                    "destination, " +
                    "experience, " +
                    "views, " +
                    "comment_count, " +
                    "likes, " +
                    "created_at as createdAt " +
                    "FROM " +
                    "travel_guide " +
                    "WHERE user_id = ?";
            
            // 添加状态过滤
            if (status != null && !status.equals("all")) {
                sql += " AND status = ?";
            }
            
            // 执行查询
            List<Map<String, Object>> strategies;
            if (status != null && !status.equals("all")) {
                strategies = jdbcTemplate.queryForList(sql, username, status);
            } else {
                strategies = jdbcTemplate.queryForList(sql, username);
            }
            
            // 为每个攻略获取标签
            for (Map<String, Object> strategy : strategies) {
                Integer id = (Integer) strategy.get("id");
                List<String> tagList = getTagsByGuideId(id.longValue());
                strategy.put("tags", String.join(",", tagList));
            }
            
            result.put("success", true);
            result.put("data", strategies);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取攻略列表失败：" + e.getMessage());
            result.put("data", new ArrayList<>());
        }
        
        return result;
    }
    
    // 更新攻略
    @PutMapping("/{id}")
    public Map<String, Object> updateStrategy(@PathVariable Long id, @RequestParam String theme, 
                                             @RequestParam String destination, @RequestParam String transportation, 
                                             @RequestParam String accommodation, @RequestParam String attractions, 
                                             @RequestParam String food, @RequestParam String tips, 
                                             @RequestParam String experience, @RequestParam String tags, 
                                             @RequestParam String status, @RequestParam String username) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 开始事务
            // 更新攻略基本信息
            String updateSql = "UPDATE travel_guide SET " +
                    "theme = ?, destination = ?, transportation = ?, accommodation = ?, " +
                    "attractions = ?, food = ?, tips = ?, experience = ?, status = ? " +
                    "WHERE id = ? AND user_id = ?";
            
            int rows = jdbcTemplate.update(updateSql, theme, destination, transportation, accommodation, 
                                          attractions, food, tips, experience, status, id, username);
            
            if (rows > 0) {
                // 删除旧标签
                String deleteTagsSql = "DELETE FROM travel_tags WHERE guide_id = ?";
                jdbcTemplate.update(deleteTagsSql, id);
                
                // 添加新标签
                if (tags != null && !tags.isEmpty()) {
                    String[] tagArray = tags.split(",");
                    String insertTagSql = "INSERT INTO travel_tags (guide_id, tag) VALUES (?, ?)";
                    
                    for (String tag : tagArray) {
                        if (!tag.trim().isEmpty()) {
                            jdbcTemplate.update(insertTagSql, id, tag.trim());
                        }
                    }
                }
                
                result.put("success", true);
                result.put("message", "攻略更新成功");
            } else {
                result.put("success", false);
                result.put("message", "攻略更新失败：攻略不存在或您无权更新");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "攻略更新失败：" + e.getMessage());
        }
        
        return result;
    }
    
    // 删除攻略
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteStrategy(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 开始事务
            // 先删除攻略的标签
            String deleteTagsSql = "DELETE FROM travel_tags WHERE guide_id = ?";
            jdbcTemplate.update(deleteTagsSql, id);
            
            // 再删除攻略
            String deleteStrategySql = "DELETE FROM travel_guide WHERE id = ?";
            int rows = jdbcTemplate.update(deleteStrategySql, id);
            
            if (rows > 0) {
                result.put("success", true);
                result.put("message", "攻略删除成功");
            } else {
                result.put("success", false);
                result.put("message", "攻略删除失败：攻略不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "攻略删除失败：" + e.getMessage());
        }
        
        return result;
    }
}