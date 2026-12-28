package com.campustext.web;

import com.campustext.util.DBUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;

/** 部署加固用的健康检查：应用在、数据库也在才返回 UP。 */
@WebServlet(urlPatterns = {"/health"})
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Connection cn = null;
        try {
            cn = DBUtil.getConnection();
            resp.setStatus(200);
            resp.getWriter().print("{\"status\":\"UP\",\"db\":\"UP\",\"app\":\"campus-textbook\"}");
        } catch (Exception e) {
            resp.setStatus(503);
            resp.getWriter().print("{\"status\":\"DOWN\",\"db\":\"DOWN\",\"reason\":\"" + e.getClass().getSimpleName() + "\"}");
        } finally {
            DBUtil.close(null, cn);
        }
    }
}
