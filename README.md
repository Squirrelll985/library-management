# 图书管理系统

Spring Boot、MyBatis 和 Thymeleaf 的 Java Web 课设样例。使用 JDK 17、Maven 3.9 和 MySQL 8，默认数据库为 library_demo。在项目根目录打开 MySQL 客户端。

## 运行

~~~powershell
mysql --default-character-set=utf8mb4 -u root -p
~~~

在 MySQL 提示符下执行以下命令。

~~~sql
SOURCE sql/schema.sql
SET @demo_password = '请换成自己为本次实验设置的密码';
SOURCE sql/teaching-data.sql
~~~

如需体验馆员端，在执行最后一行前另外设置 `@demo_admin_password`，用不同的实验密码为 `demo_librarian` 开通教学账号。

回到 PowerShell，设置连接本地 MySQL 的凭据并启动应用。

~~~powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = Read-Host "MySQL 用户密码" -MaskInput
mvn spring-boot:run
~~~

打开 http://127.0.0.1:8080/ 。可通过 APP_PORT 更改端口，通过 DB_HOST、DB_PORT、DB_NAME 更改数据库地址和名称。使用 demo_reader 和你设置的教学密码登录，借阅并归还一本图书，核对可借数量。

控制器和自定义业务逻辑位于 src/main/java/，MyBatis SQL 位于 src/main/resources/mapper/，页面模板位于 src/main/resources/templates/。
