package com.campustext.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 只保留取连接与关闭资源的逻辑，不再出现任何口令字符串。
 * 取值优先级：环境变量 > JVM 参数 > 配置文件 > 代码默认值（见 AppConfig）。
 */
public final class DBUtil {

    private static final String URL = AppConfig.get("db.url", "");
    private static final String USER = AppConfig.get("db.user", "");
    private static final String PASSWORD = AppConfig.get("db.password", "");

    static {
        if (URL.isEmpty() || USER.isEmpty()) {
            throw new ExceptionInInitializerError("数据库配置缺失，请检查 db.properties 或环境变量 DB_URL / DB_USER");
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("驱动类找不到：" + e.getMessage());
        }
    }

    private DBUtil() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void close(ResultSet rs, Statement st, Connection cn) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException ignored) {
            }
        }
        if (st != null) {
            try {
                st.close();
            } catch (SQLException ignored) {
            }
        }
        if (cn != null) {
            try {
                cn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    public static void close(Statement st, Connection cn) {
        close(null, st, cn);
    }
}
