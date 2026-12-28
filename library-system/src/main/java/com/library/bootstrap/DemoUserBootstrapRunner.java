package com.library.bootstrap;

import com.library.entity.Librarian;
import com.library.entity.Reader;
import com.library.entity.SysRole;
import com.library.entity.SysUserRole;
import com.library.mapper.LibrarianMapper;
import com.library.mapper.ReaderMapper;
import com.library.mapper.SysRoleMapper;
import com.library.mapper.SysUserRoleMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * Creates synthetic local demo users only when explicitly enabled.
 */
@Component
@Order(100)
public class DemoUserBootstrapRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoUserBootstrapRunner.class);
    private static final int MIN_PASSWORD_LENGTH = 12;

    private final LibrarianMapper librarianMapper;
    private final ReaderMapper readerMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${demo.enabled:false}")
    private boolean enabled;

    @Value("${demo.librarian.username:librarian}")
    private String librarianUsername;

    @Value("${demo.reader.id:20260001}")
    private String readerId;

    @Value("${demo.password:}")
    private String password;

    public DemoUserBootstrapRunner(LibrarianMapper librarianMapper,
                                   ReaderMapper readerMapper,
                                   SysRoleMapper sysRoleMapper,
                                   SysUserRoleMapper sysUserRoleMapper,
                                   PasswordEncoder passwordEncoder) {
        this.librarianMapper = librarianMapper;
        this.readerMapper = readerMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!enabled) {
            return;
        }
        if (!StringUtils.hasText(password) || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException("DEMO_USER_PASSWORD must contain at least 12 characters when DEMO_MODE=true");
        }

        Librarian librarian = librarianMapper.findByUsername(librarianUsername);
        if (librarian == null) {
            librarian = new Librarian();
            librarian.setUsername(librarianUsername);
            librarian.setPassword(passwordEncoder.encode(password));
            librarian.setRealName("Demo Librarian");
            librarian.setStatus(1);
            librarianMapper.insert(librarian);
            librarian = librarianMapper.findByUsername(librarianUsername);
        }
        if (librarian != null && librarian.getId() != null) {
            ensureRole("LIBRARIAN", librarian.getId(), "LIBRARIAN");
        }

        Reader reader = readerMapper.findByReaderId(readerId);
        if (reader == null) {
            reader = new Reader();
            reader.setReaderId(readerId);
            reader.setPassword(passwordEncoder.encode(password));
            reader.setRealName("Demo Reader");
            reader.setGender(1);
            reader.setDepartment("Computer Science");
            reader.setMaxBorrowCount(8);
            reader.setCurrentBorrowCount(0);
            reader.setFineAmount(BigDecimal.ZERO);
            reader.setStatus(1);
            readerMapper.insert(reader);
            reader = readerMapper.findByReaderId(readerId);
        }
        if (reader != null && reader.getId() != null) {
            ensureRole("READER", reader.getId(), "READER");
        }

        log.info("Synthetic demo users are ready: librarian={}, reader={}", librarianUsername, readerId);
    }

    private void ensureRole(String userType, Integer userId, String roleKey) {
        SysRole role = sysRoleMapper.findByRoleKey(roleKey);
        if (role == null || role.getId() == null) {
            throw new IllegalStateException(roleKey + " role is missing after database migration");
        }
        List<SysUserRole> roles = sysUserRoleMapper.findByUser(userType, userId);
        boolean assigned = roles.stream().anyMatch(userRole -> role.getId().equals(userRole.getRoleId()));
        if (!assigned) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserType(userType);
            userRole.setUserId(userId);
            userRole.setRoleId(role.getId());
            sysUserRoleMapper.insert(userRole);
        }
    }
}
