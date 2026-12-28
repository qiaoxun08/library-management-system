# RBAC 权限矩阵

本表是接口层的最低权限基线。`@PreAuthorize` 负责角色准入，
`@RequirePermission` 负责动作级授权；数据归属仍由服务层校验。

| 资源 | 动作 | 权限键 | 管理员 | 图书管理员 | 读者 | 数据范围 |
|---|---|---|---:|---:|---:|---|
| 图书 | 查看 | `book:view` | 是 | 是 | 是 | 公共目录 |
| 图书 | 创建/修改/删除 | `book:create` / `book:update` / `book:delete` | 是 | 是 | 否 | 管理范围 |
| 图书 | 导入/导出 | `book:import` / `book:export` | 是 | 是 | 否 | 管理范围 |
| 借阅 | 查看 | `borrow:view` | 是 | 是 | 本人 | 本人或管理范围 |
| 借阅 | 借出 | `borrow:create` | 是 | 是 | 是 | 本人或代办 |
| 借阅 | 归还 | `borrow:return` | 是 | 是 | 本人 | 本人或代办 |
| 借阅 | 续借 | `borrow:renew` | 是 | 是 | 本人 | 本人或代办 |
| 借阅 | 审批 | `borrow:approve` | 是 | 是 | 否 | 管理范围 |
| 罚款 | 缴纳/处理 | `borrow:pay_fine` | 是 | 是 | 否 | 管理范围 |
| 座位 | 查看 | `seat:view` | 是 | 是 | 是 | 公共资源 |
| 座位 | 预约 | `seat:reserve` | 是 | 是 | 是 | 本人 |
| 座位 | 签到/签退 | `seat:checkin` | 是 | 是 | 本人 | 本人 |
| 座位 | 管理 | `seat:manage` | 是 | 是 | 否 | 管理范围 |
| 读者 | 查看 | `reader:view` | 是 | 是 | 本人 | 本人或管理范围 |
| 读者 | 修改 | `reader:update` | 是 | 是 | 本人 | 本人或管理范围 |
| 读者 | 禁用/黑名单 | `reader:ban` / `reader:manage_blacklist` | 是 | 否 | 否 | 管理范围 |
| 读者 | 重置密码 | `reader:reset_password` | 是 | 否 | 否 | 管理范围 |
| 书评 | 发布 | `review:create` | 是 | 是 | 是 | 本人 |
| 书评 | 删除 | `review:delete` | 是 | 是 | 本人 | 本人或审核范围 |
| 书评 | 回复 | `review:reply` | 是 | 是 | 是 | 本人 |
| 统计 | 查看 | `stats:view` | 是 | 是 | 否 | 聚合数据 |
| 系统配置 | 修改 | `config:update` | 是 | 否 | 否 | 系统范围 |
| 日志 | 查看 | `log:view` | 是 | 否 | 否 | 审计范围 |
| 日志 | 导出 | `log:export` | 是 | 否 | 否 | 审计范围 |
| 数据 | 导出 | `export:data` | 是 | 是 | 否 | 管理范围 |
| 账号 | 查看/创建/修改/删除 | `user:view` / `user:create` / `user:update` / `user:delete` | 是 | 否 | 否 | 账号范围 |

## 执行规则

1. 角色只能解决“谁可以进入”，不能替代资源归属校验。
2. 读者传入的 `readerId` 对本人数据一律以 JWT 身份覆盖。
3. 批量、删除、重置密码、导出和审批必须记录审计结果。
4. 任何新增接口都必须同时补充权限键、数据范围、审计和契约测试。
