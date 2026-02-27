package org.example.sql.pojo;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class Attraction {
    private Long id;
    private Integer serialNumber;
    private String name;
    private Double rating;
    private Integer reviewCount;
    private String imageUrl;
    private String description;
    private Timestamp createdAt;
    private Timestamp updatedAt;
}
