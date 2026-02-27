package org.example.sql.model;

import lombok.Data;

/**
 * 地区数据模型
 * 用于存储行政区划编码和地区名称的对应关系
 */
@Data
public class District {
    /**
     * 地区名称
     */
    private String name;
    
    /**
     * 行政区划编码（adcode）
     */
    private String adcode;
    
    /**
     * 地区级别：province（省）、city（市）、district（区县）
     */
    private String level;
    
    /**
     * 父级行政区划编码
     */
    private String parentAdcode;
    
    /**
     * 城市代码
     */
    private String citycode;
    
    /**
     * 经度
     */
    private String longitude;
    
    /**
     * 纬度
     */
    private String latitude;
}
