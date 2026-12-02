# 班级学生成绩管理（banjiguanli）

一个基于 **JavaEE8** 技术栈的学生成绩管理系统，用于课程「javaee及高级开发」的个人项目实践。

## 技术栈

| 层级 | 技术 | 说明 |
|------|------|------|
| Web 容器 | Apache Tomcat 9.0.x | 严格使用 `javax.servlet.*`，**不使用 Tomcat10+ / jakarta.\*** |
| 语言 | JDK 11 | 编译目标 11 |
| 构建 | Maven 3.8+ | 打包方式 `war` |
| 数据库 | MySQL 8.0 | 字符集 `utf8mb4` |
| 持久层 | 纯 JDBC（`PreparedStatement`） | 不引入 ORM，便于理解底层 |
| 视图 | JSP + JSTL 1.2 + EL | 无 Java 脚本片段 |
| 会话/权限 | HttpSession + Filter | 登录拦截与统一编码 |

> 项目全程坚持 JavaEE8 基线：`javax.servlet.*`、`javax.servlet.jsp.*`、`javax.servlet.http.*`，
> 未引入任何 `jakarta.*` 依赖，未升级到 JakartaEE9+ 或 Spring Boot。

## 核心功能

- 登录 / 注销（`HttpSession` 会话管理，密码以 MD5 摘要存储）
- 学生管理：列表查询、新增、修改、删除
- 成绩管理：列表查询、录入、修改、删除（联表显示学生姓名）
- 业务规则：
  - 学生姓名、学号不能为空，学号唯一
  - 分数必须在 0～100 之间
  - 同一学生同一课程不能重复录入成绩
  - 成绩修改时记录“最后修改人”
  - 删除有成绩的学生时，给出关联保护提示

## 项目结构（分层）

```
浏览器 → Controller(Servlet) → Service → DAO → MySQL
              ↓
          JSP 视图（JSTL/EL 渲染）
```

```
src/main/java/com/chenchen/banjiguanli/
├── controller/   Servlet（登录/注销/学生CRUD/成绩CRUD）
├── service/      业务层（含业务校验）
├── dao/          数据访问层（纯 JDBC）
├── entity/       实体类（User / Student / Score）
├── filter/       过滤器（编码 / 登录拦截）
└── util/         DBUtil（统一连接与配置外置）
```

## 本地开发启动方式

1. 初始化数据库：`mysql -uroot -p < sql/init.sql`
2. 构建：`mvn clean package`（得到 `target/banjiguanli.war`）
3. 把 WAR 放入 Tomcat9 的 `webapps/`，启动 Tomcat
4. 访问：`http://localhost:8080/banjiguanli/`（默认账号 `admin` / `123456`）

## 部署方式

详见 [DEPLOY.md](./DEPLOY.md)，支持手动部署与 Docker 一键部署两种方式。

## 独立部署验证

本项目已在**第二套独立环境**中，仅依据 `DEPLOY.md` 从 `git clone` 开始完整复现部署并验证通过：

- 环境：Windows 11 + JDK 11.0.33.1 + Maven 3.9.9 + Tomcat 9.0.99（新实例，HTTP 8090）+ MySQL 8.0.29（新库 banjiguanli2）
- 结果：登录页、学生列表、`/health` 健康检查全部正常，库内 3 名学生 / 4 条成绩初始化正确
- 可复现验证命令：`python scripts/verify_deploy.py http://localhost:8090/banjiguanli`

> 说明：原计划的搭档互测因操作期间外网无法访问 github.com，改为离线仓库包交付 + 独立环境复现，过程与结论记录在实验六、实验七报告中。
