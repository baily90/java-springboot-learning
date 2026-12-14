# 第17章：部署：Docker 与 Nginx

> 接活要能交付上线。Java 部署比前端更简单：打包成一个 jar，丢到服务器跑。这一章把打包、Docker、Nginx 讲透。

## 场景引入

用户管理系统写完了，现在要部署到服务器让用户访问。三件事：

- 把项目打包成一个能跑的 jar
- 用 Docker 容器化（可选，但更规范）
- 用 Nginx 做反向代理（前后端同域名）

## 核心概念

### 打包：一个 fat jar

Java 部署的产物是 **fat jar**——一个包含「你的代码 + 所有依赖 + 内嵌 Tomcat」的大 jar，自带服务器，跑起来就是服务。

对照前端：`npm run build` 产出 dist，Java 的 `mvn package` 产出一个能自己跑起来的 jar。

### Docker 多阶段构建

构建阶段（装依赖打包）和运行阶段（只留产物）分离，最终镜像小、安全。

### Nginx 反向代理

前端静态文件 + 后端 8080 用一个域名对外，Nginx 分流。

## 手把手实操

### 第 1 步：打包 jar

```bash
mvn package                 # 打包
ls target/                  # 得到 user-management-system-0.0.1-SNAPSHOT.jar
java -jar target/user-management-system-0.0.1-SNAPSHOT.jar   # 直接跑
```

### 第 2 步：写 Dockerfile

```dockerfile
# 多阶段构建：构建阶段用 Maven 打包
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn package -DskipTests

# 运行阶段：只留 jar + JRE
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

```bash
docker build -t user-system .
docker run -d -p 8080:8080 user-system
```

### 第 3 步：Nginx 反向代理

前端（静态文件）+ 后端（8080）用一个域名对外：

```nginx
server {
    listen 80;
    server_name example.com;

    # 前端静态文件
    location / {
        root /var/www/html;
    }

    # /api 转发到后端 8080
    location /api/ {
        proxy_pass http://127.0.0.1:8080/;
    }
}
```

> 心智模型：Nginx = 门卫。前端请求直接给静态文件，/api 开头的转发给 Java 后端。

## 运行验证

```bash
# 打包后本地验证
java -jar target/*.jar
# 看到 "Started UserSystemApplication" 说明成功

curl http://localhost:8080/users
```

## 深入原理

### 为什么 fat jar 能自己跑

fat jar 里打进了内嵌 Tomcat，所以不需要单独部署 Tomcat 服务器。`java -jar` 一跑，8080 端口就有服务了。这是 Spring Boot 相对老 Java 最大的简化。

### 多阶段构建的价值

单阶段 Dockerfile 会把 Maven、源码、依赖全打进镜像（几百 MB）。多阶段「构建完只拷 jar」到干净的 JRE 镜像，体积从几百 MB 降到一两百 MB，且没有构建工具的攻击面。

### 非 root 运行

容器默认 root 运行，被攻破就是最高权限。生产要加 `USER` 非 root 用户，最小权限。

## 常见坑与报错

### 坑 1：mvn package 报测试失败

打包时跑测试，测试挂了就失败。临时跳过：`mvn package -DskipTests`。

### 坑 2：jar 跑起来端口被占用

8080 被占，改 `--server.port=8081` 覆盖端口。

### 坑 3：Docker 构建慢

每次构建都重新下依赖。用 `RUN mvn dependency:go-offline` 分层缓存依赖。

### 坑 4：Nginx 反代后接口路径不对

`location /api/` 的 `proxy_pass` 结尾有没有 `/` 会影响路径拼接，要仔细核对转发规则。

## 灵魂拷问

1. mvn package 产出什么？为什么不用单独部署 Tomcat？
2. 多阶段构建的价值？
3. Nginx 在这里扮演什么角色？
4. 前后端同域名怎么分流？
5. 容器为什么要非 root 运行？

## 本章小结

- mvn package 打成 fat jar，自带 Tomcat 直接跑。
- Docker 多阶段构建，镜像小、安全。
- Nginx 反代：静态文件 + /api 转发后端。
- 生产注意非 root 运行、健康检查。

## 练习（配合 labs）

labs/ch17-部署Docker与Nginx/ 里有 Dockerfile 和 nginx.conf。

练习：把用户系统用 mvn package 打包，java -jar 跑起来验证。

下一章 → [第 18 章：安全、性能与面试高频](/05-工程化/02-安全性能与面试)
