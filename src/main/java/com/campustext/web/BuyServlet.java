package com.campustext.web;

import com.campustext.entity.User;
import com.campustext.service.BusinessException;
import com.campustext.service.OrderService;
import com.campustext.service.TextbookService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(urlPatterns = {"/buy"})
public class BuyServlet extends HttpServlet {

    private final OrderService orderService = new OrderService();
    private final TextbookService textbookService = new TextbookService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        long bookId;
        try {
            bookId = Long.parseLong(req.getParameter("bookId"));
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/books");
            return;
        }
        try {
            long orderId = orderService.createOrder(bookId, user.getId());
            resp.sendRedirect(req.getContextPath() + "/orders?created=" + orderId);
        } catch (BusinessException e) {
            try {
                req.setAttribute("book", textbookService.detail(bookId));
            } catch (Exception ignored) {
            }
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/book-detail.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
