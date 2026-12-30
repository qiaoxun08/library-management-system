package com.library.service.impl;

import com.library.entity.Reader;
import com.library.exception.BusinessException;
import com.library.mapper.ReaderMapper;
import com.library.service.RbacService;
import com.library.service.ReaderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ReaderServiceImpl implements ReaderService {

    @Autowired
    private ReaderMapper readerMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RbacService rbacService;

    @Override
    public List<Reader> getAllReaders() {
        return readerMapper.findAll();
    }

    @Override
    public Reader getReaderById(Integer id) {
        return readerMapper.findById(id);
    }

    @Override
    public Reader getReaderByReaderId(String readerId) {
        return readerMapper.findByReaderId(readerId);
    }

    @Override
    @Transactional
    public Reader addReader(Reader reader) {
        validateReaderId(reader.getReaderId());
        validatePassword(reader.getPassword());
        reader.setPassword(passwordEncoder.encode(reader.getPassword()));
        readerMapper.insert(reader);
        rbacService.assignRoleIfMissing("READER", reader.getId(), "READER");
        return reader;
    }

    @Override
    public Reader updateReader(Reader reader) {
        // Encode password if it's being updated
        if (reader.getPassword() != null && !reader.getPassword().isEmpty()) {
            validatePassword(reader.getPassword());
            reader.setPassword(passwordEncoder.encode(reader.getPassword()));
        } else {
            reader.setPassword(null);
        }
        readerMapper.update(reader);
        return reader;
    }

    @Override
    public void deleteReader(Integer id) {
        readerMapper.delete(id);
    }

    @Override
    public void payFine(Integer id) {
        Reader reader = readerMapper.findById(id);
        if (reader == null) {
            throw new BusinessException("读者不存在");
        }
        // 使用原子操作清除罚款，避免并发竞态
        if (reader.getFineAmount() != null && reader.getFineAmount().compareTo(BigDecimal.ZERO) > 0) {
            readerMapper.decrementFineAmount(id, reader.getFineAmount());
        }
    }

    @Override
    public void changePassword(String readerId, String oldPassword, String newPassword) {
        Reader reader = readerMapper.findByReaderId(readerId);
        if (reader == null) {
            throw new BusinessException("读者不存在");
        }
        if (!passwordEncoder.matches(oldPassword, reader.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        validatePassword(newPassword);
        readerMapper.updatePassword(reader.getId(), passwordEncoder.encode(newPassword));
    }

    @Override
    public void resetPassword(String readerId, String newPassword) {
        Reader reader = readerMapper.findByReaderId(readerId);
        if (reader == null) {
            throw new BusinessException("读者不存在");
        }
        validatePassword(newPassword);
        readerMapper.updatePassword(reader.getId(), passwordEncoder.encode(newPassword));
    }

    @Override
    public Reader updateProfile(String readerId, Reader profileData) {
        Reader existing = readerMapper.findByReaderId(readerId);
        if (existing == null) {
            throw new BusinessException("读者不存在");
        }
        // 白名单：只允许读者自行修改基本资料字段
        if (profileData.getRealName() != null) existing.setRealName(profileData.getRealName());
        if (profileData.getGender() != null) existing.setGender(profileData.getGender());
        if (profileData.getPhone() != null) existing.setPhone(profileData.getPhone());
        if (profileData.getEmail() != null) existing.setEmail(profileData.getEmail());
        if (profileData.getDepartment() != null) existing.setDepartment(profileData.getDepartment());
        if (profileData.getLanguage() != null) existing.setLanguage(profileData.getLanguage());
        // 不允许修改: status, maxBorrowCount, fineAmount, currentBorrowCount, password, readerId
        readerMapper.updateProfileFields(existing.getId(), existing.getRealName(), existing.getGender(),
                existing.getPhone(), existing.getEmail(), existing.getDepartment(), existing.getLanguage());
        return existing;
    }

    private void validateReaderId(String readerId) {
        if (readerId == null || !readerId.matches("\\d{8}")) {
            throw new BusinessException("学号格式无效，需为8位数字");
        }
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 72
                || !password.matches(".*[A-Za-z].*") || !password.matches(".*\\d.*")) {
            throw new BusinessException("密码需为8-72位且同时包含字母和数字");
        }
    }
}
