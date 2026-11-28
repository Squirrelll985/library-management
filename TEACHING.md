# 教学案例：图书管理系统（入门）

这是一个可以独立运行、改造和验收的 Java Web 课设案例。适合刚学完 Java、正在做第一门数据库或 Java Web 课程设计的同学。建议投入 6–8 小时：先按第 2 节跑通，再按第 5 节完成改造，最后用第 7 节的清单自验。

- 技术栈：Spring Boot 3.2.5、MyBatis 3.0.3、Thymeleaf、MySQL 8
- 已验证环境：Windows 11、JDK 21 运行（源码目标 JDK 17）、Maven 3.9.11、MySQL 8.0.43
- 案例仓库根目录：本文件所在目录
- 默认端口：`8080`

> 本案例只使用虚构的图书、读者和借阅记录。数据库名 `library_demo` 专用于教学，不要连接到学院真实图书馆库。

## 1. 先看验收基线

跑通后，用 `demo_reader` / `Demo123!` 登录，应该看到：

| 检查点 | 预期现象 |
| --- | --- |
| 我的借阅 | 有一条《静园夜读》，状态为“逾期 10 天”，预计罚款 ￥5.00 |
| 图书检索输入“数据库” | 《数据库系统概论》显示“可借 0 册”/“已借完”，没有借阅按钮 |
| 归还《静园夜读》 | 提示还书成功，罚款 ￥5.00，可借数量从 1 变 2 |
| 重复归还同一条记录 | 提示“该借阅记录已归还，无需重复操作”，库存仍为 2 |
| 馆员账号 | 能看到借阅管理、图书管理、读者管理、分类管理 |

这四件事分别覆盖：查询、库存、逾期罚款、重复提交保护。改造前先完整做一遍，确认基线成立，否则后面的验收没有对照。

## 2. 第一次运行

### 2.1 准备软件

| 软件 | 版本 | 检查命令 |
| --- | --- | --- |
| JDK | 17（21 也可运行） | `java -version` |
| Maven | 3.9.x | `mvn -version` |
| MySQL | 8.0.x | `mysql --version` |

确认 `mvn -version` 输出的 Java version 是 17 或 21。若显示 1.8，先修改 `JAVA_HOME`，否则编译会报“release version 17 not supported”。

### 2.2 初始化数据库

在项目根目录打开 PowerShell，进入 MySQL 客户端：

```powershell
mysql --default-character-set=utf8mb4 -u root -p
```

在 `mysql>` 提示符下逐行执行（注意 `SOURCE` 后面是相对项目根目录的路径）：

```sql
SOURCE sql/schema.sql;
SET @demo_password = 'Demo123!';
SET @demo_admin_password = 'Admin123!';
SOURCE sql/teaching-data.sql;
```

预期结果：没有报错，最后一条 `UPDATE` 影响 1 行。可以顺手核对：

```sql
SELECT COUNT(*) FROM library_demo.t_book;       -- 8
SELECT COUNT(*) FROM library_demo.t_borrow;     -- 2
SELECT id, title, total, stock FROM library_demo.t_book WHERE id IN (4, 5);
-- id=4 数据库系统概论 total=1 stock=0
-- id=5 静园夜读       total=2 stock=1
```

演示账号：

| 账号 | 密码 | 角色 | 用途 |
| --- | --- | --- | --- |
| `demo_reader` | `Demo123!` | 读者 | 有 1 条逾期记录，验证还书和罚款 |
| `demo_reader2` | `Demo123!` | 读者 | 借走了唯一一本《数据库系统概论》 |
| `demo_librarian` | `Admin123!` | 馆员 | 验证后台借书、还书和馆藏管理 |

这些密码只用于本地教学。换一台机器或公开演示前，重新设置自己的密码并重新载入数据。

### 2.3 启动应用

在项目根目录打开一个新的 PowerShell 窗口：

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = Read-Host "MySQL 用户密码" -MaskInput
mvn spring-boot:run
```

看到 `Started LibraryApplication` 后打开 <http://127.0.0.1:8080/>。若 8080 被占用：

```powershell
$env:APP_PORT = "8081"
mvn spring-boot:run
```

数据库不在本机或端口不是 3306 时，再设置 `DB_HOST`、`DB_PORT`、`DB_NAME`。修改连接参数后要重启应用。

### 2.4 重新来一遍

数据被改乱时，回到 MySQL 客户端执行：

```sql
DROP DATABASE IF EXISTS library_demo;
SOURCE sql/schema.sql;
SET @demo_password = 'Demo123!';
SET @demo_admin_password = 'Admin123!';
SOURCE sql/teaching-data.sql;
```

应用不用重启，刷新页面即可。不要用 `DELETE FROM t_book` 代替重建，否则自增 ID 和借阅记录会对不上。

## 3. 代码地图

| 想看什么 | 从哪里开始 |
| --- | --- |
| 登录与角色拦截 | `AuthController`、`LoginInterceptor`、`UserService.login` |
| 图书检索与分页 | `PortalController.books`、`BookService.page`、`mapper/BookMapper.xml` |
| 借书主流程 | `PortalController.borrow` → `BorrowService.borrow` |
| 还书与罚款 | `PortalController.returnBook` → `BorrowService.returnBook` |
| 续借规则 | `BorrowService.renew`、`mapper/BorrowMapper.xml` 的 `renew` |
| 页面模板 | `src/main/resources/templates/reader/`、`templates/admin/` |
| 建表与演示数据 | `sql/schema.sql`、`sql/teaching-data.sql` |

数据库只有四张表：`t_user`、`t_category`、`t_book`、`t_borrow`。借阅表保存 `book_id`，图书表用 `stock` 保存可借数量，罚款在还书时写入 `fine`。

## 4. 跟一条真实链路：借一本书

按下面的顺序读代码，每一站都停下来回答一个问题。

1. **页面**：`reader/book-list.html` 的借阅按钮提交 `POST /reader/books/{id}/borrow`。为什么库存为 0 时按钮不渲染？
2. **控制器**：`PortalController.borrow` 从 Session 取当前读者，再调用 `BorrowService.borrow(user.getId(), id)`。控制器里为什么不做库存判断？
3. **业务层**：`BorrowService.borrow` 依次检查读者状态、图书状态、`stock <= 0`、同时借阅上限 5 册、是否重复借同一本。注意方法上的 `@Transactional`。
4. **库存**：`BookMapper.decreaseStock` 使用 `stock = stock - #{num} WHERE id = ? AND stock >= #{num}` 这样的条件更新（借 1 本时就是 `stock >= 1`）。思考：如果两个读者同时点借阅，为什么不能先 `SELECT stock` 再 `UPDATE`？
5. **记录**：`BorrowMapper.insert` 写入借阅记录，`due_time = 今天 + 30 天`。借阅记录和库存扣减在同一个事务里，任一步失败都会回滚。
6. **验证**：借一本《图算法学习笔记》，然后在 MySQL 执行：

```sql
SELECT id, title, stock FROM library_demo.t_book WHERE id = 1;
SELECT id, user_id, book_id, borrow_time, due_time, status FROM library_demo.t_borrow ORDER BY id DESC LIMIT 1;
```

预期 `stock` 从 3 变 2，新增一条 `status=1` 的记录。刷新“我的借阅”能看到它。

还书链路同样跟一遍：`BorrowService.returnBook` 先查记录，已归还就抛业务异常；否则按 `due_time` 计算逾期天数，`markReturned` 更新状态和罚款，再 `increaseStock` 回补 1 册。

## 5. 改造练习：把“续借次数”落到数据表

### 5.1 需求

现在的续借规则靠“应还日期比借出日期多 15 天”来间接判断是否续借过：

```java
long days = ChronoUnit.DAYS.between(record.getBorrowTime().toLocalDate(), record.getDueTime());
if (days > LOAN_DAYS) {
    throw new BusinessException("每册图书只能续借一次");
}
```

这个写法能跑，但规则藏在日期差里，换借期或补数据就容易失效。请给借阅记录增加 `renew_count` 字段，用数据表明确记录续借次数，并让页面显示“已续借”。

### 5.2 最小改动清单

1. **建表**：在 `sql/schema.sql` 的 `t_borrow` 中增加

   ```sql
   renew_count INT NOT NULL DEFAULT 0 COMMENT '续借次数',
   ```

   已有数据库用 `ALTER TABLE t_borrow ADD COLUMN renew_count INT NOT NULL DEFAULT 0;`，然后重新载入演示数据。

2. **实体**：`entity/BorrowRecord.java` 增加 `private Integer renewCount;` 及 getter/setter，默认值按 0 处理。

3. **查询列**：`mapper/BorrowMapper.xml` 的 `baseColumns` 增加 `r.renew_count`，保证列表、详情、按用户查询都能取到。

4. **续借 SQL**：把 `renew` 改成带条件的更新，并让影响行数可判断：

   ```sql
   update t_borrow
   set due_time = #{dueTime}, renew_count = renew_count + 1
   where id = #{id} and status = 1 and renew_count = 0
   ```

5. **业务层**：`BorrowService.renew` 去掉日期差判断，改为：

   ```java
   if (record.getRenewCount() != null && record.getRenewCount() >= 1) {
       throw new BusinessException("每册图书只能续借一次");
   }
   if (borrowMapper.renew(recordId, record.getDueTime().plusDays(RENEW_DAYS)) == 0) {
       throw new BusinessException("续借失败，记录状态已变化或已续借过");
   }
   ```

6. **页面**：`reader/my-borrow.html` 中，`renewCount >= 1` 时显示“已续借”标签并隐藏续借按钮；`admin/borrow-list.html` 可按同样方式显示。

### 5.3 验收标准

改造完成后，逐项执行并记录结果：

| 编号 | 操作 | 预期 | 证据 |
| --- | --- | --- | --- |
| R1 | `demo_reader` 借一本未借过的书 | 应还日期 = 今天 + 30 天，`renew_count = 0` | 页面截图 + SQL |
| R2 | 点一次“续借” | 提示续借成功，应还日期 + 15 天，`renew_count = 1`，出现“已续借” | 页面截图 + SQL |
| R3 | 再点一次续借（可用两个标签页或直接发请求） | 提示“每册图书只能续借一次”，应还日期不变，`renew_count` 仍为 1 | 错误提示截图 |
| R4 | 归还该书 | 库存 +1，`status = 2`，`renew_count` 保持 1 | SQL |
| R5 | 已逾期记录（《静园夜读》）点续借 | 仍提示“图书已逾期，请先归还并缴纳罚款” | 页面截图 |

建议保留的 SQL 证据：

```sql
SELECT id, book_id, due_time, status, renew_count
FROM library_demo.t_borrow
WHERE user_id = 1
ORDER BY id DESC;
```

### 5.4 常见坑

- 只改 Java 不改 SQL：`renew_count` 永远取不到，页面不显示。
- `renew_count` 用 `Integer` 后忘记处理 `null`：老数据为 `null` 时 `>= 1` 会空指针。
- 在 Controller 里判断“是否续借过”：并发下两个请求可能都通过，条件更新必须放在 SQL 的 `where` 里。
- 改完 schema 没重建库：MyBatis 报 `Unknown column 'r.renew_count'`。重建或 `ALTER TABLE` 后重启应用。

## 6. 常见报错

| 现象 | 原因 | 处理 |
| --- | --- | --- |
| `Access denied for user 'root'@'localhost'` | `DB_PASSWORD` 没设置或密码不对 | 在当前启动窗口重新 `$env:DB_PASSWORD = ...`，再启动 |
| `Unknown database 'library_demo'` | 没执行 `schema.sql`，或连到了别的 MySQL 实例 | 确认 `DB_HOST`/`DB_PORT`，重新 `SOURCE sql/schema.sql` |
| `Table 'library_demo.t_book' doesn't exist` | `SOURCE` 时不在项目根目录，或连接到了错误数据库 | 用绝对路径 `SOURCE D:/.../sql/schema.sql;`，先 `USE library_demo;` |
| `Public Key Retrieval is not allowed` | 自定义 JDBC URL 时删掉了 `allowPublicKeyRetrieval=true` | 保留 `application.yml` 里的连接参数 |
| `Port 8080 was already in use` | 已有进程占用 | 设置 `APP_PORT=8081` 后重启 |
| 登录一直失败 | `@demo_password` 没在 `SOURCE teaching-data.sql` 之前设置 | 重建数据库，按 2.2 的顺序重来 |
| 中文显示为 `???` | 客户端或连接字符集不是 utf8mb4 | 用 `--default-character-set=utf8mb4`，JDBC URL 保留 `characterEncoding=utf8` |
| `release version 17 not supported` | Maven 用的是 JDK 8 | 把 `JAVA_HOME` 指向 JDK 17，重开终端 |
| 还书后库存没变 | 还书失败但页面没显示，或直接改了数据库 | 看应用日志的异常；用 SQL 核对 `status` 和 `stock` |

## 7. 提交与答辩

提交时至少包含：

1. 改造后的源码和 `sql/schema.sql`；
2. 一份 `改造说明.md`：需求、改了哪些文件、关键 SQL、遇到的问题；
3. 第 5.3 节的验收表，每行附截图或 SQL 输出；
4. 一段 200 字以内的复盘：为什么把续借次数放进数据库，而不是继续用日期差判断。

答辩时老师可能追问：

- 借书时哪一步可能失败？事务回滚后库存和记录分别是什么状态？
- 两个读者同时借最后一本书，`decreaseStock` 的 `where stock >= #{num}` 起了什么作用？
- 为什么罚款在还书时计算，而不是借书时？
- 如果把 `MAX_BORROW = 5` 改成可配置，你会改哪些文件？
- 你的 `renew_count` 方案在并发续借时如何保证只成功一次？
