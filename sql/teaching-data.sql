USE library_demo;
SET NAMES utf8mb4;

-- 可选教学演示数据：3 个账号、8 本图书和 2 条在借记录（其中 1 条逾期）。
-- 运行前先设置 @demo_password；如需馆员账号，再设置 @demo_admin_password。
SET @demo_salt = LEFT(REPLACE(UUID(), '-', ''), 16);
INSERT INTO t_user (id, username, password, real_name, role)
VALUES (1, 'demo_reader', CONCAT(@demo_salt, '$', SHA2(CONCAT(@demo_salt, @demo_password), 256)), '教学读者', 'READER');
SET @demo_salt = LEFT(REPLACE(UUID(), '-', ''), 16);
INSERT INTO t_user (id, username, password, real_name, role)
SELECT 2, 'demo_librarian', CONCAT(@demo_salt, '$', SHA2(CONCAT(@demo_salt, @demo_admin_password), 256)), '教学馆员', 'ADMIN'
WHERE @demo_admin_password IS NOT NULL AND CHAR_LENGTH(@demo_admin_password) > 0;
SET @demo_salt = LEFT(REPLACE(UUID(), '-', ''), 16);
INSERT INTO t_user (id, username, password, real_name, role)
VALUES (3, 'demo_reader2', CONCAT(@demo_salt, '$', SHA2(CONCAT(@demo_salt, @demo_password), 256)), '教学读者二', 'READER');
SET @demo_password = NULL;
SET @demo_admin_password = NULL;
SET @demo_salt = NULL;

INSERT INTO t_category (id, name, sort) VALUES
    (1, '计算机', 10),
    (2, '工程', 20),
    (3, '文学', 30),
    (4, '外语', 40),
    (5, '数学', 50);

INSERT INTO t_book (id, isbn, title, author, publisher, category_id, price, total, stock, shelf_no, summary) VALUES
    (1, 'DEMO-BOOK-01', '图算法学习笔记', '教学示例', '课设工坊出版社', 1, 30.00, 3, 3, 'A-01', '图遍历、最短路与最小生成树的教学示例。'),
    (2, 'DEMO-BOOK-02', '工程制图入门', '教学示例', '课设工坊出版社', 2, 25.00, 2, 2, 'B-02', '投影、剖视与零件图的基础练习。'),
    (3, 'DEMO-BOOK-03', 'Java Web 项目实战', '教学示例', '课设工坊出版社', 1, 59.00, 2, 2, 'A-02', '从 Servlet 到 Spring Boot 的课程项目参考。'),
    (4, 'DEMO-BOOK-04', '数据库系统概论', '教学示例', '课设工坊出版社', 1, 45.00, 1, 0, 'A-03', '关系模型、SQL 与事务的入门教材。'),
    (5, 'DEMO-BOOK-05', '静园夜读', '教学示例', '课设工坊出版社', 3, 32.00, 2, 2, 'C-01', '一本用于演示借阅与逾期罚款的散文集。'),
    (6, 'DEMO-BOOK-06', '大学英语读写', '教学示例', '课设工坊出版社', 4, 28.00, 2, 2, 'D-01', '课文、词汇与写作练习。'),
    (7, 'DEMO-BOOK-07', '高等数学讲义', '教学示例', '课设工坊出版社', 5, 36.00, 3, 3, 'E-01', '极限、导数与积分的课堂讲义。'),
    (8, 'DEMO-BOOK-08', '馆藏珍本图录', '教学示例', '课设工坊出版社', 3, 88.00, 1, 1, 'C-02', '用于练习分类检索和馆藏信息维护。');

-- demo_reader 有一条逾期 10 天的借阅：归还时应产生 10 × 0.5 = 5.00 元罚款。
-- demo_reader2 借走了唯一一本《数据库系统概论》，因此 demo_reader 看到的是零库存。
INSERT INTO t_borrow (id, user_id, book_id, borrow_time, due_time, status) VALUES
    (1, 1, 5, DATE_SUB(NOW(), INTERVAL 40 DAY), DATE_SUB(CURDATE(), INTERVAL 10 DAY), 1),
    (2, 3, 4, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 25 DAY), 1);
UPDATE t_book SET stock = stock - 1 WHERE id = 5;
