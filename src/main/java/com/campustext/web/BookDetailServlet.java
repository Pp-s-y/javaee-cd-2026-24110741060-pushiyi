package com.campustext.web;

import com.campustext.entity.Textbook;
import com.campustext.service.BusinessException;
import com.campustext.service.TextbookService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(urlPatterns = {"/book"})
public class BookDetailServlet extends HttpServlet {

    private final TextbookService textbookService = new TextbookService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long id;
        try {
            id = Long.parseLong(req.getParameter("id"));
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/books");
            return;
        }
        try {
            Textbook book = textbookService.detail(id);
            req.setAttribute("book", book);
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/views/book-detail.jsp").forward(req, resp);
    }
}
