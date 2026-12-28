package com.campustext.dao;

import com.campustext.entity.Order;
import com.campustext.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {

    public long insert(Connection cn, long bookId, long buyerId, java.math.BigDecimal price) throws SQLException {
        String sql = "INSERT INTO tb_order (book_id, buyer_id, price, status) VALUES (?, ?, ?, 0)";
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, bookId);
            ps.setLong(2, buyerId);
            ps.setBigDecimal(3, price);
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getLong(1) : 0;
        } finally {
            DBUtil.close(rs, ps, null);
        }
    }

    public List<Order> findByBuyer(long buyerId) throws SQLException {
        String sql = "SELECT o.*, b.title AS book_title, u.nickname AS buyer_name FROM tb_order o "
                + "JOIN tb_textbook b ON o.book_id = b.id JOIN tb_user u ON o.buyer_id = u.id "
                + "WHERE o.buyer_id = ? ORDER BY o.created_at DESC, o.id DESC";
        Connection cn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Order> list = new ArrayList<>();
        try {
            cn = DBUtil.getConnection();
            ps = cn.prepareStatement(sql);
            ps.setLong(1, buyerId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Order o = new Order();
                o.setId(rs.getLong("id"));
                o.setBookId(rs.getLong("book_id"));
                o.setBookTitle(rs.getString("book_title"));
                o.setBuyerId(rs.getLong("buyer_id"));
                o.setBuyerName(rs.getString("buyer_name"));
                o.setPrice(rs.getBigDecimal("price"));
                o.setStatus(rs.getInt("status"));
                Timestamp ts = rs.getTimestamp("created_at");
                o.setCreatedAt(ts == null ? null : ts.toLocalDateTime());
                list.add(o);
            }
            return list;
        } finally {
            DBUtil.close(rs, ps, cn);
        }
    }

    public Order findByIdForUpdate(Connection cn, long orderId) throws SQLException {
        String sql = "SELECT * FROM tb_order WHERE id = ? FOR UPDATE";
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = cn.prepareStatement(sql);
            ps.setLong(1, orderId);
            rs = ps.executeQuery();
            if (!rs.next()) {
                return null;
            }
            Order o = new Order();
            o.setId(rs.getLong("id"));
            o.setBookId(rs.getLong("book_id"));
            o.setBuyerId(rs.getLong("buyer_id"));
            o.setStatus(rs.getInt("status"));
            return o;
        } finally {
            DBUtil.close(rs, ps, null);
        }
    }

    public void finish(Connection cn, long orderId) throws SQLException {
        String sql = "UPDATE tb_order SET status = 1, finished_at = NOW() WHERE id = ?";
        PreparedStatement ps = null;
        try {
            ps = cn.prepareStatement(sql);
            ps.setLong(1, orderId);
            ps.executeUpdate();
        } finally {
            DBUtil.close(ps, null);
        }
    }
}
