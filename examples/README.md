# 示例：从建索引到检索 / 推荐 / 客服

下面用 `examples/products.json` 里的示例商品，演示三类能力的最小调用链路。
默认 `LLM_PROVIDER=stub`，无需任何大模型 key 即可跑通。

> 端口：网关 8080，推荐 8081，搜索 8082，客服 8083。以下示例直接打到各服务端口，
> 也可统一走网关 `http://localhost:8080`。

## 1. 灌入商品 + 建立向量索引

```bash
# 逐条写入（jq 遍历示例数据）
jq -c '.[]' examples/products.json | while read -r p; do
  curl -s -XPOST http://localhost:8082/api/index \
    -H 'Content-Type: application/json' -d "$p" > /dev/null
done
```

## 2. 语义搜索

```bash
# 用自然语言搜索，而不是关键词精确匹配
curl -s 'http://localhost:8082/api/search?q=适合跑步戴的耳机&topK=3' | jq
```

期望返回「骨传导运动耳机」「降噪无线蓝牙耳机」等排在前面。

## 3. 上报行为 + 个性化推荐

```bash
# 先上报几条浏览行为
curl -s -XPOST http://localhost:8081/api/behavior -H 'Content-Type: application/json' \
  -d '{"userId":"u1","productId":"p1001","title":"降噪无线蓝牙耳机","category":"数码/耳机","type":"view"}'

# 拿到该用户的推荐
curl -s 'http://localhost:8081/api/recommend/u1?topN=5' | jq
```

## 4. 智能客服（RAG）

```bash
curl -s -XPOST http://localhost:8083/api/chat -H 'Content-Type: application/json' \
  -d '{"message":"有没有适合学生党的千元手机？"}' | jq
```

回复里的 `referencedProducts` 字段会列出客服参考到的商品标题。
