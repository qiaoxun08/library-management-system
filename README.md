[![高校图书馆管理系统 · Spring Boot + Vue 3](assets/cover.png)](#跟着借一本书)

[**本地启动**](#本地启动) · [跟着借一本书](#跟着借一本书) · [从业务读源码](#从业务读源码) · [English](README_EN.md)

**两个人同时借最后一册书，谁能借到？** 在读者、馆员和管理员三个工作台体验借还与座位预约，再到 Spring Boot 和 MySQL 里追踪库存、权限与审计记录。

![图书借出、读者核对到期日、馆员归还与库存恢复](assets/circulation.gif)

*使用真实 Vue 页面和合成接口数据录制。新建演示库会创建账号，馆藏需要自行添加。*

## 本地启动

先启动 Docker，准备好 Compose v2 或更高版本、Bash、OpenSSL 和 curl。首次构建需要下载镜像和依赖。请在可信的本地环境运行，确认 `80`、`8080`、`3306`、`6379` 端口可用。

```bash
git clone https://github.com/qiaoxun08/library-management-system.git
cd library-management-system
./scripts/setup-demo-env.sh
docker compose up -d --build --wait
./scripts/check-health.sh
```

[初始化脚本](scripts/setup-demo-env.sh)只需执行一次。它会生成本地 `.env` 并在终端打印三个账号和随机密码，请妥善保存。健康检查中 `database` 和 `redis` 都显示 `UP` 后，就可以登录。

| 本地登录入口 | 演示账号 | 登录后先去哪 |
| --- | --- | --- |
| [管理员](http://localhost/login) | `admin` | 选择管理员角色，打开图书管理 |
| [馆员](http://localhost/login) | `librarian` | 选择图书管理员角色，打开借还管理 |
| [读者](http://localhost/student/login) | `20260001` | 搜索图书，查看自己的借阅记录 |

切换角色时先退出登录，或使用不同的浏览器配置文件。

<details>
<summary>已有 .env、端口被占用或服务一直没就绪？</summary>

- 已有 `.env` 时，脚本会拒绝覆盖。已有演示环境可保留原凭据和数据卷，从 `docker compose up -d --build --wait` 开始。
- 如果构建停留在 `mvn dependency:go-offline -q`，此时仍在准备 Java 依赖，服务尚未启动。需要查看下载进度时，可在[后端 Dockerfile](library-system/Dockerfile) 中临时去掉 `-q`，再运行 `docker compose --progress plain build backend`。
- 先看 `docker compose ps` 和 `docker compose logs --tail=80 backend`。[存活检查](http://localhost:8080/api/health)只确认服务能响应，[就绪检查](http://localhost:8080/api/ready)还会分别检查 MySQL 和 Redis。
- 在 [Compose 配置](docker-compose.yml)中调整宿主机端口后，同步修改访问地址。若把 API 映射到 8081，可运行 `BASE_URL=http://localhost:8081/api ./scripts/check-health.sh`。
- 体验结束运行 `docker compose stop`，下次用 `docker compose start` 恢复。请勿提交 `.env`。正式部署时按[环境变量模板](.env.example)重新设置凭据，保持 `DEMO_MODE=false`。

</details>

## 跟着借一本书

1. **管理员建档** · 在[图书管理](http://localhost/admin/books)录入一本样书，填写 ISBN、书名和作者，把总册数和可借册数都设为 `1`。
2. **馆员借出** · 在[借还管理](http://localhost/librarian/borrow)选择读者 `20260001` 和刚录入的书，确认借出。
3. **读者核对** · 在[我的借阅](http://localhost/reader/borrowings)查看到期时间，记下借阅编号，再搜书看看还剩几册可借。
4. **馆员归还** · 用刚才的借阅编号办理归还。再查库存，可借册数应回到 `1`。

<details>
<summary>展开查看三个工作台、手机端和登录页</summary>

| 读者端 | 管理端 |
| --- | --- |
| ![读者浏览图书馆工作台](assets/demo-reader.gif) | ![管理员查看运营看板](assets/demo-admin.gif) |

**读者端** · 检索图书、续借、预约座位、签到、写书评和查看通知。

![读者首页](assets/screenshots/reader-dashboard.jpg)

**馆员端** · 办理借还、审批预约、查看记录和处理罚款。

![馆员工作台](assets/screenshots/librarian-dashboard.jpg)

**管理端** · 维护馆藏、账号与座位，查看借阅统计和操作日志。

![管理员看板](assets/screenshots/admin-dashboard.jpg)

[手机端](assets/screenshots/reader-mobile.jpg) · [管理人员登录](assets/screenshots/admin-login.jpg) · [读者登录](assets/screenshots/reader-login.jpg)

</details>

## 从业务读源码

[Vue 路由](vue-frontend/src/router/index.js)把三个角色引向各自的工作台。[Nginx](vue-frontend/nginx.conf) 将 `/api` 转发到 Spring Boot。MyBatis 读写 MySQL，Flyway 管理表结构变更，Redis 用于锁和缓存。

**最后一册是怎么扣掉的？** 从[借还页面](vue-frontend/src/views/librarian/BorrowReturnView.vue)发出的请求，先经过[控制器](library-system/src/main/java/com/library/controller/BorrowingController.java)的角色和动作权限检查。借阅服务会按图书 ID 加锁，最终由 [BookMapper](library-system/src/main/resources/mapper/BookMapper.xml) 执行这条条件更新。

```sql
UPDATE book
SET available_count = available_count - 1
WHERE id = #{id} AND available_count > 0
```

如果更新了零行，服务会重新检查库存并停止这次借阅。归还时，[另一条条件更新](library-system/src/main/resources/mapper/BorrowingMapper.xml)只允许处于借出状态的记录完成归还。

| 想弄懂的问题 | 先读实现 | 再核对 |
| --- | --- | --- |
| 同一本书连续点两次归还，库存会多加一次吗？ | [借还服务](library-system/src/main/java/com/library/service/impl/BorrowingServiceImpl.java) | [借还、续借与重复归还测试](library-system/src/test/java/com/library/integration/BorrowingFlowIntegrationTest.java) |
| 两人预约同一座位、同一时段怎么办？ | [有效预约唯一索引](library-system/src/main/resources/db/migration/V7__transaction_integrity.sql) | [预约流程测试](library-system/src/test/java/com/library/integration/SeatReservationFlowIntegrationTest.java) |
| 谁能审批预约？ | [动作权限检查](library-system/src/main/java/com/library/aspect/PermissionAspect.java) | [角色权限矩阵](docs/RBAC_MATRIX.md) |
| 出现异常时如何追踪操作？ | [审计切面](library-system/src/main/java/com/library/aspect/OperationLogAspect.java) | [请求编号和操作结果](library-system/src/main/resources/db/migration/V8__audit_enrichment.sql) |

**只想先跑业务测试**，准备好 JDK 17 和 Maven，在仓库根目录执行以下命令。

```bash
cd library-system
mvn -Dtest=BorrowingFlowIntegrationTest,SeatReservationFlowIntegrationTest,PermissionAspectTest test
```

集成测试使用 H2。要验证完整开发环境，另备 Node.js 22、npm 和 Docker Compose，在仓库根目录运行 `./scripts/validate.sh`。脚本还会安装前端依赖、审计依赖并构建前端。

[API 契约](docs/API_CONTRACT.md) · [数据库备份](scripts/backup-mysql.sh) · [恢复脚本](scripts/restore-mysql.sh) · [依赖扫描](docs/DEPENDENCY_SCAN.md)

如果这条借还流程帮你理解了多角色系统的设计，欢迎点个 Star。反馈问题时，写清角色、操作和预期结果就很有帮助，请隐去凭据和读者信息。

[架构](ARCHITECTURE.md) · [贡献指南](CONTRIBUTING.md) · [安全反馈](SECURITY.md) · [更新记录](CHANGELOG.md) · [MIT](LICENSE)

[![CI](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml/badge.svg)](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml) [![MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
