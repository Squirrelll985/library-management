USE library_demo;
SET NAMES utf8mb4;

-- Set @demo_password before loading this file.
SET @demo_salt = LEFT(REPLACE(UUID(), '-', ''), 16);
INSERT INTO t_user (username, password, real_name, role)
VALUES ('demo_reader', CONCAT(@demo_salt, '$', SHA2(CONCAT(@demo_salt, @demo_password), 256)), '教学读者', 'READER');
SET @demo_salt = LEFT(REPLACE(UUID(), '-', ''), 16);
INSERT INTO t_user (username, password, real_name, role)
SELECT 'demo_librarian', CONCAT(@demo_salt, '$', SHA2(CONCAT(@demo_salt, @demo_admin_password), 256)), '教学馆员', 'ADMIN'
WHERE @demo_admin_password IS NOT NULL AND CHAR_LENGTH(@demo_admin_password) > 0;
SET @demo_password = NULL;
SET @demo_admin_password = NULL;
SET @demo_salt = NULL;
INSERT INTO t_category (id, name, sort) VALUES (1, '计算机', 10), (2, '工程', 20);
INSERT INTO t_book (isbn, title, author, category_id, price, total, stock) VALUES
('DEMO-BOOK-01', '图算法学习笔记', '教学示例', 1, 30.00, 3, 3),
('DEMO-BOOK-02', '工程制图入门', '教学示例', 2, 25.00, 2, 2);
