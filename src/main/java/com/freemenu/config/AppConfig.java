package com.freemenu.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
@Data
public class AppConfig {
    private String baseUrl;
    private String qrPathPrefix;
    private String uploadPath;
    private Integer maxMenuItems;
    private Integer landingPageDisplayTime;
    private JwtConfig jwt;

    @Data
    public static class JwtConfig {
        private String secret;
        private Long expiration;
    }
}
