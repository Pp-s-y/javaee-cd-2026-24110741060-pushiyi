package com.campustext.web;

import com.campustext.entity.User;
import com.campustext.service.BusinessException;
import com.campustext.service.OrderService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(urlPatterns = {"/order-confirm"})
public class OrderConfirmServlet extends HttpServlet {

    private final OrderService orderService = new OrderService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        long orderId;
        try {
            orderId = Long.parseLong(req.getParameter("orderId"));
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/orders");
            return;
        }
        try {
            orderService.confirm(orderId, user.getId());
            resp.sendRedirect(req.getContextPath() + "/orders?done=" + orderId);
        } catch (BusinessException e) {
            req.getSession().setAttribute("orderError", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/orders");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
