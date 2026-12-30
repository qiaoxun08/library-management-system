package com.library.service.impl;

import com.library.entity.Admin;
import com.library.entity.Librarian;
import com.library.mapper.AdminMapper;
import com.library.mapper.LibrarianMapper;
import com.library.exception.BusinessException;
import com.library.service.AdminService;
import com.library.service.RbacService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private LibrarianMapper librarianMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RbacService rbacService;

    @Override
    public List<Admin> getAllAdmins() {
        return adminMapper.findAll();
    }

    @Override
    @Transactional
    public Admin addAdmin(Admin admin) {
        validatePassword(admin.getPassword());
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        admin.setStatus(1);
        adminMapper.insert(admin);
        rbacService.assignRoleIfMissing("ADMIN", admin.getId(), "SUPER_ADMIN");
        return admin;
    }

    @Override
    public Admin updateAdmin(Admin admin) {
        if (admin.getPassword() != null && !admin.getPassword().isEmpty()) {
            validatePassword(admin.getPassword());
            admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        } else {
            admin.setPassword(null);
        }
        adminMapper.update(admin);
        return admin;
    }

    @Override
    public void deleteAdmin(Integer id) {
        adminMapper.delete(id);
    }

    @Override
    public List<Librarian> getAllLibrarians() {
        return librarianMapper.findAll();
    }

    @Override
    @Transactional
    public Librarian addLibrarian(Librarian librarian) {
        validatePassword(librarian.getPassword());
        librarian.setPassword(passwordEncoder.encode(librarian.getPassword()));
        if (librarian.getStatus() == null) librarian.setStatus(1);
        librarianMapper.insert(librarian);
        rbacService.assignRoleIfMissing("LIBRARIAN", librarian.getId(), "LIBRARIAN");
        return librarian;
    }

    @Override
    public Librarian updateLibrarian(Librarian librarian) {
        if (librarian.getPassword() != null && !librarian.getPassword().isEmpty()) {
            validatePassword(librarian.getPassword());
            librarian.setPassword(passwordEncoder.encode(librarian.getPassword()));
        } else {
            librarian.setPassword(null);
        }
        librarianMapper.update(librarian);
        return librarian;
    }

    @Override
    public void deleteLibrarian(Integer id) {
        librarianMapper.delete(id);
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 72
                || !password.matches(".*[A-Za-z].*") || !password.matches(".*\\d.*")) {
            throw new BusinessException("密码需为8-72位且同时包含字母和数字");
        }
    }
}
