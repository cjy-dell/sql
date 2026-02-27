package org.example.sql;

import org.example.sql.service.DistrictService;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@MapperScan("org.example.sql.mapper")
public class SqlApplication {

    public static void main(String[] args) {
        SpringApplication.run(SqlApplication.class, args);
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
    
    @Bean
    public CommandLineRunner initDistrictData(DistrictService districtService) {
        return args -> {
            System.out.println("正在初始化地区数据...");
            districtService.initDistrictData();
            System.out.println("地区数据初始化完成");
        };
    }
}
