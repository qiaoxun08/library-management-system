package com.library.bootstrap;

import com.library.entity.Admin;
import com.library.entity.SysRole;
import com.library.mapper.AdminMapper;
import com.library.mapper.SysRoleMapper;
import com.library.mapper.SysUserRoleMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AdminBootstrapRunner 单元测试")
class AdminBootstrapRunnerTest {

    @Mock
    private AdminMapper adminMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private SysRoleMapper sysRoleMapper;

    @Mock
    private SysUserRoleMapper sysUserRoleMapper;

    @InjectMocks
    private AdminBootstrapRunner runner;

    @Test
    @DisplayName("环境变量完整时创建首个管理员")
    void createsBootstrapAdmin() {
        ReflectionTestUtils.setField(runner, "username", "admin");
        ReflectionTestUtils.setField(runner, "password", "long-bootstrap-password");
        when(adminMapper.findByUsername("admin")).thenReturn(null);
        when(passwordEncoder.encode("long-bootstrap-password")).thenReturn("encoded");
        org.mockito.Mockito.doAnswer(invocation -> {
            Admin admin = invocation.getArgument(0);
            admin.setId(1);
            return 1;
        }).when(adminMapper).insert(org.mockito.ArgumentMatchers.any(Admin.class));
        SysRole role = new SysRole();
        role.setId(7);
        role.setRoleKey("SUPER_ADMIN");
        when(sysRoleMapper.findByRoleKey("SUPER_ADMIN")).thenReturn(role);
        when(sysUserRoleMapper.findByUser("ADMIN", 1)).thenReturn(Collections.emptyList());

        runner.run(null);

        ArgumentCaptor<Admin> captor = ArgumentCaptor.forClass(Admin.class);
        verify(adminMapper).insert(captor.capture());
        assertEquals("admin", captor.getValue().getUsername());
        assertEquals("encoded", captor.getValue().getPassword());
        verify(sysUserRoleMapper).insert(org.mockito.ArgumentMatchers.argThat(userRole ->
                "ADMIN".equals(userRole.getUserType())
                        && Integer.valueOf(1).equals(userRole.getUserId())
                        && Integer.valueOf(7).equals(userRole.getRoleId())));
    }

    @Test
    @DisplayName("弱密码禁止启动")
    void rejectsWeakBootstrapPassword() {
        ReflectionTestUtils.setField(runner, "username", "admin");
        ReflectionTestUtils.setField(runner, "password", "short");

        assertThrows(IllegalStateException.class, () -> runner.run(null));
        verify(adminMapper, never()).insert(org.mockito.ArgumentMatchers.any());
    }
}
