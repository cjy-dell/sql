package org.example.sql.model;

import java.util.List;

public class UserPreference {
    private Integer id;
    private String username;
    private List<String> preferredCities;
    private List<String> preferredCategories;
    private List<String> preferredThemes;
    private String travelStyle;
    private String accommodationPreference;
    private String createdAt;
    private String updatedAt;

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<String> getPreferredCities() {
        return preferredCities;
    }

    public void setPreferredCities(List<String> preferredCities) {
        this.preferredCities = preferredCities;
    }

    public List<String> getPreferredCategories() {
        return preferredCategories;
    }

    public void setPreferredCategories(List<String> preferredCategories) {
        this.preferredCategories = preferredCategories;
    }

    public List<String> getPreferredThemes() {
        return preferredThemes;
    }

    public void setPreferredThemes(List<String> preferredThemes) {
        this.preferredThemes = preferredThemes;
    }

    public String getTravelStyle() {
        return travelStyle;
    }

    public void setTravelStyle(String travelStyle) {
        this.travelStyle = travelStyle;
    }

    public String getAccommodationPreference() {
        return accommodationPreference;
    }

    public void setAccommodationPreference(String accommodationPreference) {
        this.accommodationPreference = accommodationPreference;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
