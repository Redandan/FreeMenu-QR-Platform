# FreeMenu QR Platform - API 文檔

## 基礎信息

- **Base URL**: `http://localhost:8080`
- **API 前綴**: `/api`
- **認證方式**: JWT Bearer Token
- **數據格式**: JSON

## 認證

### 商家註冊

**端點**: `POST /api/auth/register`

**請求體**:
```json
{
  "email": "merchant@example.com",
  "password": "password123",
  "name": "商家名稱",
  "phone": "0912345678"
}
```

**響應**: 200 OK
```json
{
  "id": 1,
  "email": "merchant@example.com",
  "name": "商家名稱",
  "phone": "0912345678",
  "status": "ACTIVE",
  "createdAt": "2024-01-01T00:00:00",
  "updatedAt": "2024-01-01T00:00:00"
}
```

### 商家登入

**端點**: `POST /api/auth/login`

**請求體**:
```json
{
  "email": "merchant@example.com",
  "password": "password123"
}
```

**響應**: 200 OK
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "merchant@example.com",
  "name": "商家名稱",
  "merchantId": 1
}
```

**使用 Token**: 在後續請求的 Header 中添加：
```
Authorization: Bearer {token}
```

## 商家端 API

### 創建餐廳

**端點**: `POST /api/merchant/restaurants`

**認證**: 需要

**請求體**:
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

**響應**: 200 OK
```json
{
  "id": 1,
  "name": "我的餐廳",
  "description": "餐廳描述",
  "address": "台北市信義區",
  "phone": "02-12345678",
  "region": "台北",
  "category": "餐廳",
  "slug": "my-restaurant",
  "status": "ACTIVE",
  "createdAt": "2024-01-01T00:00:00",
  "updatedAt": "2024-01-01T00:00:00"
}
```

### 獲取餐廳列表

**端點**: `GET /api/merchant/restaurants`

**認證**: 需要

**響應**: 200 OK
```json
[
  {
    "id": 1,
    "name": "我的餐廳",
    "slug": "my-restaurant",
    "status": "ACTIVE"
  }
]
```

### 更新餐廳

**端點**: `PUT /api/merchant/restaurants/{id}`

**認證**: 需要

**請求體**: 同創建餐廳

### 創建菜單分類

**端點**: `POST /api/merchant/restaurants/{restaurantId}/categories`

**認證**: 需要

**請求體**:
```json
{
  "name": "主餐",
  "description": "精選主餐",
  "sortOrder": 1
}
```

### 創建菜品

**端點**: `POST /api/merchant/categories/{categoryId}/items`

**認證**: 需要

**請求體**:
```json
{
  "name": "牛肉麵",
  "description": "招牌牛肉麵",
  "price": 150.00,
  "imageUrl": "https://example.com/image.jpg",
  "sortOrder": 1
}
```

**注意**: 每個餐廳最多 100 個菜品

### 更新菜品

**端點**: `PUT /api/merchant/items/{id}`

**認證**: 需要

**請求體**: 同創建菜品，可選字段

### 刪除菜品

**端點**: `DELETE /api/merchant/items/{id}`

**認證**: 需要

### 生成 QR Code

**端點**: `POST /api/merchant/restaurants/{restaurantId}/qrcode`

**認證**: 需要

**響應**: 200 OK
```json
{
  "code": "abc123def456",
  "url": "http://localhost:8080/menu/my-restaurant",
  "imageUrl": "data:image/png;base64,..."
}
```

### 獲取 QR Code

**端點**: `GET /api/merchant/restaurants/{restaurantId}/qrcode`

**認證**: 需要

## 公開 API（無需認證）

### 獲取菜單

**端點**: `GET /api/menu/{slug}`

**說明**: 自動記錄掃碼事件

**響應**: 200 OK
```json
[
  {
    "id": 1,
    "name": "主餐",
    "description": "精選主餐",
    "sortOrder": 1,
    "items": [
      {
        "id": 1,
        "name": "牛肉麵",
        "description": "招牌牛肉麵",
        "price": 150.00,
        "imageUrl": "https://example.com/image.jpg",
        "sortOrder": 1,
        "status": "AVAILABLE"
      }
    ]
  }
]
```

**狀態值**:
- `AVAILABLE`: 有
- `UNAVAILABLE`: 無
- `SOLD_OUT`: 售完

### 獲取推薦

**端點**: `GET /api/menu/{slug}/recommendations`

**響應**: 200 OK
```json
[
  {
    "id": 1,
    "title": "推薦餐廳",
    "description": "附近優質餐廳推薦",
    "imageUrl": "https://example.com/image.jpg",
    "targetUrl": "https://example.com",
    "region": "台北",
    "category": "餐廳",
    "timeSlot": "ALL",
    "adType": "RECOMMENDATION",
    "status": "ACTIVE"
  }
]
```

### 記錄推薦曝光

**端點**: `POST /api/menu/recommendations/{adId}/impression`

**說明**: 當推薦廣告顯示時調用

### 記錄推薦點擊

**端點**: `POST /api/menu/recommendations/{adId}/click`

**說明**: 當用戶點擊推薦廣告時調用

## 錯誤響應

### 400 Bad Request
```json
{
  "error": "錯誤信息"
}
```

### 401 Unauthorized
```json
{
  "error": "未授權訪問"
}
```

### 404 Not Found
```json
{
  "error": "資源不存在"
}
```

### 500 Internal Server Error
```json
{
  "error": "伺服器內部錯誤"
}
```

## 數據模型

### Merchant (商家)
- `id`: Long
- `email`: String (唯一)
- `password`: String (加密)
- `name`: String
- `phone`: String
- `status`: ACTIVE | INACTIVE | SUSPENDED

### Restaurant (餐廳)
- `id`: Long
- `name`: String
- `description`: String
- `address`: String
- `phone`: String
- `region`: String (地區)
- `category`: String (類型)
- `slug`: String (唯一，URL 友好)
- `status`: ACTIVE | INACTIVE

### MenuCategory (菜單分類)
- `id`: Long
- `name`: String
- `description`: String
- `sortOrder`: Integer

### MenuItem (菜品)
- `id`: Long
- `name`: String
- `description`: String
- `price`: BigDecimal
- `imageUrl`: String
- `sortOrder`: Integer
- `status`: AVAILABLE | UNAVAILABLE | SOLD_OUT

### QRCode (QR 碼)
- `code`: String (唯一標識)
- `url`: String (完整 URL)
- `imageUrl`: String (Base64 圖片)

### Advertisement (廣告)
- `id`: Long
- `title`: String
- `description`: String
- `imageUrl`: String
- `targetUrl`: String
- `region`: String
- `category`: String
- `timeSlot`: String (MORNING | AFTERNOON | EVENING | ALL)
- `adType`: RECOMMENDATION | BANNER | AFFILIATE
- `status`: ACTIVE | INACTIVE | EXPIRED
- `pricingModel`: CPM | CPC | MONTHLY

## 使用建議

### 前端集成流程

1. **商家註冊/登入**
   - 調用 `/api/auth/register` 或 `/api/auth/login`
   - 保存返回的 `token`

2. **創建餐廳和菜單**
   - 使用 `token` 調用商家端 API
   - 生成 QR Code

3. **顧客掃碼**
   - 訪問 `/api/menu/{slug}` 獲取菜單
   - 可選：訪問 `/api/menu/{slug}/recommendations` 獲取推薦
   - 顯示推薦時調用曝光 API
   - 點擊推薦時調用點擊 API

### CORS 配置

後端已配置 CORS，允許所有來源的請求。生產環境建議限制允許的來源。

### 錯誤處理

所有 API 錯誤都會返回統一的錯誤格式：
```json
{
  "error": "錯誤信息"
}
```

前端應根據 HTTP 狀態碼和錯誤信息進行相應處理。
