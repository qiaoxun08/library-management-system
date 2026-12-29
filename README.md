[![高校图书馆管理系统 · Spring Boot + Vue 3](assets/cover.png)](#本地启动)

[寻桥官网](https://xunqiao.xyz/projects#library-management-system) · [本地启动](#本地启动) · [借书和还书](#借书和还书) · [库存与权限](#库存与权限) · [English](README_EN.md)

**馆里只剩 1 册。两个人先后借它，再把同一笔归还提交两次，库存是多少？** 用 Spring Boot、Vue 3 和 MyBatis 跑一遍借还流程，观察可借册数从 `1 → 0 → 1`。另有座位预约、角色权限和操作审计。

![馆员借出一本书，读者核对到期日，馆员办理归还](assets/circulation.gif)

*动图用 Vue 前端和模拟接口录制。下方两种方式都运行真实的借阅服务。*

**只想验证库存逻辑？** 安装 JDK 17 和 Maven 后，复制下面三行即可在 H2 内存库跑[单册借还测试](library-system/src/test/java/com/library/integration/DemoCirculationIntegrationTest.java)，无需 Docker。

```bash
git clone https://github.com/qiaoxun08/library-management-system.git
cd library-management-system
mvn -f library-system/pom.xml -Dtest=DemoCirculationIntegrationTest test
```

测试会在借出期间再次执行初始化，检查第二位读者借不到书，并验证还两次仍只有一册。想看三个角色的操作界面，可以接着在仓库根目录从 `./scripts/setup-demo-env.sh` 开始。

## 本地启动

在本机启动 Docker，确认已安装 Compose v2 或更高版本、Bash、OpenSSL 和 curl。默认占用 `80`、`8080`、`3306`、`6379` 四个端口。首次构建需要下载镜像和依赖。

```bash
git clone https://github.com/qiaoxun08/library-management-system.git
cd library-management-system
./scripts/setup-demo-env.sh
docker compose up -d --build --wait
./scripts/check-health.sh
```

[初始化脚本](scripts/setup-demo-env.sh)只需执行一次。它会生成本地 `.env` 并在终端打印三个账号和随机密码，请妥善保存。健康检查中 `database` 和 `redis` 都显示 `UP` 后，就可以登录。

| 本地登录入口 | 演示账号 | 登录后 |
| --- | --- | --- |
| [管理员](http://localhost/login) | `admin` | 选择管理员角色，打开图书管理 |
| [馆员](http://localhost/login) | `librarian` | 选择图书管理员角色，打开借还管理 |
| [读者](http://localhost/student/login) | `20260001` | 搜索图书，查看自己的借阅记录 |

切换角色时先退出登录，或使用不同的浏览器配置文件。

<details>
<summary>启动排错与环境配置</summary>

- 已有 `.env` 时，脚本会拒绝覆盖。已有演示环境可保留原凭据和数据卷，从 `docker compose up -d --build --wait` 开始。
- 如果构建停留在 `mvn dependency:go-offline -q`，此时仍在准备 Java 依赖，服务尚未启动。需要查看下载进度时，可在[后端 Dockerfile](library-system/Dockerfile) 中临时去掉 `-q`，再运行 `docker compose --progress plain build backend`。
- 先看 `docker compose ps` 和 `docker compose logs --tail=80 backend`。[存活检查](http://localhost:8080/api/health)只确认服务能响应，[就绪检查](http://localhost:8080/api/ready)还会分别检查 MySQL 和 Redis。
- 在 [Compose 配置](docker-compose.yml)中调整宿主机端口后，同步修改访问地址。若把 API 映射到 8081，可运行 `BASE_URL=http://localhost:8081/api ./scripts/check-health.sh`。
- 暂停服务用 `docker compose stop`，下次用 `docker compose start` 恢复。请勿提交 `.env`。正式部署时按[环境变量模板](.env.example)重新设置凭据，保持 `DEMO_MODE=false`。

</details>

## 借书和还书

1. **查找样书** · 新演示环境已准备好《微型城市交通实验 / Micro City》（`DEMO-001`），可直接以馆员身份开始。已有馆藏时，可由管理员在[图书管理](http://localhost/admin/books)另录一本书，总册数和可借册数都设为 `1`。
2. **馆员借出** · 在[借还管理](http://localhost/librarian/borrow)选择读者 `20260001` 和《微型城市交通实验 / Micro City》或自备样书，确认借出。
3. **读者核对** · 在[我的借阅](http://localhost/reader/borrowings)查看到期时间，记下借阅编号，再搜书看看还剩几册可借。
4. **馆员归还** · 用刚才的借阅编号办理归还。再查库存，可借册数应回到 `1`。

[样书初始化](library-system/src/main/java/com/library/bootstrap/DemoBookBootstrapRunner.java)只在 `DEMO_MODE=true`、`DEMO_SEED_BOOK=true` 且书目为空时运行。新生成的演示配置已开启这两项。清空书目后如不想重启时重建样书，请关闭 `DEMO_SEED_BOOK`。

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

## 库存与权限

[Vue 路由](vue-frontend/src/router/index.js)把三个角色引向各自的工作台。[Nginx](vue-frontend/nginx.conf) 将 `/api` 转发到 Spring Boot。MyBatis 读写 MySQL，Flyway 管理表结构变更，Redis 用于锁和缓存。

从[借还页面](vue-frontend/src/views/librarian/BorrowReturnView.vue)发出的请求，先经过[控制器](library-system/src/main/java/com/library/controller/BorrowingController.java)的角色和动作权限检查。借阅服务会按图书 ID 加锁，最终由 [BookMapper](library-system/src/main/resources/mapper/BookMapper.xml) 执行这条条件更新。

```sql
UPDATE book
SET available_count = available_count - 1
WHERE id = #{id} AND available_count > 0
```

如果没有更新任何行，服务会重新检查库存并终止借阅。

归还时，馆员可能会重复提交同一笔记录。[归还 SQL](library-system/src/main/resources/mapper/BorrowingMapper.xml) 只更新还在借出的记录。第二次提交会返回第一次的结果，库存只加一次。对应的[集成测试](library-system/src/test/java/com/library/integration/BorrowingFlowIntegrationTest.java#L147-L160)连续调用两次 `returnBook`，核对借阅编号、状态和可借册数。

| 功能 | 实现 | 测试或文档 |
| --- | --- | --- |
| 借还与续借 | [借阅服务](library-system/src/main/java/com/library/service/impl/BorrowingServiceImpl.java) | [借阅测试](library-system/src/test/java/com/library/integration/BorrowingFlowIntegrationTest.java) |
| 防止重复预约座位 | [座位和时段的唯一索引](library-system/src/main/resources/db/migration/V7__transaction_integrity.sql) | [预约测试](library-system/src/test/java/com/library/integration/SeatReservationFlowIntegrationTest.java) |
| 预约审批权限 | [权限检查](library-system/src/main/java/com/library/aspect/PermissionAspect.java) | [角色权限表](docs/RBAC_MATRIX.md) |
| 操作日志 | [审计切面](library-system/src/main/java/com/library/aspect/OperationLogAspect.java) | [请求编号和操作结果](library-system/src/main/resources/db/migration/V8__audit_enrichment.sql) |

### 后端测试

装好 JDK 17 和 Maven 后，在仓库根目录运行以下命令。

```bash
cd library-system
mvn -Dtest=BorrowingFlowIntegrationTest,SeatReservationFlowIntegrationTest,PermissionAspectTest test
```

集成测试使用 H2。要验证完整开发环境，另备 Node.js 22、npm 和 Docker Compose，在仓库根目录运行 `./scripts/validate.sh`。脚本还会安装前端依赖、审计依赖并构建前端。

[API 契约](docs/API_CONTRACT.md) · [数据库备份](scripts/backup-mysql.sh) · [恢复脚本](scripts/restore-mysql.sh) · [依赖扫描](docs/DEPENDENCY_SCAN.md)

提交问题时请写明登录角色、复现步骤和预期结果，并隐去凭据和读者信息。

[架构](ARCHITECTURE.md) · [贡献指南](CONTRIBUTING.md) · [安全反馈](SECURITY.md) · [更新记录](CHANGELOG.md) · [MIT](LICENSE)

[![CI](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml/badge.svg)](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml) [![MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
