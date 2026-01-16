# API 使用範例

## 認證流程

### 1. 商家註冊

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "merchant@example.com",
    "password": "password123",
    "name": "商家名稱",
    "phone": "0912345678"
  }'
```

### 2. 商家登入

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "merchant@example.com",
    "password": "password123"
  }'
```

**回應範例：**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "merchant@example.com",
  "name": "商家名稱",
  "merchantId": 1
}
```

## 商家端 API

### 創建餐廳

```bash
curl -X POST http://localhost:8080/api/merchant/restaurants \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "name": "我的餐廳",
    "description": "餐廳描述",
    "address": "台北市信義區",
    "phone": "02-12345678",
    "region": "台北",
    "category": "餐廳"
  }'
```

### 獲取餐廳列表

```bash
curl -X GET http://localhost:8080/api/merchant/restaurants \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 創建菜單分類

```bash
curl -X POST http://localhost:8080/api/merchant/restaurants/1/categories \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "name": "主餐",
    "description": "精選主餐",
    "sortOrder": 1
  }'
```

### 創建菜品

```bash
curl -X POST http://localhost:8080/api/merchant/categories/1/items \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "name": "牛肉麵",
    "description": "招牌牛肉麵",
    "price": 150.00,
    "imageUrl": "https://example.com/image.jpg",
    "sortOrder": 1
  }'
```

### 更新菜品

```bash
curl -X PUT http://localhost:8080/api/merchant/items/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "name": "牛肉麵（大）",
    "description": "招牌牛肉麵（大碗）",
    "price": 180.00,
    "imageUrl": "https://example.com/image.jpg",
    "sortOrder": 1,
    "status": "AVAILABLE"
  }'
```

### 刪除菜品

```bash
curl -X DELETE http://localhost:8080/api/merchant/items/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 生成 QR Code

```bash
curl -X POST http://localhost:8080/api/merchant/restaurants/1/qrcode \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**回應範例：**
```json
{
  "code": "abc123def456",
  "url": "http://localhost:8080/menu/my-restaurant",
  "imageUrl": "data:image/png;base64,..."
}
```

## 公開 API

### 獲取菜單

```bash
curl -X GET http://localhost:8080/api/menu/test-restaurant
```

**回應範例：**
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

### 獲取推薦

```bash
curl -X GET http://localhost:8080/api/menu/test-restaurant/recommendations
```

### 記錄推薦曝光

```bash
curl -X POST http://localhost:8080/api/menu/recommendations/1/impression
```

### 記錄推薦點擊

```bash
curl -X POST http://localhost:8080/api/menu/recommendations/1/click
```

## 頁面訪問

### 首次掃碼入口頁

```
http://localhost:8080/landing/{slug}
```

### 菜單頁

```
http://localhost:8080/menu/{slug}
```

## JavaScript 範例

### 使用 Fetch API 登入

```javascript
async function login(email, password) {
  const response = await fetch('http://localhost:8080/api/auth/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ email, password })
  });
  
  const data = await response.json();
  localStorage.setItem('token', data.token);
  return data;
}
```

### 使用 Token 訪問受保護的 API

```javascript
async function getRestaurants() {
  const token = localStorage.getItem('token');
  const response = await fetch('http://localhost:8080/api/merchant/restaurants', {
    headers: {
      'Authorization': `Bearer ${token}`
    }
  });
  
  return await response.json();
}
```
