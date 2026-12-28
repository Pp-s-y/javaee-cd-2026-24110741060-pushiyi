package com.campustext.dao;

import com.campustext.entity.User;
import com.campustext.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDao {

    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, nickname, phone FROM tb_user WHERE username = ?";
        Connection cn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            cn = DBUtil.getConnection();
            ps = cn.prepareStatement(sql);
            ps.setString(1, username);
            rs = ps.executeQuery();
            if (!rs.next()) {
                return null;
            }
            User u = new User();
            u.setId(rs.getLong("id"));
            u.setUsername(rs.getString("username"));
            u.setNickname(rs.getString("nickname"));
            u.setPhone(rs.getString("phone"));
            return u;
        } finally {
            DBUtil.close(rs, ps, cn);
        }
    }

    /** 登录校验：口令先与库中值比较，比较逻辑留在 Service 之外的 DAO 只负责查询。 */
    public String findPassword(long id) throws SQLException {
        String sql = "SELECT password FROM tb_user WHERE id = ?";
        Connection cn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            cn = DBUtil.getConnection();
            ps = cn.prepareStatement(sql);
            ps.setLong(1, id);
            rs = ps.executeQuery();
            return rs.next() ? rs.getString(1) : null;
        } finally {
            DBUtil.close(rs, ps, cn);
        }
    }
}
