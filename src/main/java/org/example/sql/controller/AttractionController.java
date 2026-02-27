package org.example.sql.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.stream.Collectors;
import java.util.UUID;

@RestController
@RequestMapping("/api/attractions")
public class AttractionController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 获取所有景点（支持筛选）
    @GetMapping
    public Map<String, Object> getAllAttractions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(defaultValue = "rating") String sort,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String heat,
            @RequestParam(required = false) String rating,
            @RequestParam(required = false) String search
    ) {
        // 计算偏移量
        int offset = (page - 1) * pageSize;
        
        // 构建排序语句
        String orderBy = "a.attraction_id ASC";
        if (sort.equals("rating")) {
            orderBy = "a.rating DESC";
        } else if (sort.equals("name")) {
            orderBy = "a.name ASC";
        }
        
        // 构建筛选条件
        StringBuilder whereClause = new StringBuilder();
        List<Object> params = new ArrayList<>();
        
        // 地区筛选
        if (region != null && !region.isEmpty()) {
            // 根据城市名称获取城市ID
            Integer cityId = getCityIdByName(region);
            if (cityId != null) {
                whereClause.append("WHERE a.city_id = ? ");
                params.add(cityId);
            }
        }
        
        // 热度筛选
        if (heat != null && !heat.isEmpty()) {
            if (whereClause.length() == 0) {
                whereClause.append("WHERE ");
            } else {
                whereClause.append("AND ");
            }
            if (heat.equals("highest")) {
                whereClause.append("a.review_count >= 500 ");
            } else if (heat.equals("lowest")) {
                whereClause.append("a.review_count < 500 ");
            }
        }
        
        // 评分筛选
        if (rating != null && !rating.isEmpty()) {
            if (whereClause.length() == 0) {
                whereClause.append("WHERE ");
            } else {
                whereClause.append("AND ");
            }
            if (rating.equals("4.5+")) {
                whereClause.append("a.rating >= 4.5 ");
            } else if (rating.equals("4.0+")) {
                whereClause.append("a.rating >= 4.0 ");
            } else if (rating.equals("3.5+")) {
                whereClause.append("a.rating >= 3.5 ");
            } else if (rating.equals("3.0+")) {
                whereClause.append("a.rating >= 3.0 ");
            }
        }
        
        // 搜索筛选
        if (search != null && !search.isEmpty()) {
            if (whereClause.length() == 0) {
                whereClause.append("WHERE ");
            } else {
                whereClause.append("AND ");
            }
            whereClause.append("a.name LIKE ? ");
            params.add("%" + search + "%");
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
                orderBy + " " +
                "LIMIT ? OFFSET ?";
        
        // 添加分页参数
        params.add(pageSize);
        params.add(offset);
        
        List<Map<String, Object>> attractions = jdbcTemplate.queryForList(sql, params.toArray());
        
        // 查询总记录数
        String countSql = "SELECT COUNT(DISTINCT a.attraction_id) as total FROM attractions a " + whereClause.toString();
        List<Object> countParams = new ArrayList<>(params.subList(0, params.size() - 2)); // 移除分页参数
        int total = jdbcTemplate.queryForObject(countSql, countParams.toArray(), Integer.class);
        
        // 计算总页数
        int totalPages = (total + pageSize - 1) / pageSize;
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("attractions", attractions);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", totalPages);
        
        return result;
    }
    
    // 根据城市名称获取城市ID
    private Integer getCityIdByName(String cityName) {
        // 读取 citydata 目录中的所有 CSV 文件
        File cityDataDir = new File("citydata");
        if (cityDataDir.exists() && cityDataDir.isDirectory()) {
            File[] files = cityDataDir.listFiles((dir, name) -> name.endsWith(".csv"));
            if (files != null) {
                // 按文件名排序
                java.util.Arrays.sort(files, Comparator.comparing(File::getName));
                
                // 遍历文件，查找匹配的城市名称
                for (int i = 0; i < files.length; i++) {
                    String fileName = files[i].getName();
                    String currentCityName = fileName.replace(".csv", "");
                    if (currentCityName.equals(cityName)) {
                        // 城市ID = 索引 + 1
                        return i + 1;
                    }
                }
            }
        }
        return null;
    }

    // 获取景点详情
    @GetMapping("/{id}")
    public Map<String, Object> getAttractionById(@PathVariable Long id) {
        String sql = "SELECT " +
                "a.*, " +
                "d.description " +
                "FROM " +
                "attractions a " +
                "LEFT JOIN " +
                "attraction_details d ON a.attraction_id = d.attraction_id " +
                "WHERE " +
                "a.attraction_id = ?";
        return jdbcTemplate.queryForMap(sql, id);
    }

    // 获取景点图片
    @GetMapping("/{id}/images")
    public List<Map<String, Object>> getAttractionImages(@PathVariable Long id) {
        String sql = "SELECT " +
                "image_url as imageUrl " +
                "FROM " +
                "attraction_images " +
                "WHERE " +
                "attraction_id = ?";
        return jdbcTemplate.queryForList(sql, id);
    }

    // 按评分排序获取景点
    @GetMapping("/sort/rating")
    public List<Map<String, Object>> getAttractionsByRating() {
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
                "LIMIT 50";
        return jdbcTemplate.queryForList(sql);
    }

    // 按名称排序获取景点
    @GetMapping("/sort/name")
    public List<Map<String, Object>> getAttractionsByName() {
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
                "a.name ASC " +
                "LIMIT 50";
        return jdbcTemplate.queryForList(sql);
    }
    
    // 获取所有城市列表
    @GetMapping("/cities")
    public List<Map<String, Object>> getCities() {
        List<Map<String, Object>> cities = new ArrayList<>();
        
        // 读取 citydata 目录中的所有 CSV 文件
        File cityDataDir = new File("citydata");
        if (cityDataDir.exists() && cityDataDir.isDirectory()) {
            File[] files = cityDataDir.listFiles((dir, name) -> name.endsWith(".csv"));
            if (files != null) {
                for (File file : files) {
                    // 获取文件名（不含扩展名）作为城市名称
                    String cityName = file.getName().replace(".csv", "");
                    Map<String, Object> city = new HashMap<>();
                    city.put("name", cityName);
                    cities.add(city);
                }
            }
        }
        
        // 按城市名称排序
        cities.sort(Comparator.comparing(m -> (String) m.get("name")));
        
        return cities;
    }
    
    // 收藏景点
    @PostMapping("/collect")
    public Map<String, Object> collectAttraction(
            @RequestParam String username,
            @RequestParam int attractionId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 检查是否已经收藏
            String checkSql = "SELECT COUNT(*) FROM user_collections WHERE username = ? AND attraction_id = ?";
            Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, username, attractionId);
            
            if (count > 0) {
                // 已经收藏，取消收藏
                String deleteSql = "DELETE FROM user_collections WHERE username = ? AND attraction_id = ?";
                jdbcTemplate.update(deleteSql, username, attractionId);
                result.put("status", "success");
                result.put("action", "uncollect");
                result.put("message", "取消收藏成功");
            } else {
                // 未收藏，添加收藏
                String insertSql = "INSERT INTO user_collections (username, attraction_id) VALUES (?, ?)";
                jdbcTemplate.update(insertSql, username, attractionId);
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
    
    // 检查景点是否被收藏
    @GetMapping("/is_collected")
    public Map<String, Object> isCollected(
            @RequestParam String username,
            @RequestParam int attractionId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String sql = "SELECT COUNT(*) FROM user_collections WHERE username = ? AND attraction_id = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username, attractionId);
            result.put("status", "success");
            result.put("is_collected", count > 0);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("status", "error");
            result.put("is_collected", false);
        }
        
        return result;
    }
    
    // 获取用户收藏的景点列表
    @GetMapping("/collections")
    public Map<String, Object> getUserCollections(
            @RequestParam String username,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 计算偏移量
            int offset = (page - 1) * pageSize;
            
            // 查询收藏的景点数据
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
                    "c.collection_time DESC " +
                    "LIMIT ? OFFSET ?";
            
            List<Map<String, Object>> attractions = jdbcTemplate.queryForList(sql, username, pageSize, offset);
            
            // 查询总记录数
            String countSql = "SELECT COUNT(*) as total FROM user_collections WHERE username = ?";
            int total = jdbcTemplate.queryForObject(countSql, Integer.class, username);
            
            // 计算总页数
            int totalPages = (total + pageSize - 1) / pageSize;
            
            result.put("status", "success");
            result.put("attractions", attractions);
            result.put("total", total);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("totalPages", totalPages);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("status", "error");
            result.put("message", "获取收藏列表失败：" + e.getMessage());
            result.put("attractions", new ArrayList<>());
            result.put("total", 0);
        }
        
        return result;
    }
    
    // 获取景点评论列表
    @GetMapping("/{id}/comments")
    public Map<String, Object> getAttractionComments(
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
                    "attraction_comments c " +
                    "WHERE " +
                    "c.attraction_id = ? " +
                    "ORDER BY " +
                    "c.comment_time DESC " +
                    "LIMIT ? OFFSET ?";
            
            List<Map<String, Object>> comments = jdbcTemplate.queryForList(sql, id, pageSize, offset);
            
            // 查询每条评论的图片
            for (Map<String, Object> comment : comments) {
                int commentId = (int) comment.get("id");
                String imageSql = "SELECT image_url as imageUrl FROM comment_images WHERE comment_id = ?";
                List<Map<String, Object>> images = jdbcTemplate.queryForList(imageSql, commentId);
                comment.put("images", images);
            }
            
            // 查询总记录数
            String countSql = "SELECT COUNT(*) as total FROM attraction_comments WHERE attraction_id = ?";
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
    public Map<String, Object> addComment(
            @RequestParam int attractionId,
            @RequestParam String username,
            @RequestParam float rating,
            @RequestParam String content,
            @RequestParam(value = "images", required = false) MultipartFile[] images) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 插入评论数据
            String sql = "INSERT INTO attraction_comments (attraction_id, username, rating, content) VALUES (?, ?, ?, ?)";
            jdbcTemplate.update(sql, attractionId, username, rating, content);
            
            // 获取刚插入的评论ID
            String lastInsertIdSql = "SELECT LAST_INSERT_ID() as commentId";
            int commentId = jdbcTemplate.queryForObject(lastInsertIdSql, Integer.class);
            
            // 处理图片上传
            if (images != null && images.length > 0) {
                // 创建存储目录 - 使用绝对路径
                String uploadDir = System.getProperty("user.dir") + "/src/main/resources/static/comment_images";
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
                        String imageUrl = "/comment_images/" + filename;
                        
                        // 插入图片记录
                        String imageSql = "INSERT INTO comment_images (comment_id, image_url) VALUES (?, ?)";
                        jdbcTemplate.update(imageSql, commentId, imageUrl);
                    }
                }
            }
            
            // 更新景点的评论数
            String updateSql = "UPDATE attractions SET review_count = review_count + 1 WHERE attraction_id = ?";
            jdbcTemplate.update(updateSql, attractionId);
            
            result.put("status", "success");
            result.put("message", "评论发表成功");
        } catch (Exception e) {
            e.printStackTrace();
            result.put("status", "error");
            result.put("message", "发表评论失败：" + e.getMessage());
        }
        
        return result;
    }
    
    // 上传评论图片
    @PostMapping("/comments/{id}/images")
    public Map<String, Object> uploadCommentImage(
            @PathVariable Long id,
            @RequestParam("image") MultipartFile image) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 这里可以添加图片上传逻辑
            // 暂时返回成功
            result.put("status", "success");
            result.put("message", "图片上传成功");
        } catch (Exception e) {
            e.printStackTrace();
            result.put("status", "error");
            result.put("message", "图片上传失败：" + e.getMessage());
        }
        
        return result;
    }
    
    // 删除评论
    @DeleteMapping("/comments/{id}")
    public Map<String, Object> deleteComment(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 先获取评论信息，用于更新景点评论数
            String getCommentSql = "SELECT attraction_id FROM attraction_comments WHERE comment_id = ?";
            Map<String, Object> comment = jdbcTemplate.queryForMap(getCommentSql, id);
            int attractionId = (int) comment.get("attraction_id");
            
            // 删除评论图片
            String deleteImagesSql = "DELETE FROM comment_images WHERE comment_id = ?";
            jdbcTemplate.update(deleteImagesSql, id);
            
            // 删除评论
            String deleteCommentSql = "DELETE FROM attraction_comments WHERE comment_id = ?";
            int rows = jdbcTemplate.update(deleteCommentSql, id);
            
            if (rows > 0) {
                // 更新景点的评论数
                String updateSql = "UPDATE attractions SET review_count = review_count - 1 WHERE attraction_id = ?";
                jdbcTemplate.update(updateSql, attractionId);
                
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
    public Map<String, Object> likeComment(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 更新评论的点赞数
            String sql = "UPDATE attraction_comments SET likes = likes + 1 WHERE comment_id = ?";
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
    
    // 获取相关景点推荐
    @GetMapping("/{id}/recommendations")
    public Map<String, Object> getAttractionRecommendations(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取当前景点信息
            String currentAttractionSql = "SELECT a.*, d.description FROM attractions a LEFT JOIN attraction_details d ON a.attraction_id = d.attraction_id WHERE a.attraction_id = ?";
            Map<String, Object> currentAttraction = jdbcTemplate.queryForMap(currentAttractionSql, id);
            
            if (currentAttraction == null) {
                result.put("status", "error");
                result.put("message", "景点不存在");
                return result;
            }
            
            // 提取当前景点的城市ID和名称
            Integer cityId = (Integer) currentAttraction.get("city_id");
            String attractionName = (String) currentAttraction.get("name");
            
            // 提取关键词
            List<String> keywords = extractKeywords(attractionName);
            
            // 构建推荐景点的查询条件
            // 第一优先级：同城市 + 名字相似（包含相同关键词）的景点
            List<Map<String, Object>> firstPriorityAttractions = new ArrayList<>();
            if (!keywords.isEmpty()) {
                StringBuilder firstPrioritySql = new StringBuilder();
                firstPrioritySql.append("SELECT a.attraction_id as id, a.name, a.rating, a.review_count as reviewCount, a.address, d.description, MIN(i.image_url) as imageUrl ");
                firstPrioritySql.append("FROM attractions a LEFT JOIN attraction_details d ON a.attraction_id = d.attraction_id LEFT JOIN attraction_images i ON a.attraction_id = i.attraction_id ");
                firstPrioritySql.append("WHERE a.city_id = ? AND a.attraction_id != ? AND (");
                
                List<Object> params = new ArrayList<>();
                params.add(cityId);
                params.add(id);
                
                for (int i = 0; i < keywords.size(); i++) {
                    if (i > 0) {
                        firstPrioritySql.append(" OR ");
                    }
                    firstPrioritySql.append("a.name LIKE ?");
                    params.add("%" + keywords.get(i) + "%");
                }
                
                firstPrioritySql.append(") GROUP BY a.attraction_id, a.name, a.rating, a.review_count, a.address, d.description ORDER BY a.rating DESC");
                
                firstPriorityAttractions = jdbcTemplate.queryForList(firstPrioritySql.toString(), params.toArray());
            }
            
            // 第二优先级：同城市的其他景点
            String secondPrioritySql = "SELECT a.attraction_id as id, a.name, a.rating, a.review_count as reviewCount, a.address, d.description, MIN(i.image_url) as imageUrl " +
                    "FROM attractions a LEFT JOIN attraction_details d ON a.attraction_id = d.attraction_id LEFT JOIN attraction_images i ON a.attraction_id = i.attraction_id " +
                    "WHERE a.city_id = ? AND a.attraction_id != ? GROUP BY a.attraction_id, a.name, a.rating, a.review_count, a.address, d.description ORDER BY a.rating DESC";
            List<Map<String, Object>> secondPriorityAttractions = jdbcTemplate.queryForList(secondPrioritySql, cityId, id);
            
            // 第三优先级：名字相似但不同城市的景点
            List<Map<String, Object>> thirdPriorityAttractions = new ArrayList<>();
            if (!keywords.isEmpty()) {
                StringBuilder thirdPrioritySql = new StringBuilder();
                thirdPrioritySql.append("SELECT a.attraction_id as id, a.name, a.rating, a.review_count as reviewCount, a.address, d.description, MIN(i.image_url) as imageUrl ");
                thirdPrioritySql.append("FROM attractions a LEFT JOIN attraction_details d ON a.attraction_id = d.attraction_id LEFT JOIN attraction_images i ON a.attraction_id = i.attraction_id ");
                thirdPrioritySql.append("WHERE a.city_id != ? AND a.attraction_id != ? AND (");
                
                List<Object> params = new ArrayList<>();
                params.add(cityId);
                params.add(id);
                
                for (int i = 0; i < keywords.size(); i++) {
                    if (i > 0) {
                        thirdPrioritySql.append(" OR ");
                    }
                    thirdPrioritySql.append("a.name LIKE ?");
                    params.add("%" + keywords.get(i) + "%");
                }
                
                thirdPrioritySql.append(") GROUP BY a.attraction_id, a.name, a.rating, a.review_count, a.address, d.description ORDER BY a.rating DESC");
                
                thirdPriorityAttractions = jdbcTemplate.queryForList(thirdPrioritySql.toString(), params.toArray());
            }
            
            // 合并推荐结果，去重并排序
            List<Map<String, Object>> allRecommendations = new ArrayList<>();
            Set<Long> addedIds = new HashSet<>();
            
            // 添加第一优先级景点
            for (Map<String, Object> attraction : firstPriorityAttractions) {
                Long attractionId = ((Number) attraction.get("id")).longValue();
                if (!addedIds.contains(attractionId)) {
                    allRecommendations.add(attraction);
                    addedIds.add(attractionId);
                }
            }
            
            // 添加第二优先级景点
            for (Map<String, Object> attraction : secondPriorityAttractions) {
                Long attractionId = ((Number) attraction.get("id")).longValue();
                if (!addedIds.contains(attractionId)) {
                    allRecommendations.add(attraction);
                    addedIds.add(attractionId);
                }
            }
            
            // 添加第三优先级景点
            for (Map<String, Object> attraction : thirdPriorityAttractions) {
                Long attractionId = ((Number) attraction.get("id")).longValue();
                if (!addedIds.contains(attractionId)) {
                    allRecommendations.add(attraction);
                    addedIds.add(attractionId);
                }
            }
            
            // 选择前4个评分最高的景点
            List<Map<String, Object>> finalRecommendations = allRecommendations.stream()
                    .limit(4)
                    .collect(Collectors.toList());
            
            result.put("status", "success");
            result.put("recommendations", finalRecommendations);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("status", "error");
            result.put("message", "获取推荐景点失败：" + e.getMessage());
            result.put("recommendations", new ArrayList<>());
        }
        
        return result;
    }
    
    // 提取景点名称中的关键词
    private List<String> extractKeywords(String attractionName) {
        List<String> keywords = new ArrayList<>();
        
        // 定义常见的景点类型关键词
        List<String> commonKeywords = Arrays.asList(
            "公园", "博物馆", "山", "湖", "河", "海", "岛", "瀑布", "温泉", "寺庙", 
            "教堂", "宫殿", "城堡", "遗址", "故居", "纪念馆", "动物园", "植物园", 
            "主题公园", "乐园", "广场", "塔", "桥", "洞", "峡谷", "森林", "草原"
        );
        
        // 提取匹配的关键词
        for (String keyword : commonKeywords) {
            if (attractionName.contains(keyword)) {
                keywords.add(keyword);
            }
        }
        
        return keywords;
    }
}
