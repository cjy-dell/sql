package org.example.sql.pojo;

import lombok.Data;
import java.util.Date;

@Data
public class Hotel {
    private Integer id;
    private String name;
    private String province;
    private Double rating;
    private Integer reviews;
    private Double price;
    private String address;
    private String type;
    private String city;
    private String image;
    private String detailUrl;
    private Date crawlTime;
    private Date createTime;
    private Date updateTime;
    private Double longitude;
    private Double latitude;
}
