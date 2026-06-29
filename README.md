# mall-ai-engine

[![CI](https://github.com/wugaoyan/mall-ai-engine/actions/workflows/ci.yml/badge.svg)](https://github.com/wugaoyan/mall-ai-engine/actions/workflows/ci.yml)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)

电商场景下的 **AI 能力中台**：用一套 Spring Cloud 微服务，把 **商品推荐 / 智能客服 / 语义搜索** 三类大模型能力做成可独立部署、可独立扩展的服务。

> 这是一个偏工程实践的练习项目：重点在「微服务怎么拆、向量怎么算、大模型怎么接得可插拔、没有 key 也能跑通」，而不是炫某个单点算法。

## 特性

- **语义搜索**：商品文本向量化后按余弦相似度召回，支持自然语言查询，而非关键词精确匹配。
- **智能推荐**：基于用户最近行为构造兴趣画像 → 语义召回候选 → 用向量相似度重排；无历史行为时回退热门兜底（冷启动）。
- **智能客服（RAG）**：先检索相关商品资料注入提示词，再交给大模型作答，多轮上下文存于 Redis。
- **大模型可插拔**：统一的 `LlmClient` 抽象，OpenAI 兼容协议（OpenAI / 通义千问 DashScope / DeepSeek 等只改 `base-url` 与 `model`）。
- **离线可跑**：未配置 key 时自动回退到 **确定性离线实现**，推荐 / 搜索 / 客服全链路在本地与 CI 中均可跑通。
- **完整的工程脚手架**：网关、配置、消息队列异步建索引、Redis 缓存、Docker Compose、CI、OpenAPI 文档、Vue 控制台。

## 架构

```
                ┌─────────────────────────┐
   浏览器 ─────▶ │   mall-ai-gateway :8080  │  统一入口 / 路由 / CORS / 访问日志
                └───────────┬─────────────┘
            ┌───────────────┼────────────────┐
            ▼               ▼                ▼
   recommend :8081    search :8082       chat :8083
   行为/推荐/重排      向量化/语义检索      RAG/会话记忆
            │               │                │
            │      ┌────────┴───────┐        │  (OpenFeign 调用 search 做召回 / RAG)
            └─────▶│                │◀───────┘
        MongoDB(商品/向量/行为)  Redis(缓存/会话)  RabbitMQ(异步建索引)
                            │
                    ┌───────┴────────┐
                    │   LlmClient     │  OpenAI 兼容 or 离线 stub
                    └─────────────────┘
```

模块：

| 模块 | 端口 | 职责 |
|------|------|------|
| `mall-ai-common` | – | 统一响应、`LlmClient` 抽象与自动装配、向量运算、MQ 事件 |
| `mall-ai-gateway` | 8080 | Spring Cloud Gateway：路由、跨域、访问日志 |
| `mall-ai-recommend` | 8081 | 用户行为、推荐、向量重排、Redis 缓存 |
| `mall-ai-search` | 8082 | 商品向量化、余弦检索、消费 MQ 重建索引 |
| `mall-ai-chat` | 8083 | RAG 智能客服、Redis 会话记忆 |
| `frontend` | 5173 | Vue 3 + Vite 演示控制台 |

## 技术栈

Java 17 · Spring Boot 3.2 · Spring Cloud 2023 · MongoDB · Redis · RabbitMQ · OpenFeign · springdoc-openapi · Vue 3 + Vite + TypeScript。

## 快速开始

### 方式一：Docker Compose（最省事）

```bash
# 默认 LLM_PROVIDER=stub，无需任何大模型 key
docker compose -f deploy/docker-compose.yml up --build
# 网关 http://localhost:8080，前端另起：cd frontend && npm i && npm run dev
```

### 方式二：本地起依赖 + 跑服务

```bash
./scripts/run-local.sh up     # 起 mongo/redis/rabbitmq 并运行四个服务
./scripts/run-local.sh down   # 清理
```

随后参照 [`examples/README.md`](examples/README.md) 灌入示例商品并体验三类能力。

## 接入真实大模型

把环境变量从默认的 stub 切到真实 provider 即可（以通义千问兼容模式为例）：

```bash
export LLM_PROVIDER=dashscope
export LLM_BASE_URL=https://dashscope.aliyuncs.com/compatible-mode/v1
export LLM_API_KEY=sk-xxxxxx
export LLM_CHAT_MODEL=qwen-plus
export LLM_EMBED_MODEL=text-embedding-v2
```

OpenAI / DeepSeek 同理，只改 `base-url` 与 `model`。

## 目录结构

```
mall-ai-engine/
├── mall-ai-common/      # 共享：响应、LLM 抽象、向量、事件
├── mall-ai-gateway/     # API 网关
├── mall-ai-recommend/   # 推荐服务
├── mall-ai-search/      # 语义搜索服务
├── mall-ai-chat/        # 智能客服服务
├── frontend/            # Vue 3 控制台
├── deploy/              # docker-compose + Dockerfile
├── examples/            # 示例数据与调用脚本
├── docs/                # 架构 / 使用 / 设计 / API 文档
└── scripts/             # 本地运行脚本
```

## 文档

- [架构说明](docs/architecture.md)
- [使用指南](docs/usage.md)
- [设计取舍](docs/design-notes.md)
- [API 参考](docs/api-reference.md)

## License

[Apache-2.0](LICENSE)
