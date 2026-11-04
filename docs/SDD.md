# 4A 班级学生成绩管理系统 — 软件设计说明书（SDD）

| 项目 | 内容 |
| --- | --- |
| 系统名称 | 4A 班级学生成绩管理（banjiguanli） |
| 文档版本 | v1.1（已实现版） |
| 课程 | JavaEE 课程期末作业 |
| 技术栈 | Spring Boot 3.2.5 + JDK 17 + MyBatis-Plus 3.5.5 + Thymeleaf + H2/MySQL |
| 状态 | 已按本文档完成工程搭建，冒烟测试通过 |

> v1.1 相对 v1.0 的差异记录在「附录 B」，实现与本文档保持一致。

---

## 1. 背景与目标

### 1.1 背景

班级学生成绩管理是教学管理中最基础也最高频的业务：教师需要在学期中分批录入平时分与期末分，学期末提交成绩；学生需要随时查看本人已提交的成绩与班级位置；教学管理者需要班级维度的平均分、及格率等统计指标。

当前若用 Excel 管理，存在三个典型问题：

1. 成绩文件散落，版本不可控，学生看到的与教师最后修改的不一致；
2. 平均分、及格率靠手工套公式，易出错且无法复算；
3. 学生能接触到全班成绩表，缺少数据隔离。

### 1.2 目标

| 编号 | 目标 | 度量 |
| --- | --- | --- |
| G-01 | 教师可在线完成成绩录入、保存草稿、提交、解锁修改的闭环 | 单课程 42 人录入 ≤ 5 分钟 |
| G-02 | 学生只能看到本人已提交的成绩 | 越权用例 100% 拦截 |
| G-03 | 平均分、及格率、分数段分布自动计算且可复算 | 与手工计算误差 ≤ 0.01 |
| G-04 | 一个 `mvn spring-boot:run` 即可演示，无需安装数据库 | 默认 H2 文件库启动成功 |

### 1.3 范围外

- 学期/班级/学生的批量导入导出（Excel）；
- 多教师协同与审批流；
- 与教务系统对接；
- 移动端原生 App。

---

## 2. 名词与角色

| 名词 | 说明 |
| --- | --- |
| 学期 Term | 如「2026-2027学年第一学期」，系统中恰有一个 `is_current=1` |
| 课程 Course | 某学期、某班级、某教师的一门课，携带成绩构成权重 |
| 总评 total | 平时分 × 平时权重 + 期末分 × 期末权重，保留 1 位小数 |
| 成绩状态 | `DRAFT` 草稿（可改）/ `SUBMITTED` 已提交（只读，需解锁） |
| 未录入 | 无 `tb_score` 记录，派生状态 `EMPTY`，不落库 |

| 角色 | 权限边界 |
| --- | --- |
| 教师 TEACHER | 维护学生、课程；录入/提交/解锁成绩；查看全班成绩与统计；导出 CSV |
| 学生 STUDENT | 仅查看本人 `SUBMITTED` 成绩、个人平均分、及格门数与班级排名 |

---

## 3. 功能需求

| 编号 | 功能 | 说明 | 优先级 |
| --- | --- | --- | --- |
| FR-01 | 登录/登出 | 账号密码登录，服务端 Session 保存登录态，30 分钟超时 | P0 |
| FR-02 | 角色入口分流 | 教师进教学概览，学生进我的成绩 | P0 |
| FR-03 | 学期切换 | 所有业务页面以学期为一级筛选，默认当前学期 | P0 |
| FR-04 | 学生名单管理 | 分页查询、按学号/姓名模糊检索、新增、修改、删除（逻辑删除） | P1 |
| FR-05 | 课程管理 | 按学期列出课程，新增/修改/删除；权重之和必须为 1.00；已有成绩的课程禁止改权重与删除 | P1 |
| FR-06 | 成绩批量录入 | 一次加载整班学生，逐行录入平时分、期末分、备注，实时预览总评与及格 | P0 |
| FR-07 | 成绩保存 | 批量保存为 `DRAFT`，写 `tb_score_log` 审计（CREATE/UPDATE） | P0 |
| FR-08 | 成绩提交/解锁 | 提交后全课程转 `SUBMITTED`，学生可见；解锁退回 `DRAFT` | P0 |
| FR-09 | 成绩查询 | 教师按学期/课程/学号姓名/总评排序分页查询全班成绩 | P0 |
| FR-10 | 成绩导出 | 按课程导出 UTF-8 BOM 的 CSV，Excel 直接可读 | P2 |
| FR-11 | 统计分析 | 课程平均分、及格率、最高/最低分、五档分数段分布；本学期课程横向对比 | P0 |
| FR-12 | 学生自查 | 本人成绩明细、学期平均分、及格门数、班级排名 | P0 |
| FR-13 | 统一异常与校验 | 参数校验、业务异常、权限异常统一返回体，错误信息定位到具体行 | P1 |

---

## 4. 用例

### UC-01 教师录入并提交成绩

- 前置：教师已登录，课程属于当前学期。
- 主流程：
  1. 教师进入「成绩录入」，选择学期与课程；
  2. 系统按班级学生名单加载每行学生（含已有成绩）；
  3. 教师填写平时分、期末分，前端实时预览总评是否及格；
  4. 点击「保存草稿」，系统校验分数范围、学生是否属于班级，计算总评与及格标记，写入 `DRAFT`；
  5. 点击「提交成绩」，系统将该课程全部成绩置为 `SUBMITTED` 并记录审计日志；
  6. 学生端该课程成绩立即可见。
- 异常分支：
  - 4a. 某行只填了一个分数 → 提示「第 N 行（姓名）：平时分与期末分需同时填写」；
  - 4b. 分数 > 100 → 提示「第 N 行：examScore 必须在 0~100 之间」；
  - 4c. 课程已存在 `SUBMITTED` 记录 → 提示「该课程成绩已提交，请先解锁后再修改」；
  - 4d. 提交时课程无任何成绩 → 提示「该课程尚未录入成绩，无法提交」。

### UC-02 教师解锁修改

1. 教师在成绩列表选中课程，点击「解锁修改」；
2. 系统校验存在 `SUBMITTED` 记录后整体置为 `DRAFT`，记录 `UNLOCK` 日志；
3. 该课程成绩对学生暂时不可见，直至再次提交。

### UC-03 学生查询本人成绩

1. 学生登录后进入「我的成绩」；
2. 选择学期，系统返回本人该学期 `SUBMITTED` 成绩；
3. 页面展示平均分、及格门数/总门数、班级排名。

### UC-04 教师查看统计分析

1. 选择学期与课程；
2. 系统返回平均分、及格率、最高/最低分、五档分布、已提交人数与草稿数；
3. 下方表格按课程横向对比本学期各科平均分与及格率。

---

## 5. 业务规则

| 编号 | 规则 |
| --- | --- |
| BR-01 | 总评 = 平时分 × `usual_weight` + 期末分 × `exam_weight`，`HALF_UP` 保留 1 位小数 |
| BR-02 | 课程创建时 `usual_weight + exam_weight` 必须等于 1.00，默认 0.30 / 0.70 |
| BR-03 | 及格判定：`total >= pass_score`（课程级配置，默认 60） |
| BR-04 | 分数取值范围 0~100（`@DecimalMin/@DecimalMax`），单次批量保存最多 200 行 |
| BR-05 | 一个学生在一门课程下只能有一条成绩记录（`uk_score_student_course`） |
| BR-06 | 课程存在任一 `SUBMITTED` 记录时禁止批量保存，须先解锁 |
| BR-07 | 已提交成绩只读：查询、统计、学生端可见，不可修改 |
| BR-08 | 统计口径只取 `status='SUBMITTED'`；`DRAFT` 只计入草稿数 |
| BR-09 | 课程已有成绩记录时禁止修改权重（避免历史总评失真）与删除 |
| BR-10 | 学生数据隔离：接口按 Session 中的 `studentId` 强制过滤，不接受前端传入的学号 |
| BR-11 | 除零保护：无已提交记录时平均分/最高分/最低分返回 `null`，课程及格率返回 0，班级对比表及格率返回 `null`，前端统一展示为「-」 |
| BR-12 | 学生排名按学期平均分降序，并列取最小名次（`COUNT(*)+1` 子查询） |
| BR-13 | 删除学生/课程为逻辑删除，学生账号同步逻辑删除 |
| BR-14 | 新增学生自动创建登录账号，用户名为学号，初始密码 `123456`（BCrypt 存储） |

---

## 6. 非功能需求

| 类别 | 要求 |
| --- | --- |
| 性能 | 单班 42 人、18 门课、672 条成绩规模下，列表接口 P95 < 300ms（本地 H2） |
| 安全 | 密码 BCrypt 加盐；Session Cookie `HttpOnly`；SQL 全部参数化（MyBatis `#{}`）；越权双层拦截（拦截器 + `@RequireRole`） |
| 可用性 | 页面无框架依赖，首屏 HTML 由 Thymeleaf 输出；浏览器需支持 ES2017 |
| 可移植 | H2 与 MySQL 8 双方言 DDL；切换只改 profile |
| 可维护 | 分层：Controller / Service / Mapper；统一返回体与异常处理；关键计算集中在 `ScoreCalculator` |
| 可测试 | `mvn test` 覆盖计算规则与主要接口冒烟；测试使用 H2 内存库 |

---

## 7. 技术选型

### 7.1 选型结论

| 层 | 选型 | 版本 | 理由 |
| --- | --- | --- | --- |
| 语言/运行时 | JDK | 17（Temurin） | Spring Boot 3.x 最低要求，LTS |
| 构建 | Maven | 3.9.13 | 课程统一工具链，阿里云镜像可离线 |
| 后端框架 | Spring Boot | 3.2.5 | 自动配置、内嵌容器、生态成熟 |
| 持久层 | MyBatis-Plus | 3.5.5 | 显式 SQL 便于讲解统计口径，同时省去基础 CRUD |
| 默认数据库 | H2 | 2.2.224 | 文件模式、`MODE=MySQL`，演示零安装 |
| 目标数据库 | MySQL | 8.x | 课程要求的关系库，`utf8mb4` |
| 模板引擎 | Thymeleaf | 3.1.x | JavaEE 服务端渲染的标准选择，与 Spring 原生集成 |
| 前端 | 原生 HTML/CSS/ES6 | - | 作业要求实用简洁，避免前端工程化负担 |
| 密码散列 | spring-security-crypto（BCrypt） | 随 Boot | 不引入完整 Security 链，保留教学可控性 |
| 接口文档 | springdoc-openapi | 2.3.0 | `/swagger-ui.html` 可直接演示接口 |
| 测试 | JUnit 5 + MockMvc | 随 Boot | 单元 + 端到端冒烟 |

### 7.2 依赖清单（pom.xml）

`spring-boot-starter-web`、`spring-boot-starter-thymeleaf`、`spring-boot-starter-validation`、`mybatis-plus-spring-boot3-starter`、`spring-security-crypto`、`h2`(runtime)、`mysql-connector-j`(runtime)、`springdoc-openapi-starter-webmvc-ui`、`lombok`(optional)、`spring-boot-starter-test`(test)。

### 7.3 为什么不用 Spring Security 全家桶

本系统只需要「登录 + 两个角色」，完整 Security 过滤链会引入 CSRF、表单登录页、`SecurityFilterChain` 等与课程知识点重复的配置。采用 `HandlerInterceptor` + 自定义 `@RequireRole` 注解，逻辑透明、便于课堂讲解；密码散列仍复用官方 `BCryptPasswordEncoder`。

---

## 8. 架构设计

### 8.1 分层

```
浏览器 (Thymeleaf 页面 + 原生 JS fetch)
        │  HTTP + Session Cookie
        ▼
LoginInterceptor → RoleInterceptor（@RequireRole）
        ▼
Controller（REST，统一 Result<T>）→ GlobalExceptionHandler
        ▼
Service（事务边界、业务规则、数据隔离）
        ▼
Mapper（MyBatis-Plus + XML 统计 SQL）
        ▼
H2 / MySQL（7 张表）
```

### 8.2 模块划分

| 模块 | 职责 | 主要类 |
| --- | --- | --- |
| M1 认证与权限 | 登录登出、Session、角色注解、拦截器、密码编码 | `AuthController`、`AuthServiceImpl`、`LoginInterceptor`、`RoleInterceptor`、`@RequireRole`、`LoginUserHolder` |
| M2 基础数据 | 学期、班级字典 | `MetaController`、`MetaServiceImpl` |
| M3 学生管理 | 学生 CRUD + 账号联动 | `StudentController`、`StudentServiceImpl` |
| M4 课程管理 | 课程 CRUD + 权重校验 | `CourseController`、`CourseServiceImpl` |
| M5 成绩业务 | 批量录入、提交/解锁、分页查询、本人查询、导出 | `ScoreController`、`ScoreServiceImpl`、`ScoreMapper.xml` |
| M6 统计分析 | 课程统计、班级横向对比、个人统计与排名 | `StatsController`、`StatsServiceImpl`、`StatsMapper.xml` |
| M7 展示层 | 7 个页面 + 公共样式脚本 | `PageController`、`templates/**`、`static/**` |
| 支撑 | 统一返回、异常、常量、演示数据 | `Result`、`BizException`、`GlobalExceptionHandler`、`DataSeeder` |

### 8.3 关键时序：批量保存

1. `POST /api/scores/batch` → `ScoreServiceImpl.saveBatch`
2. 校验课程存在 → 查 `SUBMITTED` 计数（>0 抛 409 业务码）
3. 加载课程所在班级学生 ID 集合，逐行校验归属
4. 逐行 `ScoreCalculator.calcTotal` → `isPass`
5. 有记录则 `updateById`，无记录则 `insert`（`DRAFT`）
6. 写 `tb_score_log`（`CREATE` / `UPDATE`，记录新旧总评）
7. 全过程 `@Transactional(rollbackFor = Exception.class)`，任一行失败整体回滚

---

## 9. 工程结构

```
banjiguanli/
├── pom.xml
├── README.md
├── .gitignore                 # 忽略 target/、data/、日志
├── docs/
│   ├── SDD.md                 # 本文档
│   └── 冒烟测试.md             # 冒烟测试报告与实测记录
├── scripts/
│   └── smoke-test.ps1         # HTTP 冒烟脚本（curl + Cookie 会话，48 个检查点）
└── src/
    ├── main/
    │   ├── java/com/example/banjiguanli/
    │   │   ├── BanjiguanliApplication.java
    │   │   ├── common/        # Result、PageResult、ErrorCode、Constants、BizException、
    │   │   │                  # GlobalExceptionHandler、LoginUser、LoginUserHolder、RequireRole
    │   │   ├── config/        # PasswordConfig、MybatisPlusConfig、WebMvcConfig
    │   │   ├── interceptor/   # LoginInterceptor、RoleInterceptor
    │   │   ├── controller/    # Auth、Meta、Student、Course、Score、Stats、Page
    │   │   ├── service/       # 6 个接口 + impl/ 6 个实现
    │   │   ├── mapper/        # 8 个 Mapper 接口
    │   │   ├── entity/        # 7 个实体
    │   │   ├── dto/           # LoginRequest、StudentForm、CourseForm、ScoreRowForm、
    │   │   │                  # ScoreBatchForm、ScoreQuery
    │   │   ├── vo/            # LoginVO、ScoreRowVO、EntryRowVO、SegmentVO、
    │   │   │                  # CourseStatsVO、ClassStatsVO、MyStatsVO
    │   │   ├── util/          # ScoreCalculator
    │   │   └── init/          # DataSeeder
    │   └── resources/
    │       ├── application.yml / application-h2.yml / application-mysql.yml
    │       ├── db/h2/schema.sql, db/mysql/schema.sql
    │       ├── mapper/ScoreMapper.xml, StatsMapper.xml
    │       ├── templates/     # fragments/layout.html, login.html, error.html,
    │       │                  # teacher/{dashboard,scores,entry,stats,students,courses}.html
    │       │                  # student/scores.html
    │       └── static/css/app.css, static/js/app.js
    └── test/
        ├── java/com/example/banjiguanli/ScoreCalculatorTest.java
        ├── java/com/example/banjiguanli/SmokeTest.java
        └── resources/application-test.yml
```

---

## 10. 数据设计

### 10.1 ER 关系

```
tb_class 1 ── n tb_student 1 ── n tb_score n ── 1 tb_course n ── 1 tb_term
                                  │
                                  └── n tb_score_log
sys_user 1 ── 0..1 tb_student（学生账号经 student_id 关联）
tb_course.teacher_id → sys_user.id
```

### 10.2 表清单

| 表 | 说明 | 关键约束 |
| --- | --- | --- |
| `sys_user` | 登录账号 | `uk_user_username`；`role ∈ {TEACHER, STUDENT}`；`deleted` 逻辑删除 |
| `tb_class` | 班级 | `uk_class_code`（`4A`） |
| `tb_student` | 学生 | `uk_student_sno`；`idx_student_class`、`idx_student_name` |
| `tb_term` | 学期 | `uk_term_code`；`is_current` 唯一当前学期 |
| `tb_course` | 课程 | `uk_course(course_code, class_id, term_id)`；`idx_course_term` |
| `tb_score` | 成绩 | `uk_score_student_course(student_id, course_id)`；`idx_score_course_status` |
| `tb_score_log` | 成绩审计 | `idx_score_log_course`；`action ∈ {CREATE, UPDATE, SUBMIT, UNLOCK}` |

完整 DDL 见 `src/main/resources/db/h2/schema.sql`（H2）与 `db/mysql/schema.sql`（MySQL）。

### 10.3 字段要点

- `tb_course`：`usual_weight DECIMAL(3,2)`、`exam_weight DECIMAL(3,2)`、`full_score DEFAULT 100`、`pass_score DEFAULT 60`。
- `tb_score`：`usual_score / exam_score / total_score DECIMAL(5,1)`、`is_pass TINYINT`、`status VARCHAR(16)`、`created_by / updated_by`。
- `tb_student`、`tb_course`、`tb_class`、`sys_user` 含 `deleted`，由 MyBatis-Plus `@TableLogic` 自动追加 `deleted = 0`；`tb_score` 不做逻辑删除（物理意义为成绩记录本身）。
- 统计 XML 中手工追加 `c.deleted = 0`、`st.deleted = 0`，因为自定义 SQL 不经过逻辑删除插件。

### 10.4 统计口径

```sql
-- 课程统计（仅已提交）
SELECT COUNT(s.id) AS total_count,
       ROUND(AVG(s.total_score), 2) AS avg_score,
       CASE WHEN COUNT(s.id) = 0 THEN 0
            ELSE ROUND(SUM(CASE WHEN s.is_pass = 1 THEN 1 ELSE 0 END) * 100.0 / COUNT(s.id), 2)
       END AS pass_rate,
       MAX(s.total_score) AS max_score,
       MIN(s.total_score) AS min_score
FROM tb_score s
WHERE s.course_id = #{courseId} AND s.status = 'SUBMITTED';
```

- 乘以 `100.0` 触发小数除法，规避 H2 整数除法截断；
- `CASE WHEN COUNT(...) = 0` 规避 H2 除零异常并与 MySQL 行为对齐；
- 班级横向对比用 `tb_course LEFT JOIN tb_score` + `SUM(CASE WHEN ...)`，并派生 `record_status ∈ {SUBMITTED, DRAFT, EMPTY}`；当某课程无已提交记录时 `avg_score` 与 `pass_rate` 均返回 `NULL`，前端统一显示「-」，避免「平均分 -、及格率 0%」的口径矛盾；
- 个人排名用子查询 `COUNT(*) + 1` 统计平均分高于本人的人数。

---

## 11. 接口设计

### 11.1 统一返回体

```json
{ "code": 200, "message": "ok", "data": {}, "timestamp": "2026-11-03 10:00:00" }
```

- `code`：200 成功，400 参数/业务校验失败，401 未登录，403 无权限，404 不存在，409 状态冲突，500 服务器异常。
- 业务异常由 `GlobalExceptionHandler` 以 HTTP 200 + 业务 `code` 返回；**未登录（401）与越权（403）由拦截器直接设置 HTTP 状态码**，前端据此跳转登录或提示无权限。
- 分页数据统一为 `PageResult`：`records / total / page / size / pages`。

### 11.2 接口清单

| 方法 | 路径 | 角色 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/auth/login` | 匿名 | 登录，返回 `LoginVO`（含 `redirect`） |
| POST | `/api/auth/logout` | 登录 | 销毁 Session |
| GET | `/api/auth/me` | 登录 | 当前登录用户 |
| GET | `/api/terms` | 登录 | 学期列表 |
| GET | `/api/terms/current` | 登录 | 当前学期 |
| GET | `/api/classes` | 登录 | 班级列表 |
| GET | `/api/students` | 教师 | 分页：`keyword, page, size` |
| POST | `/api/students` | 教师 | 新增学生（同时建账号） |
| PUT | `/api/students/{id}` | 教师 | 修改学生 |
| DELETE | `/api/students/{id}` | 教师 | 逻辑删除学生 |
| GET | `/api/courses` | 教师 | 按学期列出课程 |
| GET | `/api/courses/{id}` | 教师 | 课程详情（含权重） |
| POST | `/api/courses` | 教师 | 新增课程 |
| PUT | `/api/courses/{id}` | 教师 | 修改课程（权重和必须为 1.00；已有成绩时禁止改权重，否则按当前权重重算总评与及格标志） |
| DELETE | `/api/courses/{id}` | 教师 | 删除课程（已有成绩则拒绝） |
| GET | `/api/scores` | 教师 | 分页：`courseId, termId, keyword, sort(sno\|totalAsc\|totalDesc), page, size` |
| GET | `/api/scores/entry` | 教师 | 录入明细：`courseId` |
| POST | `/api/scores/batch` | 教师 | 批量保存草稿 |
| POST | `/api/scores/submit` | 教师 | 提交成绩：`courseId` |
| POST | `/api/scores/unlock` | 教师 | 解锁成绩：`courseId` |
| GET | `/api/scores/my` | 学生 | 本人成绩：`termId` 可选 |
| GET | `/api/scores/export` | 教师 | 导出 CSV：`courseId` |
| GET | `/api/stats/course/{courseId}` | 教师 | 单课程统计 |
| GET | `/api/stats/class` | 教师 | 班级横向对比：`termId` 可选（默认当前学期） |
| GET | `/api/stats/my` | 学生 | 个人统计与排名：`termId` 可选 |

### 11.3 请求示例

```json
POST /api/scores/batch
{
  "courseId": 13,
  "rows": [
    { "studentId": 1, "usualScore": 88, "examScore": 92, "remark": "" },
    { "studentId": 2, "usualScore": 70, "examScore": 65, "remark": "缓考" }
  ]
}
```

---

## 12. 页面设计

| 路由 | 模板 | 角色 | 要素 |
| --- | --- | --- | --- |
| `/login` | `login.html` | 匿名 | 居中卡片、演示账号提示 |
| `/` | — | 登录 | 按角色重定向 |
| `/teacher/dashboard` | `teacher/dashboard.html` | 教师 | 5 个指标卡（学生数/课程数/平均分/及格率/待提交课程）+ 本学期课程概况表 |
| `/teacher/scores` | `teacher/scores.html` | 教师 | 学期/课程/关键字/排序筛选、可点表头排序、分页表、提交/解锁/导出；未选课程时操作按钮置灰禁用 |
| `/teacher/scores/entry` | `teacher/entry.html` | 教师 | 整班录入表格、分段筛选（全部/未录入/缺一项/不及格）、脏行标记、实时总评预览、底部吸底汇总条、键盘行移动与 Excel 粘贴；已提交时输入框与写操作按钮禁用 |
| `/teacher/stats` | `teacher/stats.html` | 教师 | 6 个指标卡（含口径说明）、五档分数段条形图（高分在上）、课程对比表（平均分迷你条） |
| `/teacher/students` | `teacher/students.html` | 教师 | 检索、分页、内联新增/编辑表单（每行 4 字段）、删除二次确认 |
| `/teacher/courses` | `teacher/courses.html` | 教师 | 学期筛选、课程表（学期列显示短码，悬停看全称）、内联表单、权重校验 |
| `/student/scores` | `student/scores.html` | 学生 | 学期筛选、平均分/及格门数/排名、成绩明细（含教师备注） |
| `/error` | `error.html` | 匿名 | 大号状态码 + 消息 + 返回入口 |

### 12.1 视觉与交互约定

**视觉**：白底卡片 + 1px 边框 + 单一主色 `#2563eb`；表头浅灰底、数字列右对齐并启用 `tabular-nums`；全部尺寸、颜色、圆角、阴影、动效时长集中在 `app.css` 顶部的 `:root` 令牌中（`--r-*` / `--sh-*` / `--t-fast|base|slow` / `--ease-out` / `--ease-in-out`）。

**动效规则**（只服务于状态反馈与空间连续，不做装饰）：

| 场景 | 处理 | 时长/曲线 |
| --- | --- | --- |
| 按钮按下 | `translateY(1px)`（不用 `scale`，避免缩小命中区导致边缘点击丢事件） | 100ms ease |
| 卡片首次入场 | `opacity + translateY(6px)`，指标卡按 `nth-child` 依次延迟 40ms | 260ms `--ease-out` |
| 顶栏滚动 | 滚动超过 4px 时加投影、隐去下边框 | 180ms `--ease-out` |
| 导航项 | 下划线 `scaleX(0)→1` | 180ms `--ease-out` |
| 条形图/进度条 | `[data-fill]` 由 `App.animateFills()` 双 `requestAnimationFrame` 从 0 过渡到目标宽度 | 420–480ms `--ease-out` |
| Toast | 入场上移淡入、出场下移淡出，最多 3 条，悬停暂停计时、点击关闭 | 180ms / 140ms |
| 确认框 | 遮罩淡入 + 卡片 `scale(.96)→1`（`transform-origin` 保持中心），Esc/Enter/Tab 焦点闭环 | 180ms `--ease-out` |
| 表单校验失败 | 输入框红边 + 行左侧红条，登录卡片 `nudge` 左右轻晃 | 320ms `--ease-in-out` |
| 骨架屏 | 表格加载态用 shimmer 占位行替代「加载中…」文本 | 1.25s linear 循环 |

所有悬浮态包在 `@media (hover: hover) and (pointer: fine)` 内，触屏不触发「粘住」的 hover；`prefers-reduced-motion: reduce` 下所有动画/过渡降为 0.01ms，条形图与进度条直接落位。

### 12.2 录入页生产力约定（对标 Excel / 教务系统）

| 能力 | 行为 |
| --- | --- |
| 键盘行移动 | `Enter` 跳到下一行同一列、`Shift+Enter` 回上一行，焦点自动选中原值便于覆盖 |
| 快捷保存 | `Ctrl/⌘ + Enter` 触发保存草稿 |
| Excel 粘贴 | 在「平时分」单元格粘贴两列文本（`\t`/`,`/`;`/换行分隔），按行向下填充平时分与期末分，非法值跳过并提示 |
| 只提交变更 | 提交时仅上送脏行；已录成绩禁止清空（后端 `@NotNull`），前端拦截并定位到具体行 |
| 实时校验 | 输入过程中即判断 0~100，越界行标红并提示，底部汇总条同步刷新已填人数/平均分/预计及格 |
| 离开保护 | 存在未保存修改时 `beforeunload` 弹原生确认 |
| 深链 | `/teacher/scores/entry?courseId=x` 支持跨学期：先按课程反查学期再切换，避免「请选择课程」空页面 |

**公共脚本**：`static/js/app.js` 提供 `App.api / toast / confirm / setBusy / skeletonRows / emptyRow / setProgress / animateFills / timeNow / debounce / qs / esc / money / percent / statusBadge / fillSelect`；页面统一「先绑定交互、再异步拉数据」，保证首屏点击不会因接口未返回而丢失。

**页面骨架**：所有内容页由 `fragments/layout.html` 输出 `head(title)`、`topbar`、`footer(note)` 三个片段；页脚贴合视口底部（`.container` 最小高度 + `margin-top:auto`），避免短页面结尾突兀。业务数据通过 `fetch` 调用 REST 后渲染，避免模板表达式与 Java 类型强耦合。

---

## 13. 安全设计

| 风险 | 措施 |
| --- | --- |
| 明文密码 | BCrypt 加盐散列；`PasswordConfig` 暴露 `BCryptPasswordEncoder` |
| 会话固定/超时 | 登录后写入 Session；`timeout: 30m`；Cookie `HttpOnly` |
| 未登录访问 | `LoginInterceptor` 拦截 `/**`，API 返回 401 JSON，页面 `302 → /login` |
| 越权访问 | `RoleInterceptor` 读取 `@RequireRole`（方法优先、类级兜底），API 返回 403 JSON，页面 403 |
| 学生越权查他人 | `/api/scores/my`、`/api/stats/my` 强制使用 `LoginUserHolder` 中的 `studentId` |
| SQL 注入 | 全部 `#{}` 参数化，动态排序用 `<choose>` 白名单 |
| 越权改成绩 | 写接口均标注 `@RequireRole(TEACHER)`；提交后写操作被 BR-06 阻断 |

白名单（`WebMvcConfig` 中的 `excludePathPatterns`）：`/login`、`/api/auth/login`、`/css/**`、`/js/**`、`/images/**`、`/favicon.ico`、`/error`、`/error/**`、`/swagger-ui/**`、`/swagger-ui.html`、`/v3/api-docs/**`。

---

## 14. 异常与日志

- 自定义 `BizException(code, message)`；控制器与服务不捕获，交由 `GlobalExceptionHandler` 统一转换。
- 参数校验：`MethodArgumentNotValidException` / `BindException` 取首个 `FieldError`，`rows[3].examScore` 转换为「第 4 行：examScore 必须在 0~100 之间」。
- 未预期异常：记录 `log.error` 全栈，对外返回「服务器内部错误，请联系管理员」。
- 审计：`tb_score_log` 记录 `CREATE/UPDATE/SUBMIT/UNLOCK`、操作人 ID 与姓名、新旧总评。
- 运行日志：`logging.level.com.example.banjiguanli=info`，`DataSeeder` 启动时输出初始化摘要。

---

## 15. 测试方案

### 15.1 自动化测试

| 文件 | 覆盖 |
| --- | --- |
| `ScoreCalculatorTest` | 30/70 加权、四舍五入、默认权重、及格边界 60.0/59.9 |
| `SmokeTest` | 登录页渲染、未登录跳转与 401、教师 6 页面 200、基础接口数据、课程统计与录入明细一致、班级统计状态覆盖、草稿保存、101 分拒绝、学生仅见本人、学生越权 403、课程不存在 404、错误密码 401 业务码 |

执行：`mvn test`（测试 profile 使用 H2 内存库 `jdbc:h2:mem:smoke`，每次运行重新建表并生成演示数据）。

### 15.2 验收用例

| 编号 | 场景 | 期望 |
| --- | --- | --- |
| AC-01 | 教师登录 | 跳转 `/teacher/dashboard`，指标卡有值 |
| AC-02 | 学生登录 | 跳转 `/student/scores`，仅见本人成绩 |
| AC-03 | 未登录直接访问教师页 | 302 跳 `/login` |
| AC-04 | 学生手输 `/teacher/scores` | 403 页面 |
| AC-05 | 录入一门新课成绩并保存 | 状态「草稿」，总评 = 加权值 |
| AC-06 | 提交成绩后用学生账号查看 | 该课程可见，其他未提交课程不可见 |
| AC-07 | 解锁后学生查看 | 该课程消失，状态回到草稿 |
| AC-08 | 录入 101 分 | 提示「第 N 行：examScore 必须在 0~100 之间」 |
| AC-09 | 课程统计页 | 平均分/及格率与成绩表手工核算一致（±0.01） |
| AC-10 | 学生成绩页 | 平均分、及格门数、排名与班级对比一致 |
| AC-11 | 导出 CSV | Excel 打开中文不乱码，行数与班级人数一致 |
| AC-12 | 已有成绩的课程改权重 | 提示「该课程已有成绩，不能修改权重」 |

可复现的 HTTP 冒烟脚本见 `scripts/smoke-test.ps1`（48 个检查点），实测记录见 `docs/冒烟测试.md`。

---

## 16. 演示数据方案

由 `init/DataSeeder` 在应用启动时生成（检测到 `sys_user` 已有数据则跳过）：

| 数据 | 规模 | 说明 |
| --- | --- | --- |
| 班级 | 1 | `4A` / 2024级计算机科学与技术4A班 / 计算机学院 / 班主任王建国 |
| 教师 | 1 | `teacher` / `123456` |
| 学生 | 42 | 学号 `20241010001` ~ `20241010042`，账号=学号，密码 `123456` |
| 学期 | 3 | 2025-2026-1、2025-2026-2、2026-2027-1（当前学期为后者） |
| 课程 | 18 | 每学期 6 门，权重统一 0.30 / 0.70，满分 100，及格 60 |
| 成绩 | 672 | 第一、二学期全量 `SUBMITTED`；当前学期前 3 门 `SUBMITTED`、第 4 门 `DRAFT`、后 2 门未录入 |

成绩生成使用固定种子 `Random(20261103L)`：先为每名学生分配稳定的「能力值」（含 7 个极端个体：3 名不及格边缘、3 名 90+、1 名 47 分），再叠加课程难度与噪声，因此每次重建数据结果一致，便于演示与答辩复现。

---

## 17. 部署与运行

| 场景 | 命令 | 说明 |
| --- | --- | --- |
| 默认（H2 文件库） | `mvn spring-boot:run` | 数据文件 `./data/grade4a.mv.db`，首次启动自动建表 + 播种 |
| 指定 H2 | `mvn spring-boot:run -Dspring-boot.run.profiles=h2` | 同上 |
| MySQL | `mvn spring-boot:run -Dspring-boot.run.profiles=mysql` | 需先建库 `banjiguanli`（`utf8mb4`），账号 root/123456 见 `application-mysql.yml` |
| 打包 | `mvn clean package` | 产物 `target/banjiguanli-1.0.0.jar`，`java -jar` 启动 |
| 接口文档 | `http://localhost:8080/swagger-ui.html` | springdoc 自动生成，白名单放行，匿名可访问 |

环境要求：JDK 17（`JAVA_HOME` 指向 17，勿用 JDK 21+ 以外的非 LTS）、Maven 3.8+、端口 8080 可用。

---

## 18. 里程碑

| 阶段 | 内容 | 状态 |
| --- | --- | --- |
| P0 | 技术选型 + SDD 评审 | 已完成 |
| P1 | 工程骨架、配置、DDL、公共组件 | 已完成 |
| P2 | 实体/Mapper/统计 SQL | 已完成 |
| P3 | 服务层与业务规则（含权限、状态机） | 已完成 |
| P4 | REST 接口 + 演示数据 | 已完成 |
| P5 | Thymeleaf 页面与样式 | 已完成 |
| P6 | 单元测试 + 冒烟测试 + 文档 | 已完成 |

---

## 19. 风险与演进

| 风险 | 影响 | 应对 |
| --- | --- | --- |
| 本机 JDK 默认 26 | Spring Boot 3.2.5 无法运行 | 通过 `maven.compiler.release=17` 约束编译，运行需切换 JDK 17 |
| 无 MySQL 服务 | 无法演示 MySQL 版本 | 默认 H2 文件库；MySQL 版本通过 profile 一键切换 |
| 成绩数据被误改 | 历史总评失真 | 提交/解锁状态机 + 审计日志 + 已提交禁止直改 |
| 单班硬编码规模 | 扩展多班需改动 | `tb_course.class_id`、`tb_student.class_id` 已预留，多班只需增加班级数据 |
| 跨库语法差异 | H2 与 MySQL 统计结果不一致 | 双方言 DDL + 统一 `*100.0` / `CASE WHEN` 写法，冒烟覆盖一致性 |

后续可演进：Excel 导入导出、教师多课程权限细分、学期归档只读、ECharts 可视化、操作日志查询页。

---

## 附录 A：关键实现约定

1. `LoginUserHolder` 使用 `ThreadLocal`，由 `LoginInterceptor.afterCompletion` 清理，服务层可安全读取当前用户。
2. `@RequireRole` 支持逗号分隔多角色（如 `"TEACHER,STUDENT"`），方法级优先于类级。
3. `Result.ok(String message, T data)` 用于带提示语的成功返回；`Result.error(code, message)` 仅由异常处理器调用。
4. 前端 `App.api()` 统一处理：401 → 跳登录；403 → 抛「没有访问权限」；`code !== 200` → 抛 `message`。
5. 所有金额/分数展示走 `App.money(value, digits)`，空值显示「-」。

## 附录 B：与初版 SDD（v1.0）的差异

| 项 | 初版 | 实现版 | 原因 |
| --- | --- | --- | --- |
| 演示数据 | `db/*/data.sql` 静态插入 | `init/DataSeeder` 程序生成 | 672 条成绩手写 SQL 易错且难维护；固定种子同样可复现 |
| 分数段图表 | ECharts | CSS 条形图 + `data-fill` 过渡 | 遵循「实用简洁」要求，减少前端依赖与体积 |
| 页面交互 | 无动效、原生 `confirm`/`alert` | 统一动效令牌 + 自定义确认框 + Toast 队列 + 骨架屏 + 键盘/粘贴录入 | 对齐成绩录入类工具的生产力习惯，同时保持克制 |
| 角色校验 | 路径前缀匹配 | `@RequireRole` 注解 + 拦截器 | 路径前缀无法覆盖 REST 接口，存在学生越权风险 |
| 权限异常返回 | 统一 200 | 拦截器直接返回 401/403 HTTP 状态 | 便于前端区分「未登录」与「无权限」 |
| 课程统计除零 | 未定义 | `CASE WHEN COUNT=0 THEN 0` | H2 在聚合为空时报除零异常 |
