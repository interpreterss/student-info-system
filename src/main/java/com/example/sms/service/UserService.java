package com.example.sms.service;

import com.example.sms.common.BusinessException;
import com.example.sms.entity.User;
import com.example.sms.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public User login(String username, String password) {
        if (username == null || username.trim().length() == 0 || password == null || password.length() == 0) {
            throw new BusinessException("请输入账号和密码");
        }
        User user = userMapper.findByUsername(username.trim());
        if (user == null) {
            throw new BusinessException("账号不存在");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号已被停用，请联系管理员");
        }
        String md5 = DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
        if (!md5.equalsIgnoreCase(user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        user.setPassword(null);
        return user;
    }
}