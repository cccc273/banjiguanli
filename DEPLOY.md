# 班级学生成绩管理 - 部署指南 (DEPLOY.md)

> **技术基线**：JavaEE8 `javax.*` + Tomcat9 + JDK11 + MySQL8 + Maven  
> **无 jakarta.* / 无 Tomcat10 / 无 Spring Boot**。下文所有步骤严格遵循此基线。

---

## 0. 环境前提（请先核对版本）

| 组件 | 最低版本 | 验证命令 | 备注 |
|------|----------|----------|------|
| JDK | 11（推荐 11.0.15+） | `java -version` | 必须是 `11.x`，别用 17/21 |
| Maven | 3.8+ | `mvn -version` | 3.9.x 最佳 |
| Tomcat | **9.0.x**（推荐 9.0.83+） | 查看 `$CATALINA_HOME/RELEASE-NOTES` | **不能是 10.x** |
| MySQL | 8.0.x | `mysql --version` | 5.7 不推荐 |
| OS | Windows 10+/macOS 12+/Linux | — | 均可 |
| Docker | 20+（可选） | `docker --version` | 仅方式二需要 |

---

## 方式一：手动部署（推荐新手 / 纯本地开发）

### Step 1. 克隆代码并构建 WAR

```bash
# 进入项目根目录
cd banjiguanli

# 用你本机的 JDK 11 + Maven 构建
mvn clean package

# 成功后会得到：target/banjiguanli.war
# （首次拉依赖可能慢，正常）
```

**常见坑**：
- `pom.xml` 里的依赖 scope 必须是 `provided`（servlet-api / jsp-api），否则 Tomcat 起不来
- 本地镜像慢可配置 `~/.m2/settings.xml` 使用阿里云镜像

### Step 2. 初始化数据库

```bash
# 方式 A：命令行
mysql -uroot -p < sql/init.sql

# 方式 B：Navicat/DBeaver/DataGrip 打开 sql/init.sql 执行
```

脚本会自动：
1. 创建库 `banjiguanli`（字符集 utf8mb4）
2. 创建表 `sys_user` / `student` / `score`
3. 插入 2 个账号（admin/teacher，密码均为 `123456` 的 MD5）
4. 插入 3 条学生、4 条成绩测试数据

**校验**：
```sql
USE banjiguanli;
SELECT COUNT(*) FROM sys_user;  -- 期望 2
SELECT COUNT(*) FROM student;   -- 期望 3
```

### Step 3. 确认数据库连接配置

打开 `src/main/resources/db.properties`，默认值：

```properties
jdbc.url=jdbc:mysql://localhost:3307/banjiguanli?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=root123
```

根据你本机实际情况改端口（默认 3306）、用户名、密码。

> **外置覆盖**：部署时可用 JVM 参数覆盖，无需改源码：
> ```bash
> -Ddb.url=jdbc:mysql://your-host:3306/banjiguanli \
> -Ddb.username=youruser \
> -Ddb.password=yourpass
> ```

### Step 4. 启动 Tomcat 并部署 WAR

#### 方式 A：直接放入 webapps/

```bash
# 把构建好的 WAR 复制进 Tomcat 的 webapps 目录
cp target/banjiguanli.war $CATALINA_HOME/webapps/

# 启动 Tomcat
$CATALINA_HOME/bin/startup.sh   # Linux/macOS
$CATALINA_HOME\bin\startup.bat  # Windows
```

#### 方式 B：IDEA/Eclipse 内部部署（开发调试）

1. 配置 Tomcat 9 运行环境（**注意版本必须是 9.0.x**）
2. Run → Edit Configurations → 添加 Tomcat Server → Local
3. Deployment 标签 → + → Artifact → 选 banjiguanli:war exploded
4. 启动

**上下文路径**：  
- 直接放 webapps/ → 访问 `http://localhost:8080/banjiguanli/`
- 以 ROOT 部署 → 访问 `http://localhost:8080/`

### Step 5. 验证访问

| 步骤 | URL | 期望结果 |
|------|-----|----------|
| 0. 健康检查 | `http://localhost:8080/banjiguanli/health` | 返回 `app=UP` / `db=UP` |
| 1. 登录页 | `http://localhost:8080/banjiguanli/login.jsp` | 显示登录表单 |
| 2. 登录 | 用户名 `admin` / 密码 `123456` | 跳转学生列表 |
| 3. 学生列表 | `http://localhost:8080/banjiguanli/student/list` | 看到 3 条测试数据 |
| 4. 新增学生 | 点击"新增学生" | 提交后列表新增一条 |
| 5. 成绩录入 | `http://localhost:8080/banjiguanli/score/list` → 录入成绩 | 列表新增 |
| 6. 修改成绩 | 点击某条成绩"修改" | 保存成功 |
| 7. 注销 | 导航栏"注销" | 回到登录页 |
| 8. 未登录拦截 | 手动访问 `/banjiguanli/student/list` | 被重定向到登录页 |

### Step 6. 一键验证（推荐）

部署完不想一条条点，可以直接跑仓库里的验证脚本，它会依次检查健康接口、登录跳转、列表页渲染：

```bash
python scripts/verify_deploy.py http://localhost:8080/banjiguanli
```

输出三行 `[PASS]` 才算部署成功；任何一行 `[FAIL]` 会打印原因，配合下面 FAQ 定位。

### Step 7. 关闭 Tomcat

```bash
$CATALINA_HOME/bin/shutdown.sh   # Linux/macOS
$CATALINA_HOME\bin\shutdown.bat  # Windows
```

---

## 方式二：Docker 一键部署（推荐云服务器 / 无本地依赖）

### Step 1. 准备

```bash
cd banjiguanli
# 确保 docker 和 docker compose 可用
docker --version
docker compose version
```

### Step 2. 构建并启动

```bash
# 首次构建并启动两个容器（MySQL + Tomcat9）
docker compose up -d --build
```

### Step 3. 查看日志与健康状态

```bash
# 看两个容器的实时日志
docker compose logs -f

# 确认 MySQL 健康
docker compose ps mysql
# 期望 State: Up (healthy)

# 确认应用已就绪（MySQL 健康后才会启动）
docker compose ps app
# 期望 State: Up
```

### Step 4. 访问

| 服务 | URL |
|------|-----|
| 应用 | `http://localhost:8080/banjiguanli/` |
| MySQL（宿主机端口） | `localhost:3307`（用 Navicat/DBeaver 连） |

### Step 5. 停止与清理

```bash
# 停掉但保留数据
docker compose down

# 停掉并删除数据（数据库清空）
docker compose down -v

# 重建
docker compose up -d --build
```

---

## 常见问题（FAQ / 故障分支）

### Q1. Tomcat 端口被占用 8080
```bash
# Linux/macOS 查占用
lsof -i :8080
# Windows 查占用
netstat -ano | findstr :8080

# 解决 1：杀掉占用进程
# 解决 2：改 Tomcat server.xml 的 Connector port
# 解决 3：IDEA 里改 Tomcat 配置的 HTTP port
```

### Q2. 启动后访问 404
- 检查 Tomcat logs 中是否有 `SEVERE` 级别的异常
- 确认 WAR 是否真的放进去了：`ls $CATALINA_HOME/webapps/`
- 确认 URL 的上下文路径是否匹配：war 名叫 `banjiguanli.war` → 路径是 `/banjiguanli/`

### Q3. 数据库连接失败（Communications link failure）
- 确认 MySQL 已启动：`mysql -uroot -p -e "SELECT 1"`
- 确认端口正确：db.properties 里的端口（默认 3307）和 MySQL 实际监听端口一致
- Docker 环境下确认 MySQL 健康：`docker compose ps`
- 时区问题：JDBC URL 里必须有 `serverTimezone=Asia/Shanghai`

### Q4. 中文乱码
- **EncodingFilter** 已强制全站 UTF-8，一般不会乱码
- 数据库确认 utf8mb4：`SHOW VARIABLES LIKE 'character%';`
- JSP 顶部必须有 `<%@ page contentType="text/html;charset=UTF-8" %>`（已有）

### Q5. 编译失败 `javax.servlet` 找不到
- 确认 JDK 是 11 不是 17+
- `mvn clean` 再 `mvn package`（缓存问题）
- 本地没有 Maven 镜像时，`~/.m2/settings.xml` 配阿里云镜像

### Q6. 登录总是"用户名或密码错误"
- 密码存储的是 MD5 32 位小写摘要（`123456` → `e10adc3949ba59abbe56e057f20f883e`）
- init.sql 已正确写死，不应手动改
- 如果自己改了 sys_user 表，需要用同样方式计算 MD5

### Q7. 删除学生时报"存在关联成绩"
- 这是**业务保护**：该学生还有成绩记录
- 先进入成绩管理，删除所有关联成绩，再删除学生

### Q8. Docker MySQL 容器启动失败 "password requirements"
- 新版 MySQL 8 强制密码复杂度，如果密码太短
- 改 `docker-compose.yml` 里 `MYSQL_ROOT_PASSWORD` 为更复杂的密码，同时改 `db.properties`

---

## 目录结构速查

```
banjiguanli/
├── Dockerfile                # Tomcat9 + JDK11 镜像
├── docker-compose.yml        # MySQL8 + Tomcat9 一键编排
├── DEPLOY.md                 # 本文档
├── pom.xml                   # Maven 构建配置
├── sql/
│   └── init.sql              # 数据库初始化脚本
├── scripts/
│   └── verify_deploy.py      # 部署后一键验证（探活/登录/列表）
├── src/main/
│   ├── resources/
│   │   └── db.properties     # 数据库连接（可被 -D 覆盖）
│   ├── java/com/chenchen/banjiguanli/
│   │   ├── controller/       # Servlet × 10
│   │   ├── service/          # Service × 3（含业务校验）
│   │   ├── dao/              # DAO × 3（纯 JDBC）
│   │   ├── entity/           # 实体 × 3
│   │   ├── filter/           # 过滤器 × 2
│   │   └── util/             # DBUtil
│   └── webapp/
│       ├── WEB-INF/web.xml
│       ├── login.jsp         # 登录
│       ├── nav.jsp           # 导航栏（include 片段）
│       ├── student_list.jsp / student_form.jsp
│       ├── score_list.jsp / score_form.jsp / score_edit.jsp
│       └── css/style.css
└── target/
    └── banjiguanli.war       # 构建产物
```

---

## 下一步（参考实验五 → 六 → 七）

1. 在本机按"方式一"完整部署验证一次，记录 Tomcat 启动日志、访问截图
2. 如需云服务器部署，优先用"方式二 Docker"，把 `docker compose up -d --build` 写到你的云服务器上
3. 交给搭档部署时，让他**严格按本文档从 clone 开始独立操作**，不看你的源码理解
4. **禁止**：建议升级到 Tomcat10 / JakartaEE9 / Spring Boot 3 — 全部与本项目基线冲突

---

*文档版本：2026-12-02 — 对应 pom.xml Java 11 / Servlet 4.0 / JSTL 1.2 / MySQL Connector 8.0.33*
