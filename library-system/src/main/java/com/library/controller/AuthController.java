package com.library.controller;

import com.library.annotation.OperLog;
import com.library.dto.LoginRequest;
import com.library.dto.LoginResponse;
import com.library.dto.PasswordChangeRequest;
import com.library.dto.Result;
import com.library.entity.Reader;
import com.library.exception.BusinessException;
import com.library.service.AuthService;
import com.library.service.TokenRevocationService;
import com.library.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@Tag(name = "认证管理", description = "登录、注册相关接口")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户名密码登录，返回JWT Token")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return Result.success(response);
    }

    @PostMapping("/register")
    @OperLog(module = "认证管理", action = "注册读者")
    @Operation(summary = "读者注册", description = "新读者注册账号")
    public Result<Reader> register(@Valid @RequestBody Reader reader) {
        Reader newReader = authService.register(reader);
        return Result.success(newReader);
    }

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private TokenRevocationService tokenRevocationService;

    /**
     * 修改密码：从 JWT Token 解析用户信息，验证旧密码后修改为新密码
     */
    @PostMapping("/change-password")
    @OperLog(module = "认证管理", action = "修改密码")
    @Operation(summary = "修改密码", description = "验证旧密码后修改为新密码")
    public Result<Void> changePassword(@Valid @RequestBody PasswordChangeRequest request,
                                        HttpServletRequest httpRequest) {
        // 从 Authorization 请求头解析 JWT Token
        String authHeader = httpRequest.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new BusinessException(401, "未登录或Token无效");
        }
        String token = authHeader.substring(7);
        Claims claims = jwtUtil.getAllClaimsFromToken(token);
        String userType = claims.get("userType", String.class);
        Integer userId = claims.get("userId", Integer.class);
        if (userType == null || userId == null) {
            throw new BusinessException(401, "Token信息不完整，请重新登录");
        }
        authService.changePassword(userType, userId, request.getOldPassword(), request.getNewPassword());
        tokenRevocationService.revoke(claims.getId(), claims.getExpiration());
        return Result.success(null);
    }

    @PostMapping("/refresh")
    @Operation(summary = "刷新Token", description = "传入旧Token获取新Token，用于无感续期。已禁用账户无法续期")
    public Result<Map<String, String>> refreshToken(@RequestBody Map<String, String> body) {
        String oldToken = body.get("token");
        if (oldToken == null || oldToken.isEmpty()) {
            return Result.error(400, "Token不能为空");
        }
        // 刷新前校验旧 Token 有效性及账户当前状态（禁用账户不可续期）
        String newToken = authService.refreshUserToken(oldToken);
        if (newToken == null) {
            return Result.error(401, "Token无效、已过期或账户已被禁用");
        }
        return Result.success(Map.of("token", newToken));
    }
}
