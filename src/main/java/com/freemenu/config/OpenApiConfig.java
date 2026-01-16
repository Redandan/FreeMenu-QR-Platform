package com.freemenu.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("FreeMenu QR Platform API")
                        .version("1.0.0")
                        .description("免費 QR 菜單平台 RESTful API 文檔\n\n" +
                                "## 認證說明\n" +
                                "1. 使用 `/api/auth/register` 註冊商家帳號\n" +
                                "2. 使用 `/api/auth/login` 登入獲取 JWT Token\n" +
                                "3. 在需要認證的 API 請求中，在 Header 中添加：`Authorization: Bearer {token}`\n\n" +
                                "## 公開 API\n" +
                                "- 菜單查詢和推薦相關 API 無需認證\n\n" +
                                "## 商家端 API\n" +
                                "- 餐廳管理、菜單管理、QR Code 生成等需要 JWT 認證")
                        .contact(new Contact()
                                .name("FreeMenu Team")
                                .email("support@freemenu.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .components(new Components()
                        .addSecuritySchemes("bearer-jwt", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("請輸入 JWT Token，格式：Bearer {token}")));
    }
}
