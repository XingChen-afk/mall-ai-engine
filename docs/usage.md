# 使用指南

## 前置

- JDK 17、Maven 3.9+
- Docker（用于起 MongoDB / Redis / RabbitMQ）
- Node 20+（前端）

## 构建与测试

```bash
mvn -B verify          # 编译 + 单元测试（不依赖任何中间件）
cd frontend && npm ci && npm run test -- --run && npm run build
```

测试全部使用 Mockito + 离线 stub，不需要连接数据库或大模型。

## 启动

```bash
# 起依赖中间件
docker compose -f deploy/docker-compose.yml up -d mongo redis rabbitmq

# 分别运行（也可用 scripts/run-local.sh up 一键）
mvn -pl mall-ai-search   spring-boot:run
mvn -pl mall-ai-recommend spring-boot:run
mvn -pl mall-ai-chat     spring-boot:run
mvn -pl mall-ai-gateway  spring-boot:run
```

## 常用接口

| 能力 | 方法 | 路径 |
|------|------|------|
| 建索引 | POST | `/api/index` |
| 语义搜索 | GET | `/api/search?q=...&topK=10` |
| 上报行为 | POST | `/api/behavior` |
| 个性化推荐 | GET | `/api/recommend/{userId}?topN=10` |
| 智能客服 | POST | `/api/chat` |
| 会话历史 | GET | `/api/chat/{conversationId}/history` |

详细字段见 [API 参考](api-reference.md)。各服务还提供 Swagger UI（`/swagger-ui.html`）与 actuator 健康检查（`/actuator/health`）。

## 配置项

| 环境变量 | 默认 | 说明 |
|----------|------|------|
| `MONGO_URI` | `mongodb://localhost:27017/mall_ai` | MongoDB 连接 |
| `REDIS_HOST` / `REDIS_PORT` | `localhost` / `6379` | Redis |
| `RABBIT_HOST` | `localhost` | RabbitMQ |
| `SEARCH_URL` | `http://localhost:8082` | 推荐 / 客服调用搜索的地址 |
| `LLM_PROVIDER` | `stub` | `stub` / `openai` / `dashscope` / `deepseek` |
| `LLM_BASE_URL` / `LLM_API_KEY` | – | 真实大模型时配置 |
| `LLM_CHAT_MODEL` / `LLM_EMBED_MODEL` | – | 对话 / 向量模型名 |
