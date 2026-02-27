# 城市景点数据导入指南

## 项目概述

本项目旨在将365个城市的景点数据集导入到MySQL数据库中，以便进行后续的应用开发和数据分析。数据经过清洗和结构化处理，存储在设计合理的数据库表结构中。

## 数据结构

### 数据库表结构

1. **cities表** - 存储城市基本信息
   - city_id: 城市ID（主键）
   - city_name: 城市名称
   - created_at: 创建时间
   - updated_at: 更新时间

2. **attractions表** - 存储景点基本信息
   - attraction_id: 景点ID（主键）
   - city_id: 城市ID（外键）
   - name: 景点名称
   - address: 景点地址
   - rating: 景点评分
   - visit_time: 建议游玩时间
   - best_season: 建议游玩季节
   - opening_hours: 开放时间
   - ticket_info: 门票信息（JSON格式）
   - tips: 游玩小贴士
   - created_at: 创建时间
   - updated_at: 更新时间

3. **attraction_details表** - 存储景点详细描述
   - detail_id: 详情ID（主键）
   - attraction_id: 景点ID（外键）
   - description: 景点详细描述
   - created_at: 创建时间
   - updated_at: 更新时间

4. **attraction_images表** - 存储景点图片链接
   - image_id: 图片ID（主键）
   - attraction_id: 景点ID（外键）
   - image_url: 图片链接
   - order_index: 图片顺序
   - created_at: 创建时间

## 数据清洗

导入脚本会对原始数据进行以下清洗处理：

- **地址**: 移除多余空白字符和"地址:"前缀
- **评分**: 处理无效值，转换为浮点数
- **门票信息**: 尝试解析为JSON格式，处理特殊值
- **图片链接**: 过滤无效链接
- **描述**: 移除多余空白字符和换行符
- **开放时间**: 过滤无效值
- **建议游玩时间**: 过滤无效值
- **建议季节**: 过滤无效值
- **小贴士**: 过滤无效值

## 使用指南

### 1. 环境准备

- **Python 3.6+**
- **MySQL 5.7+**
- **依赖包**: mysql-connector-python

### 2. 安装依赖

```bash
pip install mysql-connector-python
```

### 3. 数据库设置

1. 创建数据库
   ```sql
   CREATE DATABASE tourism_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. 修改`import_data.py`中的数据库连接配置
   ```python
   DB_CONFIG = {
       'host': 'localhost',
       'user': 'root',  # 替换为你的数据库用户名
       'password': 'password',  # 替换为你的数据库密码
       'database': 'tourism_db'  # 替换为你的数据库名称
   }
   ```

### 4. 运行导入脚本

```bash
python import_data.py
```

### 5. 数据验证

导入完成后，可以运行以下SQL语句验证数据导入情况：

```sql
-- 查看城市数量
SELECT COUNT(*) FROM cities;

-- 查看景点数量
SELECT COUNT(*) FROM attractions;

-- 查看有图片的景点数量
SELECT COUNT(*) FROM attraction_images;

-- 查看有详细描述的景点数量
SELECT COUNT(*) FROM attraction_details;

-- 查看每个城市的景点数量
SELECT c.city_name, COUNT(a.attraction_id) as attraction_count
FROM cities c
LEFT JOIN attractions a ON c.city_id = a.city_id
GROUP BY c.city_id
ORDER BY attraction_count DESC;
```

## 应用示例

### 1. 获取城市列表

```sql
SELECT city_id, city_name FROM cities ORDER BY city_name;
```

### 2. 获取城市的景点列表

```sql
SELECT a.attraction_id, a.name, a.rating, i.image_url
FROM attractions a
LEFT JOIN attraction_images i ON a.attraction_id = i.attraction_id
WHERE a.city_id = ?
ORDER BY a.rating DESC NULLS LAST;
```

### 3. 获取景点详情

```sql
SELECT a.*, d.description, i.image_url
FROM attractions a
LEFT JOIN attraction_details d ON a.attraction_id = d.attraction_id
LEFT JOIN attraction_images i ON a.attraction_id = i.attraction_id
WHERE a.attraction_id = ?;
```

### 4. 搜索景点

```sql
SELECT a.attraction_id, a.name, a.rating, c.city_name, i.image_url
FROM attractions a
JOIN cities c ON a.city_id = c.city_id
LEFT JOIN attraction_images i ON a.attraction_id = i.attraction_id
WHERE a.name LIKE ? OR d.description LIKE ?
ORDER BY a.rating DESC NULLS LAST;
```

## 注意事项

1. 数据导入可能需要较长时间，具体取决于你的硬件性能和网络速度
2. 导入过程中会自动处理重复城市名称的情况
3. 对于没有图片或详细描述的景点，相关字段会存储为NULL
4. 门票信息以JSON格式存储，方便后续灵活查询和展示
5. 建议在生产环境中为数据库添加适当的索引以提高查询性能

## 后续优化

1. 可以考虑添加景点分类表，对景点进行更细致的分类
2. 可以添加用户评价表，收集用户对景点的评价
3. 可以添加地理位置信息，支持基于地理位置的查询
4. 可以考虑使用缓存机制提高查询性能

## 联系方式

如有任何问题或建议，请随时联系项目维护人员。
