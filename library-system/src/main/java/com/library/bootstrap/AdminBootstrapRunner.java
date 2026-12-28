package com.library.bootstrap;

import com.library.entity.Admin;
import com.library.entity.SysRole;
import com.library.entity.SysUserRole;
import com.library.mapper.AdminMapper;
import com.library.mapper.SysRoleMapper;
import com.library.mapper.SysUserRoleMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class AdminBootstrapRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);
    private static final int MIN_PASSWORD_LENGTH = 12;

    private final AdminMapper adminMapper;
    private final PasswordEncoder passwordEncoder;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;

    @Value("${bootstrap.admin.username:}")
    private String username;

    @Value("${bootstrap.admin.password:}")
    private String password;

    public AdminBootstrapRunner(AdminMapper adminMapper,
                                PasswordEncoder passwordEncoder,
                                SysRoleMapper sysRoleMapper,
                                SysUserRoleMapper sysUserRoleMapper) {
        this.adminMapper = adminMapper;
        this.passwordEncoder = passwordEncoder;
        this.sysRoleMapper = sysRoleMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException("BOOTSTRAP_ADMIN_PASSWORD must contain at least 12 characters");
        }
        Admin existing = adminMapper.findByUsername(username);
        if (existing != null) {
            ensureSuperAdminRole(existing.getId());
            return;
        }

        Admin admin = new Admin();
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRealName("系统管理员");
        adminMapper.insert(admin);
        ensureSuperAdminRole(admin.getId());
        log.info("Bootstrap administrator created: username={}", username);
    }

    private void ensureSuperAdminRole(Integer adminId) {
        SysRole role = sysRoleMapper.findByRoleKey("SUPER_ADMIN");
        if (role == null || role.getId() == null) {
            throw new IllegalStateException("SUPER_ADMIN role is missing after database migration");
        }
        boolean assigned = sysUserRoleMapper.findByUser("ADMIN", adminId).stream()
                .anyMatch(userRole -> role.getId().equals(userRole.getRoleId()));
        if (!assigned) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserType("ADMIN");
            userRole.setUserId(adminId);
            userRole.setRoleId(role.getId());
            sysUserRoleMapper.insert(userRole);
        }
    }
}
