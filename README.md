# 数字化题库与在线考试系统

[99源码网 · 项目介绍](https://ym.maptoface.com/archives/56662) ｜ 仓库内的源码、表结构和分页实验免费开放。官网其他服务另列。

系统覆盖题库维护、组卷、学员练习与考试历史查询。教师按标签组织试题并创建试卷，学员通过前台参加测验。若只需验证历史列表的页码算法，可直接运行 [分页测试](demo/PageCheck.java)，无需配置数据库或部署 Web 应用。

## 架构与源码导航

应用以 WAR 形式部署。Spring MVC 接收页面请求，Spring Security 管理访问权限，业务服务经 MyBatis 访问 MySQL，JSP 负责页面展示。[Maven 配置](pom.xml) 声明了 Spring 3.2.2.RELEASE、MyBatis 3.1.1、MyBatis-Spring 1.2.0 和 MySQL Connector/J 5.1.21。

| 路径 | 阅读要点 |
| --- | --- |
| [Java 源码](src/main/java/com/extr) | 从 controller 的请求入口跟进 service 业务规则，再查看 persistence 数据访问与 domain 对象 |
| [安全模块](src/main/java/com/extr/security) | 排查登录与角色权限 |
| [Web 配置](src/main/webapp/WEB-INF) | 查看 Spring 上下文与数据源配置 |
| [表结构](schema.sql) 与 [初始数据](demo.sql) | 依次执行，先建表再写入角色与课程 |

## 从建题到考试

学员从首页进入练习或测验，完成后可查看自己的历史。下图来自原版演示，仓库不含原用户、答题记录和试题文件。

![学员首页](docs/1.jpg)

后台可以先整理题库标签，再从试题管理中添加题目。题目由 et_question 保存，标签关系另存于 et_question_2_tag，便于从不同维度整理内容。

![添加标签](docs/2.jpg)

**试题录入**　在试题管理页录入题干和答案。标签用于分类，组卷时还需选择具体试题。

![添加试题](docs/3.jpg)

教师或管理员进入试卷管理配置试卷。试卷定义保存在 et_exam_paper，考试历史由 et_user_exam_history 单独记录。做历史查询时，要区分一份试卷和同一份试卷的多次作答。

![创建试卷](docs/4.jpg)

## 不连接数据库复现页码变化

在仓库根目录运行下列命令。只需 JDK，不依赖 Tomcat。

~~~sh
javac -encoding UTF-8 -d target/classes src/main/java/com/extr/util/PagingUtil.java demo/PageCheck.java
java -cp target/classes PageCheck
~~~

如果目录不存在，先创建 target/classes。PageCheck 调用原始 getPagelink 并从 HTML 提取数字链接逐项断言，不计上一页和下一页。

| 请求页 | 总页数 | 实测数字链接 |
| --- | --- | --- |
| 1 | 1 | 无 |
| 1 | 20 | 1 到 10 |
| 10 | 20 | 5 到 14 |
| 20 | 20 | 15 到 20 |
| 25 | 20 | 15 到 20 |

ExamController 把当前页和总页数交给 PagingUtil。工具先把超出末页的页码限制到末页，起点取 1 和当前页减 5 中的较大值，终点取起点加 9 与总页数中的较小值。末尾不会向前补足十个数字。这里测的是链接生成，不能据此推断数据库是否有缺失记录。

## 部署完整 Web 应用

建议在隔离环境使用 JDK 8、Maven 3、MySQL 5.7、Tomcat 9。项目采用 Spring MVC、Spring Security、MyBatis、JSP。旧依赖仅供本机学习。

1. 在 MySQL 客户端创建独立空库。按实际路径修改下面两条 SOURCE 命令。结构脚本包含 19 张表，demo.sql 只初始化三种角色和一门模拟课程。

~~~sql
CREATE DATABASE exam_demo CHARACTER SET utf8;
USE exam_demo;
SOURCE D:/demo/exam-pages-ssm/schema.sql;
SOURCE D:/demo/exam-pages-ssm/demo.sql;
SHOW TABLES;
~~~

2. 在 src/main/webapp/WEB-INF/spring/root-context.xml 的本地副本里修改 jdbcUrl、user、password。使用仅能访问该库的本地数据库账号。不要提交凭证。
3. 给启动 Tomcat 的进程配置 EXAM_LOCAL_KEY，使用本地独立生成的 16 字节随机值对应的 32 位十六进制文本，保持不变。旧版注册流程保存邮箱时需要该配置。只用虚构信息。
4. 运行 mvn clean package，把 target/examxx-0.0.1-SNAPSHOT.war 复制到 Tomcat 的 webapps 并命名为 examxx.war。启动后打开 http://localhost:8080/examxx/user-register ，在演示库注册学员，再从 http://localhost:8080/examxx/user-login-page 登录。

### 启动验证与排错

先确认注册页能显示课程，再使用虚构账号登录。新建数据库没有历史答卷，历史列表为空时可先核对学员身份和交卷记录。分页测试通过只能说明链接生成结果符合预期。

若课程下拉框为空，核对 et_field。注册服务默认分配角色编号 3，检查 et_role 和 et_r_user_role 是否匹配。没有预置管理账号，后台截图仅供参考。若页面报 404，请核对部署名称和服务器启动日志。

## 验证范围与许可

本次在 JDK 17 下完成 Maven 打包，五组 Java 断言通过。未实测 MySQL 导入、注册、交卷或阅卷。已移除旧凭证、密码调试输出、原始上传目录及未引用的本机文档转换工具。Flash 上传和原始表格模板未提供，旧版批量导入功能不在验证范围内。不要用真实考生数据或直接部署到公网。

自有代码采用 [MIT](LICENSE)。原作者注释及第三方声明保留，Bootstrap、Font Awesome、Uploadify、Morris 等组件与素材沿用各自许可。
