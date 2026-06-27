# Changelog

本项目遵循 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.0.0/) 与 [语义化版本](https://semver.org/lang/zh-CN/)。

## [Unreleased]

### Planned
- 用 HNSW / 向量数据库替换内存全量扫描的相似度检索。
- 推荐重排的候选向量加缓存，减少对真实 embedding 接口的重复调用。
- 网关接入注册中心（Nacos / Eureka）与统一鉴权、限流。

## [0.1.0] - 2026-06-29

### Added
- 多模块 Spring Cloud 骨架：网关 + 推荐 / 搜索 / 客服三服务 + 公共模块。
- 语义搜索：商品向量化与余弦相似度检索。
- 智能推荐：行为画像 + 语义召回 + 向量重排 + Redis 缓存，含冷启动兜底。
- 智能客服：RAG 检索增强 + Redis 多轮会话记忆。
- `LlmClient` 抽象与自动装配：OpenAI 兼容客户端 + 离线确定性 stub。
- RabbitMQ 异步重建向量索引。
- Vue 3 + Vite 演示控制台。

[0.1.0]: https://github.com/wugaoyan/mall-ai-engine/releases/tag/v0.1.0
