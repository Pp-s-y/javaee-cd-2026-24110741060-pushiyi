package com.campustext.service;

import com.campustext.dao.UserDao;
import com.campustext.entity.User;

import java.sql.SQLException;

public class UserService {

    private final UserDao userDao = new UserDao();

    public User login(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new BusinessException("用户名和口令都不能为空");
        }
        User u = userDao.findByUsername(username.trim());
        if (u == null) {
            throw new BusinessException("用户不存在");
        }
        String dbPassword = userDao.findPassword(u.getId());
        if (!password.equals(dbPassword)) {
            throw new BusinessException("口令不正确");
        }
        return u;
    }
}
