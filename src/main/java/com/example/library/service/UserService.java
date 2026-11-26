package com.example.library.service;

import com.example.library.common.BusinessException;
import com.example.library.entity.User;
import com.example.library.mapper.UserMapper;
import com.example.library.util.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 账号相关业务：登录校验、读者账号维护。
 */
@Service
public class UserService {

    /** 新建读者账号时的初始口令 */
    public static final String DEFAULT_PASSWORD = "123456";

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public User login(String username, String rawPassword) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(rawPassword)) {
            throw new BusinessException("请输入账号和密码");
        }
        User user = userMapper.selectByUsername(username.trim());
        if (user == null || !PasswordUtil.matches(rawPassword, user.getPassword())) {
            throw new BusinessException("账号或密码不正确，请重新输入");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("该账号已被停用，请联系管理员");
        }
        user.setPassword(null);
        return user;
    }

    public User getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("账号不存在");
        }
        return user;
    }

    public List<User> listReaders(String keyword) {
        return userMapper.selectReaders(keyword);
    }

    public List<User> listAllReaders() {
        return userMapper.selectAllReaders();
    }

    @Transactional
    public void createReader(String username, String realName, String phone, String email) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(realName)) {
            throw new BusinessException("账号和姓名不能为空");
        }
        if (!username.matches("[A-Za-z0-9_]{4,20}")) {
            throw new BusinessException("账号需为4至20位字母、数字或下划线");
        }
        if (userMapper.countByUsername(username) > 0) {
            throw new BusinessException("账号 " + username + " 已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setRealName(realName.trim());
        user.setRole("READER");
        user.setPhone(phone);
        user.setEmail(email);
        user.setStatus(1);
        user.setPassword(PasswordUtil.encode(DEFAULT_PASSWORD));
        userMapper.insert(user);
    }

    @Transactional
    public void changeStatus(Long id, Integer status) {
        User user = getById(id);
        if (user.isAdmin()) {
            throw new BusinessException("管理员账号不允许在此处操作");
        }
        userMapper.updateStatus(id, status);
    }

    @Transactional
    public void resetPassword(Long id) {
        User user = getById(id);
        userMapper.updatePassword(id, PasswordUtil.encode(DEFAULT_PASSWORD));
    }
}
