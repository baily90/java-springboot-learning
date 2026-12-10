# 第17章：部署：Docker 与 Nginx

## 引言

接活要能交付上线。Java 部署比前端更简单：打包成一个 jar，丢到服务器跑。

## 17.1 打包：一个 fat jar

```bash
mvn package                # 打包
ls target/                 # 得到 app.jar（含所有依赖 + 内嵌 Tomcat）
java -jar target/app.jar   # 直接跑
```

对照前端：`npm run build` 产出 dist，Java 的 `mvn package` 产出一个**能自己跑起来的 jar**（自带服务器）。

## 17.2 Docker 部署

```dockerfile
FROM eclipse-temurin:21-jre          # Java 21 运行时镜像
COPY target/app.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

```bash
docker build -t my-app .
docker run -d -p 8080:8080 my-app
```

## 17.3 Nginx 反向代理

前端（静态文件）+ 后端（8080）用一个域名对外，Nginx 分流：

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

> 心智模型：Nginx = 门卫。前端请求直接给静态文件，`/api` 开头的转发给 Java 后端。你前端部署时也这么配过，一样。

## 灵魂拷问

1. mvn package 产出什么？为什么不用单独部署 Tomcat？
2. Dockerfile 里 ENTRYPOINT 干嘛的？
3. Nginx 在这里扮演什么角色？
4. 前后端同域名怎么分流？

## 本章小结

- mvn package 打成 fat jar，自带 Tomcat 直接跑。
- Docker 一键构建部署。
- Nginx 反代：静态文件 + /api 转发后端。

## 翻译练习（配合 labs）

labs/ch17-部署Docker与Nginx/ 给了 Dockerfile 和 nginx.conf。

下一章 → [第 18 章：安全、性能与面试高频](/05-工程化/02-安全性能与面试)
