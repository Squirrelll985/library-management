# 图书管理系统

Spring Boot、MyBatis 和 Thymeleaf 的 Java Web 课设样例。使用 JDK 17、Maven 3.9 和 MySQL 8，默认数据库为 library_demo。完整的上手步骤、代码讲解、改造练习和验收清单见 [TEACHING.md](TEACHING.md)。

## 系统截图

**账号登录**

![账号登录](docs/screenshots/library-login.jpg)

**馆藏检索与零库存提示**

![馆藏检索与零库存提示](docs/screenshots/library-books.jpg)

**借阅记录与逾期罚款**

![借阅记录与逾期罚款](docs/screenshots/library-borrows.jpg)

## 运行

~~~powershell
mysql --default-character-set=utf8mb4 -u root -p
~~~

在 MySQL 提示符下执行以下命令。

~~~sql
SOURCE sql/schema.sql;
SET @demo_password = '请换成自己为本次实验设置的密码';
SET @demo_admin_password = '请换成另一个实验密码';
SOURCE sql/teaching-data.sql;
~~~

`teaching-data.sql` 会建立 3 个账号、8 本图书和 2 条借阅记录。`demo_librarian` 使用 `@demo_admin_password`，`demo_reader` 和 `demo_reader2` 使用 `@demo_password`。超过 30 天未还的记录会按每天 0.5 元计算罚款；演示数据只用于本地教学库。

回到 PowerShell，设置连接本地 MySQL 的凭据并启动应用。

~~~powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = Read-Host "MySQL 用户密码" -MaskInput
mvn spring-boot:run
~~~

打开 http://127.0.0.1:8080/ 。可通过 APP_PORT 更改端口，通过 DB_HOST、DB_PORT、DB_NAME 更改数据库地址和名称。使用 demo_reader 和你设置的教学密码登录，借阅并归还一本图书，核对可借数量。

控制器和自定义业务逻辑位于 src/main/java/，MyBatis SQL 位于 src/main/resources/mapper/，页面模板位于 src/main/resources/templates/。
