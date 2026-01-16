# Swagger UI 使用指南

## 訪問 Swagger UI

啟動應用後，訪問以下地址：

```
http://localhost:8080/swagger-ui.html
```

## 功能說明

### 1. 查看 API 文檔

Swagger UI 會自動掃描所有 Controller 並生成 API 文檔，包括：
- API 端點路徑
- HTTP 方法
- 請求參數
- 請求體結構
- 響應結構
- API 描述和說明

### 2. 測試 API

#### 公開 API（無需認證）

可以直接在 Swagger UI 中測試：
- `GET /api/menu/{slug}` - 獲取菜單
- `GET /api/menu/{slug}/recommendations` - 獲取推薦
- `POST /api/menu/recommendations/{adId}/impression` - 記錄曝光
- `POST /api/menu/recommendations/{adId}/click` - 記錄點擊

#### 需要認證的 API

1. **獲取 JWT Token**
   - 先調用 `POST /api/auth/login` 或 `POST /api/auth/register`
   - 複製響應中的 `token` 字段

2. **設置認證**
   - 點擊 Swagger UI 右上角的 **"Authorize"** 按鈕
   - 在彈出的對話框中輸入：`Bearer {your_token}`
   - 點擊 "Authorize" 確認
   - 點擊 "Close" 關閉對話框

3. **測試需要認證的 API**
   - 現在可以測試所有商家端 API
   - Token 會自動添加到請求 Header 中

### 3. API 分組

API 按功能分為以下組：

- **認證 API** - 商家註冊和登入
- **商家端 API** - 需要 JWT 認證的商家管理功能
- **公開 API** - 無需認證的菜單和推薦查詢

### 4. 請求示例

#### 註冊商家

```json
POST /api/auth/register
{
  "email": "test@example.com",
  "password": "password123",
  "name": "測試商家",
  "phone": "0912345678"
}
```

#### 登入獲取 Token

```json
POST /api/auth/login
{
  "email": "test@example.com",
  "password": "password123"
}
```

響應：
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "test@example.com",
  "name": "測試商家",
  "merchantId": 1
}
```

#### 創建餐廳（需要認證）

1. 先設置 Token（通過 Authorize 按鈕）
2. 調用 `POST /api/merchant/restaurants`

```json
{
  "name": "我的餐廳",
  "description": "餐廳描述",
  "address": "台北市信義區",
  "phone": "02-12345678",
  "region": "台北",
  "category": "餐廳"
}
```

### 5. 常見問題

#### Q: 為什麼有些 API 顯示鎖定圖標？

A: 這些 API 需要 JWT 認證。請先登入獲取 Token，然後點擊 "Authorize" 按鈕設置 Token。

#### Q: Token 過期了怎麼辦？

A: Token 默認有效期為 24 小時。過期後需要重新登入獲取新 Token。

#### Q: 如何查看完整的 API 定義？

A: 訪問 `http://localhost:8080/v3/api-docs` 查看 OpenAPI 3.0 格式的完整 JSON 定義。

#### Q: 可以在生產環境使用 Swagger UI 嗎？

A: 不建議。生產環境應該禁用 Swagger UI。可以通過配置關閉：

```yaml
springdoc:
  swagger-ui:
    enabled: false
```

### 6. 導出 API 文檔

可以將 OpenAPI JSON 導出並導入到其他工具（如 Postman、Insomnia）中使用：

1. 訪問 `http://localhost:8080/v3/api-docs`
2. 複製 JSON 內容
3. 導入到您喜歡的 API 測試工具

## 自定義配置

Swagger 配置位於 `OpenApiConfig.java`，可以自定義：
- API 標題和描述
- 聯繫信息
- 許可證信息
- 安全方案配置
