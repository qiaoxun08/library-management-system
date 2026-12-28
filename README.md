# University Library Management System — Spring Boot + Vue

[![CI](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml/badge.svg)](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Java 17](https://img.shields.io/badge/Java-17-orange?logo=openjdk)](https://openjdk.org/)
[![Vue 3](https://img.shields.io/badge/Vue-3-42b883?logo=vue.js&logoColor=white)](https://vuejs.org/)
[![GitHub stars](https://img.shields.io/github/stars/qiaoxun08/library-management-system?style=for-the-badge&logo=github&label=Star)](https://github.com/qiaoxun08/library-management-system/stargazers)

> **面向高校图书馆的全栈业务系统：图书借阅、座位预约、书评社交、RBAC、审计与运营看板。**

![University Library Management System hero](assets/hero-device-showcase.jpg)

[2 分钟上手](#2-分钟极速上手) · [核心界面](#核心界面与功能导览) · [架构](#架构与技术栈) · [English](README_EN.md)

## 核心体验

<p align="center">
  <img src="assets/demo-reader.gif" alt="Reader workflow demo" width="49%">
  <img src="assets/demo-admin.gif" alt="Administrator workflow demo" width="49%">
</p>

> 以上动图来自本地真实运行的 Vue 3 界面，演示数据为合成数据。

## 为什么不是普通 CRUD

| 普通课程项目 | 本项目 |
|---|---|
| 页面之间各查各的 | 读者、馆员、管理员围绕同一条业务链协作 |
| 代码里散落 `if (status == ...)` | 状态转换、库存、预约和签到有统一约束与条件更新 |
| `ROLE_ADMIN` 就算权限系统 | 资源、动作、范围、数据归属和审计分别建模 |
| 只要能启动 | Docker、Flyway、健康检查、备份恢复、测试和 CI 都有入口 |
| 假截图和空页面 | 真实 UI 截图、响应式展示和可重复的本地演示初始化 |

### 工程含金量

- **数据库可演进**：Flyway V1-V8、检查约束、唯一索引和活动记录约束。
- **并发可解释**：借还、续借、罚款、预约和签到采用条件状态更新；关键转换返回 `409`。
- **权限可审计**：角色准入、动作级权限、请求 ID、操作结果、对象 ID 和错误记录。
- **运维可恢复**：备份、恢复前快照、健康检查、性能冒烟和统一验证脚本。
- **前端可交付**：角色工作台、Light/Dark、320px 移动端、焦点可见和减少动态效果支持。

## 核心界面与功能导览

### 读者端：从发现到归还

![Reader workspace](assets/screenshots/reader-dashboard.jpg)

搜索图书 → 借阅/续借/归还 → 到期提醒 → 罚款处理；座位预约 → 签到 → 签退；书评、点赞、回复和通知。

### 馆员端：从待办到闭环

![Librarian workspace](assets/screenshots/librarian-dashboard.jpg)

借还队列、预约审批、逾期跟进、罚款处理、异常借阅和操作审计集中在同一工作台。

### 管理端：从数据到治理

![Administrator workspace](assets/screenshots/admin-dashboard.jpg)

借阅趋势、座位利用率、逾期风险、库存异常、账号、规则、黑名单、日志和数据导出。

<details>
<summary>移动端与登录入口</summary>

<p align="center">
  <img src="assets/screenshots/reader-mobile.jpg" alt="Reader mobile workspace" width="32%">
</p>

[管理员登录](assets/screenshots/admin-login.jpg) · [读者登录](assets/screenshots/reader-login.jpg)
</details>

## 架构与技术栈

```mermaid
flowchart LR
    U[读者 / 馆员 / 管理员] --> V[Vue 3 + Element Plus]
    V --> N[Nginx]
    N --> A[Spring Boot API]
    A --> D[Domain Rules]
    D --> M[MyBatis]
    M --> DB[(MySQL 8)]
    A --> R[(Redis)]
    A --> F[Flyway]
    A --> L[RBAC + Audit]
    C[Docker Compose] --> V
    C --> A
    C --> DB
    C --> R
```

- **后端**：Java 17、Spring Boot 3.5、Spring Security、JWT、MyBatis、MySQL、Redis。
- **前端**：Vue 3、Vue Router、Vuex、Vue I18n、Element Plus、ECharts、Vite、PWA。
- **交付**：Docker Compose、Flyway、健康检查、备份恢复、生产依赖审计和 CI。

## 2 分钟极速上手

```bash
git clone https://github.com/qiaoxun08/library-management-system.git
cd library-management-system
./scripts/setup-demo-env.sh
docker compose up -d
```

`setup-demo-env.sh` 只生成本地 `.env` 和随机演示凭据，并打印管理员、馆员、读者三个登录账号。仓库不保存任何真实密码。

启动后：

- 前端：`http://localhost`
- API：`http://localhost:8080/api`
- Health：`http://localhost:8080/api/health`
- Ready：`http://localhost:8080/api/ready`

<details>
<summary>生产环境变量</summary>

复制 `.env.example`，至少配置：

- `DB_PASSWORD`
- `REDIS_PASSWORD`
- `JWT_SECRET`
- `AES_SECRET_KEY`
- `BOOTSTRAP_ADMIN_USERNAME`
- `BOOTSTRAP_ADMIN_PASSWORD`

生产环境保持 `DEMO_MODE=false`。详细字段见 [`.env.example`](.env.example)。
</details>

<details>
<summary>项目结构</summary>

```text
library-management-system/
├── library-system/src/main/java/com/library/       # controller / service / domain / mapper
├── library-system/src/main/resources/db/migration/ # Flyway V1-V8
├── vue-frontend/src/views/                        # 三类角色工作台
├── assets/screenshots/                            # 真实 UI 截图
├── assets/demo-reader.gif                         # 读者流程动图
├── assets/demo-admin.gif                          # 管理端流程动图
├── scripts/                                       # 验证、演示、备份、恢复、性能脚本
├── docs/                                          # API、RBAC、架构和安全文档
└── docker-compose.yml
```
</details>

<details>
<summary>API、权限和验证文档</summary>

- [API 契约基线](docs/API_CONTRACT.md)
- [RBAC 权限矩阵](docs/RBAC_MATRIX.md)
- [架构说明](ARCHITECTURE.md)
- [依赖安全扫描](docs/DEPENDENCY_SCAN.md)
- [贡献指南](CONTRIBUTING.md)
- [安全策略](SECURITY.md)

统一验证：

```bash
./scripts/validate.sh
```
</details>

## 数据边界

演示界面使用合成数据；仓库不包含真实学校、读者、借阅记录、密码、数据库地址或未经脱敏的截图。

## Contributing

欢迎 issue、功能建议和小步可审的 PR。提交前运行 `./scripts/validate.sh`，并保持权限、API 契约和迁移顺序可追踪。

## License

[MIT](LICENSE)
