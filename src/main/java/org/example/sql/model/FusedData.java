package org.example.sql.model;

import lombok.Data;

@Data
public class FusedData {
    private String locationName;
    private String address;
    private String location;
    private String type;
    private String tel;
    private WeatherInfo weatherInfo;
    private GeoInfo geoInfo;

    @Data
    public static class WeatherInfo {
        private String temperature;
        private String feelsLike;
        private String weatherText;
        private String weatherIcon;
        private String windDirection;
        private String windScale;
        private String humidity;
        private String updateTime;
    }

    @Data
    public static class GeoInfo {
        private String longitude;
        private String latitude;
        private String distance;
        private String typeCode;
    }
}
