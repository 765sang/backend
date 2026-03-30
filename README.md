# InvestPro Backend

Spring Boot + Maven + JPA + MySQL 投资组合管理后端

## 项目结构

```
Backend/
├── pom.xml                          # Maven 配置文件
├── init.sql                         # 数据库初始化脚本
├── src/
│   ├── main/
│   │   ├── java/com/investpro/
│   │   │   ├── InvestProApplication.java    # 主应用类
│   │   │   ├── controller/
│   │   │   │   ├── AssetController.java     # 股票资产 API
│   │   │   │   ├── WatchlistController.java # Watchlist API
│   │   │   │   └── PortfolioController.java # 投资组合 API
│   │   │   ├── service/
│   │   │   │   └── AssetService.java        # 业务逻辑
│   │   │   ├── repository/
│   │   │   │   └── AssetRepository.java     # 数据访问层
│   │   │   ├── entity/
│   │   │   │   ├── Asset.java               # 资产实体
│   │   │   │   └── AssetType.java           # 资产类型枚举
│   │   │   └── dto/
│   │   │       └── AssetDTO.java            # 数据传输对象
│   │   └── resources/
│   │       └── application.yml              # 应用配置
│   └── test/
└── README.md
```

## 前置要求

- Java 17+
- Maven 3.6+
- MySQL 8.0+

## 安装步骤

### 1. 创建数据库

```bash
mysql -u root -p < init.sql
```

或者在 MySQL 客户端中执行 `init.sql` 文件的内容。

### 2. 配置数据库连接

编辑 `src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/asset?useSSL=false&serverTimezone=UTC
    username: root
    password: root
```

### 3. 构建项目

```bash
mvn clean install
```

### 4. 运行应用

```bash
mvn spring-boot:run
```

应用将在 `http://localhost:8080` 启动。

## API 端点

### 股票资产 API (`/api/stocks`)

- `GET /api/stocks` - 获取所有资产
- `GET /api/stocks/{ticker}` - 获取单个资产
- `GET /api/stocks/search?query=AAPL` - 搜索资产
- `GET /api/stocks/type/{assetType}` - 按类型获取资产（STOCKS, CRYPTO, ETFS, BONDS）
- `GET /api/stocks/prices?tickers=AAPL,MSFT` - 获取多个资产价格
- `POST /api/stocks` - 创建新资产
- `PUT /api/stocks/{ticker}` - 更新资产
- `DELETE /api/stocks/{ticker}` - 删除资产

### Watchlist API (`/api/watchlist`)

- `GET /api/watchlist` - 获取 Watchlist
- `POST /api/watchlist/{ticker}` - 添加到 Watchlist
- `DELETE /api/watchlist/{ticker}` - 从 Watchlist 删除

### 投资组合 API (`/api/portfolio`)

- `GET /api/portfolio` - 获取投资组合概览
- `GET /api/portfolio/holdings` - 获取持仓列表
- `GET /api/portfolio/diversification` - 获取多元化分析
- `GET /api/portfolio/risks` - 获取风险指标

## 数据库表结构

### asset 表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| ticker | VARCHAR(10) | 股票代码（唯一） |
| name | VARCHAR(255) | 资产名称 |
| asset_type | ENUM | 资产类型：STOCKS, CRYPTO, ETFS, BONDS |
| current_price | DECIMAL(15,2) | 当前价格 |
| price_change | DECIMAL(15,2) | 价格变化 |
| price_change_percent | DECIMAL(10,4) | 价格变化百分比 |
| market_cap | BIGINT | 市值 |
| sector | VARCHAR(100) | 行业 |
| pe_ratio | DECIMAL(10,2) | PE比率 |
| dividend_yield | DECIMAL(10,4) | 股息收益率 |
| is_watchlist | BOOLEAN | 是否在 Watchlist 中 |
| created_at | TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | 更新时间 |

## 技术栈

- **Spring Boot 3.2.0** - Web 框架
- **Spring Data JPA** - ORM 框架
- **MySQL 8.0** - 数据库
- **Lombok** - 代码生成库
- **Maven** - 项目管理工具

## CORS 配置

后端已配置 CORS，允许来自 `http://localhost:5173` 的请求（前端地址）。

## 示例请求

### 获取所有资产

```bash
curl http://localhost:8080/api/stocks
```

### 搜索资产

```bash
curl "http://localhost:8080/api/stocks/search?query=AAPL"
```

### 添加到 Watchlist

```bash
curl -X POST http://localhost:8080/api/watchlist/AAPL
```

### 获取 Watchlist

```bash
curl http://localhost:8080/api/watchlist
```

## 常见问题

### 连接数据库失败

确保 MySQL 服务正在运行，并且数据库连接信息正确。

### 端口被占用

修改 `application.yml` 中的 `server.port` 配置。

## 许可证

MIT
