# 多阶段构建：第一阶段用 maven 构建整个工程，第二阶段用精简 JRE 运行指定模块。
# 通过 --build-arg MODULE=mall-ai-xxx 选择要打包进镜像的服务。
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY . .
RUN mvn -q -B -ntp -DskipTests package

FROM eclipse-temurin:17-jre AS runtime
ARG MODULE=mall-ai-gateway
WORKDIR /app
COPY --from=build /workspace/${MODULE}/target/${MODULE}-*.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
