package com.library.event;

public record LoginLogEvent(
        String username,
        String role,
        Integer status,
        String failReason,
        String ip,
        String userAgent
) {
}
