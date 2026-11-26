CREATE DATABASE library_demo DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE library_demo;

CREATE TABLE t_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(32)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT '密码（盐+哈希）',
    real_name   VARCHAR(32)  NOT NULL COMMENT '真实姓名',
    role        VARCHAR(16)  NOT NULL DEFAULT 'READER' COMMENT '角色：ADMIN/READER',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    email       VARCHAR(64)  DEFAULT NULL COMMENT '电子邮箱',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1正常 0停用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE t_category (
    id     BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    name   VARCHAR(32) NOT NULL COMMENT '分类名称',
    sort   INT         NOT NULL DEFAULT 0 COMMENT '排序号',
    remark VARCHAR(200) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书分类表';

CREATE TABLE t_book (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    isbn        VARCHAR(20)  NOT NULL COMMENT 'ISBN 编号',
    title       VARCHAR(100) NOT NULL COMMENT '书名',
    author      VARCHAR(60)  NOT NULL COMMENT '作者',
    publisher   VARCHAR(60)  DEFAULT NULL COMMENT '出版社',
    category_id BIGINT       NOT NULL COMMENT '分类ID',
    price       DECIMAL(8,2) NOT NULL DEFAULT 0.00 COMMENT '定价',
    total       INT          NOT NULL DEFAULT 0 COMMENT '馆藏总数',
    stock       INT          NOT NULL DEFAULT 0 COMMENT '可借数量',
    shelf_no    VARCHAR(20)  DEFAULT NULL COMMENT '书架位置',
    summary     VARCHAR(500) DEFAULT NULL COMMENT '内容简介',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1上架 0下架',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_isbn (isbn),
    KEY idx_category (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';

CREATE TABLE t_borrow (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT      NOT NULL COMMENT '借阅人ID',
    book_id     BIGINT      NOT NULL COMMENT '图书ID',
    borrow_time DATETIME    NOT NULL COMMENT '借出时间',
    due_time    DATE        NOT NULL COMMENT '应还日期',
    return_time DATETIME    DEFAULT NULL COMMENT '归还时间',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：1借阅中 2已归还',
    fine        DECIMAL(8,2) NOT NULL DEFAULT 0.00 COMMENT '逾期罚款',
    PRIMARY KEY (id),
    KEY idx_user (user_id),
    KEY idx_book (book_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借阅记录表';
