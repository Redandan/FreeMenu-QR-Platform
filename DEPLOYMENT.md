# 部署指南

## 開發環境部署

### 使用 H2 內存數據庫（默認）

1. 確保 `application.yml` 中配置使用 H2：
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:freemenu
    driver-class-name: org.h2.Driver
```

2. 運行應用：
```bash
mvn spring-boot:run
```

3. 訪問 H2 Console：
   - URL: http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:mem:freemenu`
   - Username: `sa`
   - Password: (留空)

## 生產環境部署

### 使用 MySQL 數據庫

1. **創建數據庫**
```sql
CREATE DATABASE freemenu CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. **修改配置文件**

創建 `application-prod.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/freemenu?useUnicode=true&characterEncoding=utf8&useSSL=true&serverTimezone=Asia/Taipei
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: your_username
    password: your_password
  
  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect

app:
  base-url: https://your-domain.com
  jwt:
    secret: your-strong-secret-key-here
```

3. **運行應用**
```bash
mvn clean package
java -jar target/freemenu-qr-platform-1.0.0.jar --spring.profiles.active=prod
```

### Docker 部署

1. **創建 Dockerfile**
```dockerfile
FROM openjdk:8-jre-slim

WORKDIR /app

COPY target/freemenu-qr-platform-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

2. **構建和運行**
```bash
docker build -t freemenu-qr-platform .
docker run -p 8080:8080 -e SPRING_PROFILES_ACTIVE=prod freemenu-qr-platform
```

### 使用 Docker Compose

創建 `docker-compose.yml`：
```yaml
version: '3.8'

services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - SPRING_DATASOURCE_URL=jdbc:mysql://db:3306/freemenu
      - SPRING_DATASOURCE_USERNAME=freemenu
      - SPRING_DATASOURCE_PASSWORD=password
    depends_on:
      - db

  db:
    image: mysql:8.0
    environment:
      - MYSQL_DATABASE=freemenu
      - MYSQL_USER=freemenu
      - MYSQL_PASSWORD=password
      - MYSQL_ROOT_PASSWORD=rootpassword
    volumes:
      - mysql_data:/var/lib/mysql
    ports:
      - "3306:3306"

volumes:
  mysql_data:
```

運行：
```bash
docker-compose up -d
```

## 環境變數配置

可以通過環境變數覆蓋配置：

```bash
export SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/freemenu
export SPRING_DATASOURCE_USERNAME=your_username
export SPRING_DATASOURCE_PASSWORD=your_password
export APP_JWT_SECRET=your-secret-key
export APP_BASE_URL=https://your-domain.com
```

## 性能優化建議

1. **數據庫連接池**
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
```

2. **緩存配置**
- 考慮使用 Redis 緩存菜單數據
- 使用 CDN 存儲圖片

3. **日誌配置**
```yaml
logging:
  level:
    root: INFO
    com.freemenu: INFO
  file:
    name: logs/freemenu.log
```

## 安全建議

1. **修改 JWT Secret**
   - 生產環境必須使用強密鑰
   - 建議使用至少 32 字符的隨機字符串

2. **HTTPS**
   - 生產環境必須使用 HTTPS
   - 配置 SSL 證書

3. **數據庫安全**
   - 使用強密碼
   - 限制數據庫訪問 IP
   - 定期備份數據

4. **防火牆**
   - 只開放必要端口（80, 443）
   - 限制管理端點訪問

## 監控和日誌

1. **應用監控**
   - 使用 Spring Boot Actuator（可選）
   - 配置健康檢查端點

2. **日誌管理**
   - 配置日誌輪轉
   - 使用日誌聚合工具（如 ELK Stack）

## 備份策略

1. **數據庫備份**
```bash
mysqldump -u username -p freemenu > backup_$(date +%Y%m%d).sql
```

2. **定期備份**
   - 建議每日備份
   - 保留至少 30 天備份
