package com.campustext.web;

import com.campustext.entity.Textbook;
import com.campustext.entity.User;
import com.campustext.service.BusinessException;
import com.campustext.service.TextbookService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

@WebServlet(urlPatterns = {"/book-add"})
public class BookAddServlet extends HttpServlet {

    private final TextbookService textbookService = new TextbookService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/book-add.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        Textbook b = new Textbook();
        b.setTitle(req.getParameter("title"));
        b.setAuthor(req.getParameter("author"));
        b.setPublisher(req.getParameter("publisher"));
        b.setEdition(req.getParameter("edition"));
        b.setCondition(req.getParameter("condition"));
        b.setDescription(req.getParameter("description"));
        String price = req.getParameter("price");
        try {
            b.setPrice(price == null || price.trim().isEmpty() ? null : new BigDecimal(price.trim()));
        } catch (NumberFormatException e) {
            req.setAttribute("error", "售价必须是数字");
            req.setAttribute("form", b);
            req.getRequestDispatcher("/WEB-INF/views/book-add.jsp").forward(req, resp);
            return;
        }
        try {
            long id = textbookService.add(b, user.getId());
            resp.sendRedirect(req.getContextPath() + "/books?added=" + id);
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("form", b);
            req.getRequestDispatcher("/WEB-INF/views/book-add.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
