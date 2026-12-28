package com.campustext.service;

import com.campustext.dao.TextbookDao;
import com.campustext.entity.Textbook;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class TextbookService {

    public static final int PAGE_SIZE = 5;

    private final TextbookDao textbookDao = new TextbookDao();

    public List<Textbook> list(String keyword, int page) throws SQLException {
        String kw = keyword == null ? "" : keyword.trim();
        int p = Math.max(page, 1);
        return textbookDao.findAll(kw, (p - 1) * PAGE_SIZE, PAGE_SIZE);
    }

    public int count(String keyword) throws SQLException {
        return textbookDao.count(keyword == null ? "" : keyword.trim());
    }

    public int pageCount(String keyword) throws SQLException {
        int total = count(keyword);
        return Math.max((total + PAGE_SIZE - 1) / PAGE_SIZE, 1);
    }

    public Textbook detail(long id) throws SQLException {
        Textbook b = textbookDao.findById(id);
        if (b == null) {
            throw new BusinessException("教材不存在或已下架");
        }
        return b;
    }

    public long add(Textbook b, long sellerId) throws SQLException {
        if (b.getTitle() == null || b.getTitle().trim().isEmpty()) {
            throw new BusinessException("教材名称不能为空");
        }
        if (b.getAuthor() == null || b.getAuthor().trim().isEmpty()) {
            throw new BusinessException("作者不能为空");
        }
        if (b.getPrice() == null) {
            throw new BusinessException("教材信息不能为空");
        }
        if (b.getPrice().compareTo(new BigDecimal("0.01")) < 0 || b.getPrice().compareTo(new BigDecimal("9999.99")) > 0) {
            throw new BusinessException("售价超出合理范围（0—9999.99）");
        }
        b.setSellerId(sellerId);
        return textbookDao.insert(b);
    }
}
