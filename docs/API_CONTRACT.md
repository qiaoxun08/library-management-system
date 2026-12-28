# API Contract Baseline

## Envelope

成功响应：

```json
{ "code": 200, "message": "success", "data": {} }
```

分页响应统一使用：

```json
{
  "items": [],
  "total": 0,
  "page": 1,
  "size": 20
}
```

`/logs` 已按此格式返回。后续新增列表接口必须使用 `PageResponse<T>`，
不要继续引入 `records`、`list`、`rows` 等私有字段名。

## Errors

- `400`：请求格式、字段校验或业务状态不允许。
- `401`：未认证、Token 无效或过期。
- `403`：角色、权限或数据归属不足。
- `404`：对象不存在。
- `409`：并发状态变化或幂等冲突。
- `429`：限流。
- `500`：未分类系统错误，不返回内部堆栈。

`BusinessException` 的数值 code 会映射到对应 HTTP status。新增错误必须
同时定义稳定 code、用户可读 message 和 OpenAPI 示例。

## Mutations

借阅、续借、还书、预约审批、签到和缴纳罚款必须：

1. 使用条件状态更新或数据库唯一约束。
2. 对重复请求返回已有状态或明确 `409`。
3. 记录请求 ID、结果、对象 ID 和错误信息。
4. 在契约测试中覆盖重复提交和并发冲突。

## Versioning

当前接口路径不带版本前缀，属于基线兼容期。破坏性字段变更必须新增
`/api/v2` 或提供迁移窗口，并同步 OpenAPI 文档。
