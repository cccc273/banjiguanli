# 4A 班级学生成绩管理

JavaEE 课程期末作业：面向「4A 班级」的学生成绩管理模块，覆盖教师录入成绩、学生查询成绩、平均分与及格率统计。

- 设计文档：[docs/SDD.md](docs/SDD.md)
- 冒烟测试：[docs/冒烟测试.md](docs/冒烟测试.md)

## 技术栈

| 层 | 选型 |
| --- | --- |
| 运行时 | JDK 17 |
| 构建 | Maven 3.8+ |
| 后端 | Spring Boot 3.2.5、Spring MVC、Bean Validation |
| 持久层 | MyBatis-Plus 3.5.5（XML 承载统计 SQL） |
| 数据库 | 默认 H2 2.2.224 文件库（`MODE=MySQL`），可切 MySQL 8 |
| 模板 | Thymeleaf 3.1 |
| 前端 | 原生 HTML/CSS/ES6（无框架、无构建） |
| 安全 | Session + BCrypt + 拦截器 + `@RequireRole` |
| 文档 | springdoc-openapi 2.3.0 |
| 测试 | JUnit 5、MockMvc、H2 内存库 |

## 快速开始

```powershell
# 1. 指定 JDK 17（本项目不使用 JDK 21+，Spring Boot 3.2.5 不支持 JDK 26）
$env:JAVA_HOME = 'D:\jdk17'
$env:Path = "D:\jdk17\bin;$env:Path"

# 2. 启动（默认 H2 文件库，首次启动自动建表 + 生成演示数据）
& 'D:\Maven\apache-maven-3.9.13\bin\mvn.cmd' spring-boot:run
```

浏览器打开 <http://localhost:8080>，会跳转到登录页。

### 演示账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 教师 | `teacher` | `123456` |
| 学生 | `20241010001` ~ `20241010042` | `123456` |

### 演示数据

启动时 `DataSeeder` 自动生成（已有数据则跳过）：

- 1 个班级：`4A` / 2024级计算机科学与技术4A班
- 42 名学生，3 个学期，18 门课程
- 672 条成绩记录：历史学期全部「已提交」，当前学期 3 门已提交、1 门草稿、2 门未录入
- 成绩用固定随机种子生成，每次重建结果一致，可直接用于答辩演示

## 切换数据库

默认使用 H2 文件库，数据文件位于 `./data/grade4a.mv.db`（已在 `.gitignore` 中忽略）。

### 使用 MySQL

1. 创建数据库：

```sql
CREATE DATABASE banjiguanli DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

2. 按需修改 `src/main/resources/application-mysql.yml` 中的账号密码（默认 `root` / `123456`）。

3. 以 mysql profile 启动：

```powershell
& 'D:\Maven\apache-maven-3.9.13\bin\mvn.cmd' spring-boot:run '-Dspring-boot.run.profiles=mysql'
```

## 主要功能

| 角色 | 功能 |
| --- | --- |
| 教师 | 教学概览、成绩批量录入（实时预览总评、键盘行移动、Excel 粘贴）、保存草稿、提交、解锁、成绩查询与排序、导出 CSV、课程统计与分数段分布、学生名单维护、课程维护 |
| 学生 | 按学期查询本人已提交成绩（含教师备注）、学期平均分、及格门数、班级排名 |
| 通用 | 登录/登出、角色隔离、统一异常提示、Swagger 接口文档 |

成绩规则：总评 = 平时分 × 30% + 期末分 × 70%（权重按课程可配，和为 1.00），四舍五入保留 1 位小数，60 分及格。
成绩状态：`DRAFT` 草稿（可改）→ `SUBMITTED` 已提交（只读，需解锁）；学生只能看到已提交成绩。

## 界面与交互

UI 遵循「实用简洁 + 克制动效」：白底卡片、1px 边框、单一主色，动效只用于反馈与空间连续。

| 能力 | 说明 |
| --- | --- |
| 设计令牌 | 颜色/圆角/阴影/动效时长集中在 `app.css` 的 `:root`，改一处即全局生效 |
| 微动效 | 按钮按下 1px 位移、卡片入场 260ms、导航下划线、顶栏滚动投影、条形图从 0 增长、Toast 入/出场，均 ≤300ms 且可中断 |
| 录入生产力 | `Enter`/`Shift+Enter` 上下行移动、`Ctrl+Enter` 保存、从 Excel 复制两列直接粘贴、脏行追踪、只提交变更行、实时 0~100 校验 |
| 反馈与容错 | 自定义确认框（Esc/Enter/Tab 焦点闭环）、Toast 队列（最多 3 条）、骨架屏加载态、空状态引导、按钮 loading 与禁用态 |
| 无障碍与设备 | 键盘焦点环、`prefers-reduced-motion` 全降级、hover 仅桌面生效、860/520 两档响应式、打印隐藏操作列 |

键盘与粘贴的完整约定见 [docs/SDD.md](docs/SDD.md) §12.2；动效参数表见 §12.1。

## 工程结构

```
src/main/java/com/example/banjiguanli/
├── common/       # 统一返回体、错误码、常量、业务异常、全局异常处理、登录上下文
├── config/       # 密码编码器、MyBatis-Plus 分页、拦截器注册
├── interceptor/  # 登录拦截器、角色拦截器
├── controller/   # REST 接口 + 页面路由
├── service/      # 业务接口与实现（事务、状态机、数据隔离）
├── mapper/       # MyBatis-Plus Mapper（统计 SQL 见 resources/mapper）
├── entity/       # 7 张表的实体
├── dto/ vo/      # 入参表单与出参视图
├── util/         # ScoreCalculator（加权与及格判定）
└── init/         # DataSeeder 演示数据
```

## 接口文档

启动后访问 <http://localhost:8080/swagger-ui.html>（springdoc 自动生成，已加入拦截器白名单，无需登录即可查看）。

统一返回体：

```json
{ "code": 200, "message": "ok", "data": {}, "timestamp": "2026-11-03 10:00:00" }
```

`code` 约定：200 成功、400 参数/业务校验、401 未登录、403 无权限、404 不存在、409 状态冲突、500 服务器异常。

## 测试

```powershell
$env:JAVA_HOME = 'D:\jdk17'
& 'D:\Maven\apache-maven-3.9.13\bin\mvn.cmd' test
```

- `ScoreCalculatorTest`：加权计算、四舍五入、默认权重、及格边界
- `SmokeTest`：页面渲染、登录与越权、接口数据、统计一致性、参数校验、学生数据隔离

测试使用 `jdbc:h2:mem:smoke` 内存库，不会影响本地 `data/` 下的演示数据。

### HTTP 冒烟脚本（48 个检查点）

应用启动后另开终端执行，脚本自建 Cookie 会话，覆盖登录/权限/录入/提交/解锁/统计一致性/导出/登出：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\smoke-test.ps1 -BaseUrl http://localhost:8080
```

最近一次实测：`mvn test` 16/16、脚本 48/48 通过，详见 [docs/冒烟测试.md](docs/冒烟测试.md)。

## 常见问题

| 现象 | 原因与处理 |
| --- | --- |
| 启动报 `Unsupported class file major version` 或字节码版本错误 | 当前 JDK 不是 17。设置 `JAVA_HOME` 指向 JDK 17 后重开终端 |
| 端口 8080 被占用 | 修改 `application.yml` 的 `server.port`，或用 `--server.port=8081` 启动 |
| 想重置演示数据 | 停止应用后删除项目下的 `data/` 目录，再次启动会自动重建 |
| 页面 302 跳到登录页 | Session 过期（30 分钟）或未登录，重新登录即可 |
| MySQL 启动失败 | 检查库是否已创建、账号密码是否与 `application-mysql.yml` 一致 |
