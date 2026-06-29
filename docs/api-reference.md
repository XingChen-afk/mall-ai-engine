# API 参考

所有响应统一外壳：

```json
{ "code": 0, "message": "ok", "data": <业务数据> }
```

`code == 0` 表示成功；非 0 为业务错误码（见 `ErrorCode`）。

---

## 搜索服务（:8082）

### 建立 / 更新商品索引

`POST /api/index`

```json
{
  "id": "p1001",
  "title": "降噪无线蓝牙耳机 入耳式",
  "category": "数码/耳机",
  "description": "主动降噪，续航 8 小时",
  "price": 299,
  "sales": 5200
}
```

返回 `data` 为写入的向量记录（含 `embedding`）。

### 语义搜索

`GET /api/search?q={查询}&topK={数量,默认10}`

```json
{
  "code": 0,
  "message": "ok",
  "data": [
    { "productId": "p1001", "title": "降噪无线蓝牙耳机", "category": "数码/耳机", "price": 299, "score": 0.83 }
  ]
}
```

`score` 为查询向量与商品向量的余弦相似度。空查询返回空列表。

---

## 推荐服务（:8081）

### 上报用户行为

`POST /api/behavior`

```json
{ "userId": "u1", "productId": "p1001", "title": "降噪耳机", "category": "数码/耳机", "type": "view" }
```

`type`：`view` / `click` / `cart` / `purchase`。

### 获取推荐

`GET /api/recommend/{userId}?topN={数量,默认10}`

返回 `Recommendation[]`：`{ productId, title, category, price, score }`。无历史行为时返回热门兜底结果。

---

## 客服服务（:8083）

### 对话

`POST /api/chat`

```json
{ "conversationId": "可选，省略则新建", "message": "有没有适合学生党的千元手机？" }
```

返回：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "conversationId": "xxxx",
    "answer": "……",
    "referencedProducts": ["千元价位 5G 智能手机 8+256G"]
  }
}
```

### 会话历史

`GET /api/chat/{conversationId}/history` → `ChatTurn[]`：`{ role, content }`。
