# Library Management System — Spring Boot + Vue

[![CI](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml/badge.svg)](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml) [![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE) [![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)](https://openjdk.org/) [![Vue](https://img.shields.io/badge/Vue-3-42b883?logo=vue.js&logoColor=white)](https://vuejs.org/)

> **让图书、座位、借阅、书评和运营数据在一套系统里协同工作。**

一个面向高校图书馆场景的全栈管理系统：Spring Boot 提供稳定的服务端能力，Vue 3 提供管理员、图书管理员和读者三套清晰的角色体验。

![Library dashboard preview](assets/library-dashboard.svg)

## 为什么值得看

- **业务闭环完整**：图书、借阅、预约、座位、书评、通知、罚款、黑名单和审计日志形成一套可运行的业务系统。
- **角色边界清晰**：管理员、图书管理员、读者各自拥有独立入口、权限和操作路径。
- **工程结构完整**：Spring Boot + MyBatis + MySQL + Redis + Vue 3 + Element Plus + ECharts。
- **质量基线可验证**：后端测试、Docker Compose、Flyway、RBAC、JWT、XSS 防护、操作日志、健康检查和导入导出均有明确入口。
- **适合继续演进**：模块边界清晰，可以继续扩展推荐、预约、统计、开放 API 或移动端。

## 产品能力

### 读者

- 搜索图书、借书、还书、续借和预约
- 预约座位、签到、签退和查看座位时间线
- 发布书评、点赞、回复和关注读者
- 查看借阅历史并导出个人记录
- 接收催还、罚款和预约到书通知
- 切换中文 / English

### 图书管理员

- 办理借书、还书和续借
- 审批图书预约
- 处理罚款和异常借阅

### 管理员

- 管理图书、读者、座位和黑名单
- 批量上下架、导入和导出图书
- 配置借阅天数、罚款规则和推荐参数
- 查看仪表盘、借阅趋势、座位热力图和运营数据
- 审查操作日志和登录日志

## 一条业务流

![Library role flow](assets/library-flow.svg)

`Reader → Librarian → Admin` 不是三个孤立页面，而是一条完整的业务链：

1. 读者发现资源并发起借阅、预约或评论。
2. 图书管理员完成业务动作和异常处理。
3. 管理员配置规则、观察数据并审计系统行为。

## 技术栈

### 后端

- Java 17
- Spring Boot 3.2
- Spring Security 6 + JWT
- MyBatis + MySQL 8
- Redis：验证码、缓存、分布式锁
- Apache POI / OpenCSV：导入导出
- springdoc-openapi：API 文档
- AES TypeHandler：字段级加密

### 前端

- Vue 3 + Vue Router + Vuex
- Element Plus
- ECharts
- vue-i18n
- Vite + PWA

### 交付

- Docker / Docker Compose
- Flyway 管理的版本化数据库迁移
- 24 个 Controller
- 25 个 Service 接口
- 24 个 Mapper
- 32 个前端页面
- 15 个后端测试类

## 快速开始

### Docker

```bash
cp .env.example .env
# 配置数据库、Redis、JWT、AES 和首次管理员账号
docker compose up -d
```

启动后：

- 前端：`http://localhost`
- 后端 API：`http://localhost:8080/api`
- Swagger：本地手动启动时可用

### 运维检查与备份

```bash
./scripts/check-health.sh
./scripts/backup-mysql.sh

# 恢复会替换当前数据库；执行前自动生成 pre-restore 快照
RESTORE_CONFIRM=RESTORE ./scripts/restore-mysql.sh backups/<file>.sql.gz
```

### 手动运行

```bash
# 1. 启动 MySQL 和 Redis；后端启动时由 Flyway 自动迁移数据库
redis-server

# 2. 启动后端
cd library-system
export SPRING_DATASOURCE_PASSWORD=...
export JWT_SECRET=$(openssl rand -base64 48)
mvn spring-boot:run

# 3. 启动前端
cd ../vue-frontend
npm install
npm run dev
```

## 项目结构

```text
library-management-system/
├── library-system/       # Spring Boot 后端
├── vue-frontend/         # Vue 3 前端
├── sql/                  # 迁移说明；实际迁移位于后端 resources/db/migration
├── docker-compose.yml    # 一键部署
├── ARCHITECTURE.md       # 架构和边界说明
└── docs/                 # 审计和工程文档
```

## 质量与安全

- 后端权限采用 RBAC + JWT；细粒度权限矩阵仍在逐步收敛。
- 数据库迁移由 Flyway 管理，关键状态更新采用条件写入和数据库约束。
- 健康检查提供 `/api/health`、`/api/ready` 和 `/api/version`。
- `.env`、密钥、真实数据和生产地址不进入仓库。
- 提交前运行：

```bash
cd library-system && JAVA_HOME=$(/usr/libexec/java_home -v 17) mvn test
cd ../vue-frontend && npm run build
```

## 文档

- [ARCHITECTURE.md](ARCHITECTURE.md)
- [CONTRIBUTING.md](CONTRIBUTING.md)
- [SECURITY.md](SECURITY.md)
- [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)
- [CHANGELOG.md](CHANGELOG.md)

## License

MIT.
