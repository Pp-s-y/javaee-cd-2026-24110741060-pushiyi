package com.campustext.dao;

import com.campustext.entity.Textbook;
import com.campustext.util.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** 教材表的数据访问：只拼 SQL、设参数、映射结果集、关闭资源，不含业务判断。 */
public class TextbookDao {

    private static final String BASE =
            "SELECT t.*, u.nickname AS seller_name FROM tb_textbook t JOIN tb_user u ON t.seller_id = u.id ";

    private Textbook map(ResultSet rs) throws SQLException {
        Textbook b = new Textbook();
        b.setId(rs.getLong("id"));
        b.setTitle(rs.getString("title"));
        b.setAuthor(rs.getString("author"));
        b.setPublisher(rs.getString("publisher"));
        b.setEdition(rs.getString("edition"));
        b.setPrice(rs.getBigDecimal("price"));
        b.setCondition(rs.getString("condition_level"));
        b.setDescription(rs.getString("description"));
        b.setSellerId(rs.getLong("seller_id"));
        b.setSellerName(rs.getString("seller_name"));
        b.setStatus(rs.getInt("status"));
        Timestamp ts = rs.getTimestamp("created_at");
        b.setCreatedAt(ts == null ? null : ts.toLocalDateTime());
        return b;
    }

    public List<Textbook> findAll(String keyword, int offset, int limit) throws SQLException {
        String sql = BASE + "WHERE (? = '' OR t.title LIKE ? OR t.author LIKE ?) ORDER BY t.created_at DESC, t.id DESC LIMIT ?, ?";
        Connection cn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Textbook> list = new ArrayList<>();
        try {
            cn = DBUtil.getConnection();
            ps = cn.prepareStatement(sql);
            ps.setString(1, keyword);
            ps.setString(2, "%" + keyword + "%");
            ps.setString(3, "%" + keyword + "%");
            ps.setInt(4, offset);
            ps.setInt(5, limit);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } finally {
            DBUtil.close(rs, ps, cn);
        }
    }

    public int count(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM tb_textbook t WHERE (? = '' OR t.title LIKE ? OR t.author LIKE ?)";
        Connection cn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            cn = DBUtil.getConnection();
            ps = cn.prepareStatement(sql);
            ps.setString(1, keyword);
            ps.setString(2, "%" + keyword + "%");
            ps.setString(3, "%" + keyword + "%");
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } finally {
            DBUtil.close(rs, ps, cn);
        }
    }

    public Textbook findById(long id) throws SQLException {
        String sql = BASE + "WHERE t.id = ?";
        Connection cn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            cn = DBUtil.getConnection();
            ps = cn.prepareStatement(sql);
            ps.setLong(1, id);
            rs = ps.executeQuery();
            return rs.next() ? map(rs) : null;
        } finally {
            DBUtil.close(rs, ps, cn);
        }
    }

    /** 事务内使用：加行锁读取，防止两个买家同时把同一本书下单。 */
    public Textbook findByIdForUpdate(Connection cn, long id) throws SQLException {
        String sql = "SELECT * FROM tb_textbook WHERE id = ? FOR UPDATE";
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = cn.prepareStatement(sql);
            ps.setLong(1, id);
            rs = ps.executeQuery();
            if (!rs.next()) {
                return null;
            }
            Textbook b = new Textbook();
            b.setId(rs.getLong("id"));
            b.setTitle(rs.getString("title"));
            b.setPrice(rs.getBigDecimal("price"));
            b.setSellerId(rs.getLong("seller_id"));
            b.setStatus(rs.getInt("status"));
            return b;
        } finally {
            DBUtil.close(rs, ps, null);
        }
    }

    public long insert(Textbook b) throws SQLException {
        String sql = "INSERT INTO tb_textbook (title, author, publisher, edition, price, condition_level, description, seller_id, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0)";
        Connection cn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            cn = DBUtil.getConnection();
            ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, b.getTitle());
            ps.setString(2, b.getAuthor());
            ps.setString(3, b.getPublisher());
            ps.setString(4, b.getEdition());
            ps.setBigDecimal(5, b.getPrice() == null ? BigDecimal.ZERO : b.getPrice());
            ps.setString(6, b.getCondition());
            ps.setString(7, b.getDescription());
            ps.setLong(8, b.getSellerId());
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getLong(1) : 0;
        } finally {
            DBUtil.close(rs, ps, cn);
        }
    }

    public void updateStatus(Connection cn, long id, int status) throws SQLException {
        String sql = "UPDATE tb_textbook SET status = ? WHERE id = ?";
        PreparedStatement ps = null;
        try {
            ps = cn.prepareStatement(sql);
            ps.setInt(1, status);
            ps.setLong(2, id);
            ps.executeUpdate();
        } finally {
            DBUtil.close(ps, null);
        }
    }
}

