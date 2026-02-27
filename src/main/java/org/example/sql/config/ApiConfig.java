package org.example.sql.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "api")
public class ApiConfig {
    private Gaode gaode;

    public Gaode getGaode() {
        return gaode;
    }

    public void setGaode(Gaode gaode) {
        this.gaode = gaode;
    }

    public static class Gaode {
        private String key;
        private String baseUrl;

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }
    }
}
