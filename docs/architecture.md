# 架构说明

## 总体思路

把电商里三类典型的 AI 能力——**推荐 / 客服 / 搜索**——拆成三个可独立部署的微服务，前面用一个 Spring Cloud Gateway 收口。三者都依赖同一个大模型抽象（`mall-ai-common` 里的 `LlmClient`），但各自管理自己的数据与缓存。

## 为什么这样拆

- **按能力拆而不是按实体拆**：三类能力的负载特征、扩容节奏、对大模型的调用方式都不同（搜索重 embedding、客服重 chat、推荐两者都用）。独立成服务后可以分别扩容、分别限流。
- **搜索是推荐与客服的公共底座**：推荐的候选召回、客服的资料检索都复用搜索服务（通过 OpenFeign 调用），避免把向量检索逻辑复制三份。

## 数据流

### 写入 / 建索引

```
商品写入 ──▶ search /api/index ──▶ MongoDB(products)
                              └─▶ 文本向量化 ──▶ MongoDB(product_vectors)

（异步路径）商品系统 ──▶ RabbitMQ(ProductIndexedEvent) ──▶ search 消费 ──▶ 重建向量
```

把「写商品」和「建向量索引」用消息队列解耦：上游只管发事件，搜索服务异步把向量补齐，避免向量化（可能要调外部大模型）拖慢主链路。

### 查询

- **搜索**：`query → embedding → 与库内向量逐一算余弦 → topK`。
- **推荐**：`最近行为 → 兴趣画像文本 → 调搜索召回候选 → 用户向量与候选标题向量重排 → topN`，结果进 Redis 缓存。
- **客服**：`问题 → 调搜索取 topK 商品资料 → 拼进系统提示词 → 调大模型 → 落 Redis 会话记忆`。

## 大模型抽象

`LlmClient` 只暴露 `embed` 与 `chat` 两个能力，由 `LlmAutoConfiguration` 按配置装配：

- 配了 `provider` 且有 `api-key` → `OpenAiCompatibleLlmClient`（OpenAI 兼容协议）。
- 否则 → `StubLlmClient`（离线确定性实现）。

离线实现用「字符散列到固定维度 + L2 归一化」生成 embedding，保证「同文本同向量、近文本近向量」，因此即便没有任何 key，搜索 / 推荐 / 客服的链路仍然语义自洽、可演示、可在 CI 中测试。

## 部署形态

`deploy/docker-compose.yml` 起 MongoDB / Redis / RabbitMQ + 四个服务；`deploy/Dockerfile` 是一个多阶段构建模板，用 `MODULE` 构建参数选择打哪个服务的镜像。
