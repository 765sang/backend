# InvestPro 后端快速启动指南

## 步骤 1: 创建数据库

在 MySQL 中执行以下命令：

```bash
mysql -u root -p < init.sql
```

或者在 MySQL 客户端中复制粘贴 `init.sql` 文件的内容。

## 步骤 2: 配置数据库连接

编辑文件：`src/main/resources/application.yml`

确保以下配置与你的 MySQL 设置匹配：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/asset?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root
    password: root
```

## 步骤 3: 构建项目

在 Backend 目录下运行：

```bash
mvn clean install
```

## 步骤 4: 运行应用

```bash
mvn spring-boot:run
```

应用将在 `http://localhost:8080` 启动。

## 验证后端是否正常运行

打开浏览器访问：

```
http://localhost:8080/api/stocks
```

如果看到 JSON 格式的股票数据，说明后端运行成功！

## 前端连接

前端已配置连接到 `http://localhost:8080/api`，确保：

1. 后端运行在 8080 端口
2. 前端运行在 5173 端口
3. 数据库已初始化

## 常见问题

### 问题：连接数据库失败
**解决方案**：
- 确保 MySQL 服务正在运行
- 检查用户名和密码是否正确
- 检查数据库是否已创建

### 问题：端口 8080 被占用
**解决方案**：
修改 `application.yml` 中的端口：
```yaml
server:
  port: 8081
```

然后更新前端的 API 地址。

### 问题：找不到 Maven
**解决方案**：
- 确保已安装 Maven 3.6+
- 将 Maven 的 bin 目录添加到 PATH 环境变量

## 项目文件说明

- `pom.xml` - Maven 配置，定义所有依赖
- `init.sql` - 数据库初始化脚本，包含表结构和示例数据
- `src/main/java/com/investpro/` - Java 源代码
  - `InvestProApplication.java` - 主应用入口
  - `controller/` - REST API 控制器
  - `service/` - 业务逻辑层
  - `repository/` - 数据访问层
  - `entity/` - 数据库实体
  - `dto/` - 数据传输对象
- `src/main/resources/application.yml` - 应用配置文件

## API 文档

### 获取所有股票
```
GET http://localhost:8080/api/stocks
```

### 搜索股票
```
GET http://localhost:8080/api/stocks/search?query=AAPL
```

### 获取 Watchlist
```
GET http://localhost:8080/api/watchlist
```

### 添加到 Watchlist
```
POST http://localhost:8080/api/watchlist/AAPL
```

### 从 Watchlist 删除
```
DELETE http://localhost:8080/api/watchlist/AAPL
```

### 获取投资组合概览
```
GET http://localhost:8080/api/portfolio
```

### 获取多元化分析
```
GET http://localhost:8080/api/portfolio/diversification
```

### 获取风险指标
```
GET http://localhost:8080/api/portfolio/risks
```
