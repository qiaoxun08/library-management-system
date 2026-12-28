package com.library.controller;

import com.library.dto.Result;
import com.library.dto.PageResponse;
import com.library.entity.OperationLog;
import com.library.mapper.OperationLogMapper;
import com.library.annotation.RequirePermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/logs")
@Tag(name = "操作日志", description = "系统操作日志查询相关接口")
public class OperationLogController {

    @Autowired
    private OperationLogMapper operationLogMapper;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @RequirePermission("log:view")
    @Operation(summary = "分页获取操作日志")
    public Result<PageResponse<OperationLog>> getAllLogs(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "开始日期") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) String endDate) {
        int offset = (page - 1) * size;
        List<OperationLog> records = operationLogMapper.findPaged(offset, size, startDate, endDate);
        int total = operationLogMapper.countFiltered(startDate, endDate);
        return Result.success(PageResponse.of(records, total, page, size));
    }
}
