package com.library.service.impl;

import com.library.entity.SysPermission;
import com.library.entity.SysRole;
import com.library.entity.Admin;
import com.library.entity.Librarian;
import com.library.entity.Reader;
import com.library.mapper.AdminMapper;
import com.library.mapper.LibrarianMapper;
import com.library.mapper.ReaderMapper;
import com.library.mapper.SysPermissionMapper;
import com.library.mapper.SysRoleMapper;
import com.library.mapper.SysUserRoleMapper;
import com.library.entity.SysUserRole;
import com.library.service.RbacService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * RBAC 权限服务实现
 */
@Service
public class RbacServiceImpl implements RbacService {

    private static final Logger log = LoggerFactory.getLogger(RbacServiceImpl.class);

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysPermissionMapper sysPermissionMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private LibrarianMapper librarianMapper;

    @Autowired
    private ReaderMapper readerMapper;

    @Override
    public List<SysRole> getUserRoles(String userType, Integer userId) {
        return sysRoleMapper.findRolesByUser(normalizeUserType(userType), userId);
    }

    private String normalizeUserType(String userType) {
        return userType == null ? "" : userType.trim().toUpperCase();
    }

    @Override
    public List<SysPermission> getUserPermissions(String userType, Integer userId) {
        return sysPermissionMapper.findPermissionsByUser(normalizeUserType(userType), userId);
    }

    @Override
    public Set<String> getUserPermKeys(String userType, Integer userId) {
        List<SysPermission> permissions = getUserPermissions(userType, userId);
        Set<String> permKeys = permissions.stream()
                .map(SysPermission::getPermKey)
                .collect(Collectors.toSet());
        log.debug("getUserPermKeys: userType={}, userId={}, permKeys={}", userType, userId, permKeys);
        return permKeys;
    }

    @Override
    public boolean hasPermission(String userType, Integer userId, String permKey) {
        Set<String> permKeys = getUserPermKeys(userType, userId);
        return permKeys.contains(permKey);
    }

    @Override
    public boolean hasRole(String userType, Integer userId, String roleKey) {
        List<SysRole> roles = getUserRoles(userType, userId);
        return roles.stream().anyMatch(r -> r.getRoleKey().equalsIgnoreCase(roleKey));
    }

    @Override
    @Transactional
    public void assignRoleIfMissing(String userType, Integer userId, String roleKey) {
        String normalizedType = normalizeUserType(userType);
        SysRole role = sysRoleMapper.findByRoleKey(roleKey);
        if (role == null || !Integer.valueOf(1).equals(role.getStatus())) {
            throw new IllegalStateException("Required role is missing or disabled: " + roleKey);
        }
        SysUserRole assignment = new SysUserRole();
        assignment.setUserType(normalizedType);
        assignment.setUserId(userId);
        assignment.setRoleId(role.getId());
        sysUserRoleMapper.insert(assignment);
    }

    @Override
    public boolean isUserActive(String userType, Integer userId, String username) {
        return switch (normalizeUserType(userType)) {
            case "ADMIN" -> {
                Admin admin = adminMapper.findByUsername(username);
                yield admin != null && admin.getId().equals(userId) && !Integer.valueOf(0).equals(admin.getStatus());
            }
            case "LIBRARIAN" -> {
                Librarian librarian = librarianMapper.findByUsername(username);
                yield librarian != null && librarian.getId().equals(userId) && !Integer.valueOf(0).equals(librarian.getStatus());
            }
            case "READER" -> {
                Reader reader = readerMapper.findById(userId);
                yield reader != null && reader.getReaderId().equals(username) && !Integer.valueOf(0).equals(reader.getStatus());
            }
            default -> false;
        };
    }
}
