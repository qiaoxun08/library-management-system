# Library Management System — Spring Boot + Vue

[![CI](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml/badge.svg)](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)](https://openjdk.org/)
[![Vue](https://img.shields.io/badge/Vue-3-42b883?logo=vue.js&logoColor=white)](https://vuejs.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6db33f?logo=springboot)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ed?logo=docker&logoColor=white)](docker-compose.yml)
[![GitHub stars](https://img.shields.io/github/stars/qiaoxun08/library-management-system?style=for-the-badge&logo=github&label=Star)](https://github.com/qiaoxun08/library-management-system/stargazers)
[![中文文档](https://img.shields.io/badge/文档-中文-2f74c0)](README.md)

> **把图书、座位、借阅、预约、书评和运营审计，做成一套真正可运行的高校图书馆产品。**

面向高校图书馆场景的全栈管理系统。它不是一组孤立的 CRUD 页面，而是围绕**读者、图书管理员、管理员**三种角色组织起来的业务工作台。

![Three real library workspaces](assets/readme-cover.jpg)

[快速开始](#快速开始) · [产品总览](#产品总览) · [核心流程](#三条核心流程) · [文档入口](#文档入口) · [English](README_EN.md)

> **本地可运行、可部署、可继续演进的开源图书馆产品基线。**

**如果你在找一套能直接 clone、跑起来、继续开发的高校图书馆全栈项目，欢迎点个 Star 支持：[Star this repository →](https://github.com/qiaoxun08/library-management-system/stargazers)**

### 60 秒 Clone

```bash
git clone https://github.com/qiaoxun08/library-management-system.git
cd library-management-system
cp .env.example .env
docker compose up -d
```

![Tests](https://img.shields.io/badge/tests-117%20passed-success?style=flat-square)
![Migrations](https://img.shields.io/badge/Flyway-8%20migrations-blue?style=flat-square)
![Workspaces](https://img.shields.io/badge/workspaces-3%20roles-orange?style=flat-square)
![Production audit](https://img.shields.io/badge/npm%20production%20audit-passed-success?style=flat-square)

## 为什么值得 Clone

- **打开就能看懂**：三条角色流程、真实界面截图、清晰的项目结构和可验证的启动命令。
- **不是玩具 Demo**：包含数据库迁移、权限矩阵、审计、健康检查、备份恢复和 CI。
- **数据边界干净**：演示数据全部为合成数据，不含真实学校、读者、借阅记录或私有配置。
- **适合二次开发**：前后端边界、领域服务、API 契约和运维脚本都已经拆开。

## 它适合谁

| 场景 | 为什么合适 |
|---|---|
| 课程设计 / 毕业设计 | 有完整前后端、数据库、权限、测试和部署链路 |
| 高校图书馆内部工具原型 | 覆盖借阅、座位、预约、罚款、通知和审计 |
| Spring Boot + Vue 全栈学习 | 可以顺着三条角色流程阅读完整实现 |
| 二次开发 | 可继续扩展移动端、开放 API、推荐系统、智能座位和数据分析 |

## 3 分钟看懂这个项目

1. 看上面的真实界面：先了解读者、图书管理员和管理员的工作台。
2. 运行 `docker compose up -d`：验证项目确实能启动。
3. 打开 [API 契约基线](docs/API_CONTRACT.md)：快速理解前后端边界。
4. 进入 `library-system/src/main/java/com/library/domain`：查看状态规则和业务约束。

## 真实界面预览

以下截图来自本地运行的 Vue 3 界面，展示真实组件、导航和响应式布局；其中的数据为合成演示数据。

<p align="center">
  <img src="assets/screenshots/reader-dashboard.jpg" alt="Reader workspace" width="49%">
  <img src="assets/screenshots/librarian-dashboard.jpg" alt="Librarian workspace" width="49%">
</p>

<p align="center">
  <img src="assets/screenshots/admin-dashboard.jpg" alt="Administrator workspace" width="49%">
  <img src="assets/screenshots/reader-mobile.jpg" alt="Reader mobile workspace" width="32%">
</p>

登录入口也使用同一套视觉系统：[管理员登录](assets/screenshots/admin-login.jpg) · [读者登录](assets/screenshots/reader-login.jpg)

## 先看这三个工作台

![Reader, librarian and administrator workspaces](assets/role-workspaces.svg)

| 入口 | 你会先看到什么 | 适合谁 |
|---|---|---|
| [读者工作台](#读者从发现到归还) | 到期提醒、预约、座位、罚款和通知 | 借阅和学习的日常入口 |
| [图书管理员工作台](#图书管理员从待办到闭环) | 借还、审批、逾期和异常队列 | 服务台和流通岗位 |
| [管理工作台](#管理员从数据到治理) | 风险、库存、账号、规则和审计 | 馆务和系统治理 |

## 为什么值得看

- **业务闭环完整**：图书、借阅、预约、座位、书评、通知、罚款、黑名单和审计日志形成一条可运行的业务链。
- **角色工作台清晰**：读者看任务和到期提醒，图书管理员处理待办队列，管理员看风险、库存和审计。
- **工程边界明确**：Spring Boot + MyBatis + MySQL + Redis + Vue 3 + Element Plus + ECharts。
- **质量可验证**：Flyway 迁移、RBAC、JWT、请求追踪、健康检查、备份恢复、测试和 CI 都有明确入口。
- **适合继续演进**：领域服务、Mapper、权限矩阵和 API 契约已拆开，可继续扩展移动端、开放 API、推荐和智能座位。

## 产品总览

| 角色 | 首要任务 | 工作台重点 |
|---|---|---|
| 读者 | 找书、借还、座位、书评 | 可借图书、待取预约、到期借阅、座位签到、罚款与通知 |
| 图书管理员 | 高频办理与异常处理 | 待处理借还、预约审批、逾期跟进、罚款队列、异常借阅 |
| 管理员 | 运营与治理 | 借阅趋势、座位利用率、逾期风险、库存异常、账号与审计 |

## 三条核心流程

![Reader, librarian and administrator workflow](assets/library-flow.svg)

### 读者：从发现到归还

```text
搜索图书 → 借阅 → 续借/归还 → 罚款处理
    └──────→ 图书预约 → 馆员审批 → 取书
    └──────→ 座位预约 → 签到 → 签退/超时释放
    └──────→ 书评、点赞、回复、关注
```

### 图书管理员：从待办到闭环

```text
工作队列 → 办理借还/续借 → 处理逾期与罚款
          → 审批图书预约 → 审批座位预约
          → 处理异常借阅 → 留下操作审计
```

### 管理员：从数据到治理

```text
运营概览 → 借阅趋势/座位利用率/逾期风险
          → 图书/读者/座位/账号管理
          → 规则配置/黑名单/日志审查/数据导出
```

## 技术栈

### 后端

- Java 17、Spring Boot 3.5、Spring Security、JWT
- MyBatis、MySQL 8、Redis
- Flyway 版本化数据库迁移
- Apache POI、OpenCSV、springdoc-openapi
- 条件状态更新、数据库约束、分布式锁、幂等处理

### 前端

- Vue 3、Vue Router、Vuex、Vue I18n
- Element Plus、ECharts、Vite、PWA
- 响应式布局、Light/Dark、键盘焦点、减少动态效果支持

### 部署与运维

- Docker Compose 一键启动
- `/api/health`、`/api/ready`、`/api/version`
- 备份、恢复、健康检查、性能冒烟和统一验证脚本

## 快速开始

### Docker

```bash
cp .env.example .env
# 填写数据库、Redis、JWT、AES 和首次管理员账号
docker compose up -d
```

启动后：

- 前端：`http://localhost`
- 后端 API：`http://localhost:8080/api`
- API 文档：本地开发环境可访问 springdoc 页面

首次管理员只从环境变量创建，仓库不保存默认密码、真实读者数据或数据库地址。

### 手动运行

```bash
# MySQL 与 Redis 就绪后，启动后端
cd library-system
export SPRING_DATASOURCE_PASSWORD=...
export JWT_SECRET=$(openssl rand -base64 48)
mvn spring-boot:run

# 启动前端
cd ../vue-frontend
npm install
npm run dev
```

## 质量与验证

```bash
./scripts/validate.sh
```

当前验证基线：

- 后端 117 个测试通过，5 个并发/环境测试暂跳过。
- 前端 3 个工具测试通过，生产构建通过。
- 前端生产依赖审计：`npm audit --omit=dev --audit-level=high` 通过。
- Flyway 迁移链：8 个版本文件，迁移安全检查通过。
- Docker Compose 配置检查通过。

完整 Maven 依赖扫描仍有 Spring Framework 6.x / Spring Security 6.x 的上游安全项，详见 [依赖扫描记录](docs/DEPENDENCY_SCAN.md)。这些升级需要单独的 Spring Boot 4 迁移，不应通过强制覆盖依赖来绕过。

## 项目结构

```text
library-management-system/
├── library-system/                         # Spring Boot 后端
│   ├── src/main/java/com/library/          # controller / service / mapper / domain
│   └── src/main/resources/db/migration/    # Flyway V1-V8
├── vue-frontend/                           # Vue 3 前端
│   ├── src/views/                          # 三类角色工作台
│   └── tests/                              # 前端工具测试
├── scripts/                                # 验证、备份、恢复、健康和性能脚本
├── assets/                                 # README 展示图与界面截图
│   ├── readme-cover.jpg                    # 三角色真实界面封面
│   └── screenshots/                        # 合成演示数据的真实 UI 截图
├── docs/                                   # API、RBAC、架构和安全文档
├── docker-compose.yml
└── README_EN.md
```

## 项目定位

- **它是**：一个可本地启动、可部署、可阅读源码的高校图书馆全栈基线。
- **它包含**：三条角色流程、版本化数据库迁移、权限矩阵、审计记录、健康检查和验证脚本。
- **它不包含**：线上托管地址、真实学校数据、默认密码或未经脱敏的真实截图。

## 文档入口

- [架构说明](ARCHITECTURE.md)
- [API 契约基线](docs/API_CONTRACT.md)
- [RBAC 权限矩阵](docs/RBAC_MATRIX.md)
- [依赖安全扫描](docs/DEPENDENCY_SCAN.md)
- [贡献指南](CONTRIBUTING.md)
- [安全策略](SECURITY.md)
- [变更记录](CHANGELOG.md)
- [English README](README_EN.md)

## 贡献

欢迎提交 issue、功能建议和小步可审的 PR。提交前请运行：

```bash
./scripts/validate.sh
```

请不要提交真实学校、真实读者、真实借阅记录、密码、私有配置、数据库地址或未经脱敏的截图。

## License

MIT.
