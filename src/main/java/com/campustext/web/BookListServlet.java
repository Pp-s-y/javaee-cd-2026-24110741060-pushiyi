package com.campustext.web;

import com.campustext.service.TextbookService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(urlPatterns = {"/books", "/"})
public class BookListServlet extends HttpServlet {

    private final TextbookService textbookService = new TextbookService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String keyword = req.getParameter("keyword");
        int page = 1;
        try {
            page = Integer.parseInt(req.getParameter("page"));
        } catch (Exception ignored) {
        }
        try {
            req.setAttribute("books", textbookService.list(keyword, page));
            req.setAttribute("total", textbookService.count(keyword));
            req.setAttribute("page", page);
            req.setAttribute("pageCount", textbookService.pageCount(keyword));
            req.setAttribute("keyword", keyword == null ? "" : keyword.trim());
            req.getRequestDispatcher("/WEB-INF/views/book-list.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
