package com.campustext.service;

import com.campustext.dao.OrderDao;
import com.campustext.dao.TextbookDao;
import com.campustext.entity.Order;
import com.campustext.entity.Textbook;
import com.campustext.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class OrderService {

    private final OrderDao orderDao = new OrderDao();
    private final TextbookDao textbookDao = new TextbookDao();

    /** 订单状态常量（与 tb_order.status 一致，避免魔法数字） */
    public static final int ORDER_STATUS_PENDING = 0;   // 待收货
    public static final int ORDER_STATUS_COMPLETED = 1; // 已完成
    public static final int ORDER_STATUS_CANCELLED = 2; // 已取消

    /** 教材状态常量（与 tb_textbook.status 一致） */
    public static final int BOOK_STATUS_ON_SALE = 0;    // 在售
    public static final int BOOK_STATUS_RESERVED = 1;   // 已预订
    public static final int BOOK_STATUS_SOLD = 2;       // 已售出

    /**
     * 下单：一个事务里锁教材、校验三条业务规则、写订单、改教材状态。
     * R1 不能买自己发布的；R2 只能在售；R3 一本书只允许一个有效订单（库层 uk_book 兜底）。
     */
    public long createOrder(long bookId, long buyerId) throws SQLException {
        Connection cn = null;
        try {
            cn = DBUtil.getConnection();
            cn.setAutoCommit(false);   // 显式开启事务
            try {
                Textbook book = textbookDao.findByIdForUpdate(cn, bookId); // 行锁，防止并发抢单
                if (book == null) {
                    throw new BusinessException("教材不存在或已下架");
                }
                if (book.getStatus() != BOOK_STATUS_ON_SALE) {
                    throw new BusinessException("该教材当前不可下单（" + book.getStatusText() + "）");
                }
                if (book.getSellerId() == buyerId) {
                    throw new BusinessException("不能购买自己发布的教材");
                }
                long orderId = orderDao.insert(cn, bookId, buyerId, book.getPrice());
                textbookDao.updateStatus(cn, bookId, BOOK_STATUS_RESERVED);   // 在售 → 已预订
                cn.commit();
                return orderId;
            } catch (RuntimeException | SQLException e) {
                cn.rollback();   // 任何失败都回滚，状态不变
                throw e;
            } finally {
                cn.setAutoCommit(true);
            }
        } finally {
            DBUtil.close(null, cn);
        }
    }

    /** 确认收货：只有买家本人、且订单仍是待收货时才能完成，完成后教材转为已售出。 */
    public void confirm(long orderId, long buyerId) throws SQLException {
        Connection cn = null;
        try {
            cn = DBUtil.getConnection();
            cn.setAutoCommit(false);
            try {
                Order order = orderDao.findByIdForUpdate(cn, orderId);
                if (order == null || order.getBuyerId() != buyerId) {
                    throw new BusinessException("订单不存在或无权操作");
                }
                if (order.getStatus() != ORDER_STATUS_PENDING) {
                    throw new BusinessException("订单状态不允许确认收货");
                }
                orderDao.finish(cn, orderId);
                textbookDao.updateStatus(cn, order.getBookId(), BOOK_STATUS_SOLD);
                cn.commit();
            } catch (RuntimeException | SQLException e) {
                cn.rollback();
                throw e;
            } finally {
                cn.setAutoCommit(true);
            }
        } finally {
            DBUtil.close(null, cn);
        }
    }

    public List<Order> listMine(long buyerId) throws SQLException {
        return orderDao.findByBuyer(buyerId);
    }
}
