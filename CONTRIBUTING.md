# 贡献指南

欢迎提 issue 与 PR。

## 开发流程

1. Fork 并新建分支：`git checkout -b feat/xxx`
2. 本地自检：
   ```bash
   mvn -B verify
   cd frontend && npm ci && npm run lint && npm run test -- --run && npm run build
   ```
3. 提交：遵循 [Conventional Commits](https://www.conventionalcommits.org/)（`feat:` / `fix:` / `docs:` / `refactor:` / `test:` / `chore:`）。
4. 推分支并发起 PR，填写模板里的自查清单。

## 代码风格

- Java：`mvn spotless:apply` 统一 import 顺序与空白；不要提交未格式化的代码。
- 前端：`npm run lint`（ESLint）+ Prettier。
- 仓库自带 `lefthook.yml`，安装 `lefthook` 后会在提交前自动跑格式化与密钥检查。

## 约定

- 一个提交只做一件事，粒度尽量小。
- 改动逻辑请补上对应测试；测试不要依赖真实的数据库 / 大模型（用 Mockito + 离线 stub）。
- **任何密钥 / token 都不要写进源码**——CI 与 pre-commit 都会拦。

## 本地起依赖

```bash
./scripts/run-local.sh up
```
