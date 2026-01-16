# FreeMenu QR Platform

免費 QR 菜單平台 - 讓 100% 不願付費的餐廳也願意使用

## 📋 專案簡介

FreeMenu QR Platform 是一個完全免費的 QR 菜單解決方案，專為不想付費的餐廳設計。平台通過廣告和推薦模組實現變現，無需向商家收費。

## 🎯 核心特色

- ✅ **完全免費** - 商家無需支付任何費用
- ✅ **RESTful API** - 標準化的 API 設計，易於前端集成
- ✅ **智能推薦** - 基於地區、類型、時段的推薦系統
- ✅ **流量追蹤** - 完整的數據收集和分析
- ✅ **簡單易用** - 商家只需註冊、上傳菜單、生成 QR Code

## 🏗️ 技術架構

### 後端技術
- **Java 8**
- **Spring Boot 2.7.18**
- **Spring Data JPA**
- **Spring Security** (JWT 認證)
- **H2 Database** (開發) / **MySQL** (生產)
- **ZXing** (QR Code 生成)
- **SpringDoc OpenAPI** (Swagger UI)

### 架構說明
- **前後端分離** - 純 RESTful API 設計
- **JWT 認證** - 無狀態認證機制
- **CORS 支持** - 支持跨域請求

## 📁 專案結構

```
src/
├── main/
│   ├── java/com/freemenu/
│   │   ├── config/          # 配置類
│   │   ├── controller/      # REST 控制器
│   │   ├── dto/             # 數據傳輸對象
│   │   ├── entity/          # JPA 實體類
│   │   ├── exception/       # 異常處理
│   │   ├── filter/          # 過濾器
│   │   ├── repository/      # 數據訪問層
│   │   ├── service/         # 業務邏輯層
│   │   └── util/            # 工具類
│   └── resources/
│       └── application.yml  # 應用配置
└── test/                    # 測試代碼
```

## 🚀 快速開始

### 環境要求

- JDK 8 或更高版本
- Maven 3.6+
- (可選) MySQL 8.0+ (生產環境)

### 安裝步驟

1. **克隆專案**
```bash
git clone <repository-url>
cd FreeMenu-QR-Platform
```

2. **配置數據庫**

編輯 `src/main/resources/application.yml`，配置數據庫連接：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/freemenu?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Taipei
    username: your_username
    password: your_password
```

3. **運行應用**

```bash
mvn spring-boot:run
```

或使用 IDE 直接運行 `FreeMenuApplication.java`

4. **訪問應用**

- 應用地址: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API 文檔 (JSON)**: http://localhost:8080/v3/api-docs
- H2 Console (開發): http://localhost:8080/h2-console

## 📖 API 文檔

### 認證 API

#### 商家註冊
```
POST /api/auth/register
Content-Type: application/json

{
  "email": "merchant@example.com",
  "password": "password123",
  "name": "商家名稱",
  "phone": "0912345678"
}
```

#### 商家登入
```
POST /api/auth/login
Content-Type: application/json

{
  "email": "merchant@example.com",
  "password": "password123"
}

Response:
{
  "token": "jwt_token_here",
  "email": "merchant@example.com",
  "name": "商家名稱",
  "merchantId": 1
}
```

### 商家端 API

所有商家端 API 需要在 Header 中攜帶 JWT Token：
```
Authorization: Bearer <token>
```

#### 創建餐廳
```
POST /api/merchant/restaurants
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "餐廳名稱",
  "description": "餐廳描述",
  "address": "餐廳地址",
  "phone": "0912345678",
  "region": "台北",
  "category": "餐廳"
}
```

#### 獲取餐廳列表
```
GET /api/merchant/restaurants
Authorization: Bearer <token>
```

#### 創建菜單分類
```
POST /api/merchant/restaurants/{restaurantId}/categories
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "主餐",
  "description": "主餐分類",
  "sortOrder": 1
}
```

#### 創建菜品
```
POST /api/merchant/categories/{categoryId}/items
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "牛肉麵",
  "description": "招牌牛肉麵",
  "price": 150.00,
  "imageUrl": "https://example.com/image.jpg",
  "sortOrder": 1
}
```

#### 生成 QR Code
```
POST /api/merchant/restaurants/{restaurantId}/qrcode
Authorization: Bearer <token>
```

### 公開 API

#### 獲取菜單
```
GET /api/menu/{slug}
```

#### 獲取推薦
```
GET /api/menu/{slug}/recommendations
```

## 🌐 API 端點說明

所有 API 端點均返回 JSON 格式數據，前端可通過這些 API 構建用戶界面。

### 公開 API（無需認證）
- 菜單查詢: `GET /api/menu/{slug}`
- 推薦查詢: `GET /api/menu/{slug}/recommendations`
- 記錄曝光: `POST /api/menu/recommendations/{adId}/impression`
- 記錄點擊: `POST /api/menu/recommendations/{adId}/click`

### 商家端 API（需要 JWT 認證）
- 餐廳管理: `/api/merchant/restaurants`
- 菜單管理: `/api/merchant/categories`, `/api/merchant/items`
- QR Code 管理: `/api/merchant/restaurants/{id}/qrcode`

## 🔧 配置說明

### application.yml 主要配置項

```yaml
app:
  base-url: http://localhost:8080          # 基礎 URL
  qr-path-prefix: /menu                    # QR Code 路徑前綴
  upload-path: ./uploads                   # 圖片上傳路徑
  max-menu-items: 100                      # 菜品數量上限
  landing-page-display-time: 800           # 入口頁顯示時間（毫秒）
  jwt:
    secret: your-secret-key                # JWT 密鑰（生產環境請修改）
    expiration: 86400000                   # Token 過期時間（24小時）
```

## 📊 數據模型

### 核心實體

- **Merchant** - 商家
- **Restaurant** - 餐廳
- **MenuCategory** - 菜單分類
- **MenuItem** - 菜品
- **QRCode** - QR 碼
- **ScanEvent** - 掃碼事件
- **Advertisement** - 廣告
- **ClickEvent** - 點擊事件

## 🎨 功能模組

### 1. 商家管理 API
- 商家註冊/登入 (`/api/auth/register`, `/api/auth/login`)
- 餐廳管理 (`/api/merchant/restaurants`)
- 菜單管理 (`/api/merchant/categories`, `/api/merchant/items`)
- QR Code 生成 (`/api/merchant/restaurants/{id}/qrcode`)

### 2. 菜單查詢 API
- 獲取菜單數據 (`GET /api/menu/{slug}`)
- 菜品狀態顯示（AVAILABLE/UNAVAILABLE/SOLD_OUT）
- 自動記錄掃碼事件

### 3. 推薦系統 API
- 獲取推薦列表 (`GET /api/menu/{slug}/recommendations`)
- 地區匹配推薦
- 類型匹配推薦
- 時段匹配推薦
- 曝光和點擊追蹤

### 4. 流量追蹤 API
- 自動記錄掃碼事件（訪問菜單時自動觸發）
- 點擊追蹤 (`POST /api/menu/recommendations/{adId}/click`)
- 設備類型識別
- 語言/地區收集

## 🔒 安全特性

- JWT Token 認證
- 密碼 BCrypt 加密
- CORS 配置
- SQL 注入防護（JPA）
- XSS 防護（Thymeleaf 自動轉義）

## 📈 變現模組

### 廣告/推薦模組
- CPM (每千次曝光)
- CPC (每次點擊)
- 月費曝光

### 聯盟分潤模組
- 外送平台
- eSIM / SIM
- 交通 / 按摩 / 酒吧
- 旅遊票券

## 🧪 測試

```bash
mvn test
```

## 📝 開發計劃

### MVP (已完成)
- ✅ QR 菜單
- ✅ 首次掃碼入口頁
- ✅ 推薦模組
- ✅ 流量追蹤

### 未來計劃
- [ ] 圖片上傳 API
- [ ] 支付模組 API
- [ ] 數據分析 API
- [ ] 多語言支持 API
- [ ] WebSocket 實時更新
- [ ] 批量操作 API

## 🤝 貢獻

歡迎提交 Issue 和 Pull Request！

## 📄 授權

本專案採用 MIT 授權。

## 📧 聯繫方式

如有問題或建議，請聯繫開發團隊。

---

**FreeMenu** - 讓每一家餐廳都能輕鬆使用數位菜單 🍽️
