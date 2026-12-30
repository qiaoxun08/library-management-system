package com.library.config;

import com.library.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RbacJwtAuthenticationFilter rbacJwtAuthenticationFilter;

    @Value("${library.swagger.enabled:false}")
    private boolean swaggerEnabled;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> {})
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // 未认证/Token无效时返回 JSON 格式 401（默认返回 HTML，前端与其他客户端不友好）
            .exceptionHandling(ex -> ex.authenticationEntryPoint(
                (request, response, authException) -> {
                    response.setStatus(401);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":401,\"message\":\"未登录或Token已过期\"}");
                }))
            .authorizeHttpRequests(auth -> {
                auth.requestMatchers("/auth/login", "/auth/register", "/auth/captcha").permitAll();
                auth.requestMatchers("/health", "/ready", "/version").permitAll();
                if (swaggerEnabled) {
                    auth.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll();
                } else {
                    auth.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").denyAll();
                }
                auth
                    .requestMatchers("/admin/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                    .requestMatchers("/librarian/**").hasAnyRole("LIBRARIAN", "ADMIN", "SUPER_ADMIN")
                    .requestMatchers("/reader/**").hasAnyRole("READER", "ADMIN", "SUPER_ADMIN")
                    .requestMatchers("/books/**").authenticated()
                    .requestMatchers("/borrowings/**").authenticated()
                    .requestMatchers("/seats/**").authenticated()
                    .requestMatchers("/reservations/**").authenticated()
                    .requestMatchers("/readers/**").authenticated()
                    .requestMatchers("/config/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                    .requestMatchers("/logs/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                    .requestMatchers("/blacklist/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                    .anyRequest().authenticated();
            });

        // 使用 RBAC JWT 过滤器替代原有过滤器
        http.addFilterBefore(rbacJwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
