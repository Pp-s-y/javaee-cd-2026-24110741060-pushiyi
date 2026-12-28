-- 校园二手教材交易系统 CampusText 建库脚本
DROP DATABASE IF EXISTS campus_textbook;
CREATE DATABASE campus_textbook DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE campus_textbook;

CREATE TABLE tb_user (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    username    VARCHAR(32)  NOT NULL COMMENT '登录名',
    password    VARCHAR(64)  NOT NULL COMMENT '口令（实验用明文，生产应哈希）',
    nickname    VARCHAR(32)  NOT NULL COMMENT '昵称',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '联系方式',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE tb_textbook (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    title       VARCHAR(100) NOT NULL COMMENT '书名',
    author      VARCHAR(60)  NOT NULL COMMENT '作者',
    publisher   VARCHAR(60)  DEFAULT NULL COMMENT '出版社',
    edition     VARCHAR(30)  DEFAULT NULL COMMENT '版次',
    price       DECIMAL(8,2) NOT NULL COMMENT '售价',
    condition_level VARCHAR(20)  NOT NULL DEFAULT '九成新' COMMENT '成色',
    description VARCHAR(255) DEFAULT NULL COMMENT '卖家备注',
    seller_id   BIGINT UNSIGNED NOT NULL COMMENT '发布者',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '0 在售 1 已预订 2 已售出',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_seller (seller_id),
    KEY idx_title (title),
    KEY idx_status (status),
    CONSTRAINT fk_book_seller FOREIGN KEY (seller_id) REFERENCES tb_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教材表';

CREATE TABLE tb_order (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    book_id     BIGINT UNSIGNED NOT NULL COMMENT '教材',
    buyer_id    BIGINT UNSIGNED NOT NULL COMMENT '买家',
    price       DECIMAL(8,2)  NOT NULL COMMENT '成交价，下单时锁定',
    status      TINYINT       NOT NULL DEFAULT 0 COMMENT '0 待收货 1 已完成 2 已取消',
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    finished_at DATETIME      DEFAULT NULL,
    active_book_id BIGINT UNSIGNED GENERATED ALWAYS AS (CASE WHEN status IN (0,1) THEN book_id ELSE NULL END) STORED COMMENT '仅有效订单参与唯一约束',
    PRIMARY KEY (id),
    KEY idx_buyer (buyer_id),
    CONSTRAINT fk_order_book FOREIGN KEY (book_id) REFERENCES tb_textbook (id),
    CONSTRAINT fk_order_buyer FOREIGN KEY (buyer_id) REFERENCES tb_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教材订单';

-- R3：一本书只允许一个“有效订单”（status IN (0,1)）。
-- MySQL 8 不支持 PostgreSQL 风格的“部分唯一索引”（CREATE UNIQUE INDEX ... WHERE ...），
-- 故用生成列 active_book_id 实现：订单已取消(2)时该列为 NULL，MySQL 唯一索引允许多个 NULL，
-- 等效于“仅有效订单对 book_id 唯一”。
CREATE UNIQUE INDEX uk_book ON tb_order (active_book_id);

