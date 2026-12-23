# ClassScoreHub 班级学生成绩管理系统

基于 **Spring Boot 3 + Spring MVC + Spring Data JPA + Thymeleaf + H2** 的班级成绩管理小系统，
覆盖课程设计要求的三项核心功能：**教师录入成绩、学生查询成绩、按班级/科目统计平均分与及格率**。

> 与早期的 Servlet + JSP + 手写 DAO 版本相比，本项目采用前后端一体的 Spring Boot 架构：
> 控制器只做参数绑定，业务集中在 `ScoreService`，数据访问由 JPA Repository 自动实现，
> 统计页通过 `fetch` 调用 `/api/stats` 返回的 JSON 动态绘图，数据库使用内嵌 H2（免安装 MySQL，开箱即用）。

## 一、技术栈

| 层次 | 选型 | 说明 |
|---|---|---|
| 运行环境 | JDK 17+、Spring Boot 3.3.5 | 内置 Tomcat 10，打包即可运行 |
| 控制层 | Spring MVC（`@Controller` / `@RestController`） | REST 风格 URL，GET 查询、POST 提交 |
| 视图层 | Thymeleaf + 原生 CSS/JS | 模板片段复用导航栏；统计图用 `fetch` + DOM 绘制，不依赖任何前端框架 |
| 业务层 | `ScoreService` | 录入、统计、排名等规则集中在此，便于测试与复用 |
| 持久层 | Spring Data JPA（Hibernate 6） | 4 个 Repository 接口，方法名即查询 |
| 数据库 | H2（文件模式，MySQL 兼容） | `./data/classscore.mv.db`，启动时自动执行 `schema.sql` / `data.sql` |

## 二、功能清单

### 教师端（工号登录）
1. **班级概览**：按学期展示各班人数、总平均分、及格率，并给出全年级平均分。
2. **成绩录入**：选择「班级 + 课程 + 学期」后列出整班学生，表格内直接填分（0~100），
   一次提交批量保存；同一学生同一课程再次保存即覆盖，清空输入框保存即删除该条成绩。
3. **单科统计**：平均分、及格率、最高分、最低分、五个分数段人数（含柱状图）与学生明细。

### 学生端（学号登录）
4. **我的成绩**：各科分数、学分、班级平均分、班级及格率，以及个人总分、班级排名、
   班级平均总分对比；未录入的科目显示“未录入”。

### 公共
5. 登录 / 退出（Session 保存登录态），`LoginInterceptor` 做登录校验与角色隔离：
   未登录访问业务页跳转登录页，学生访问教师页面自动跳回学生首页。

## 三、演示账号（密码均为 `123456`）

| 角色 | 账号 | 姓名 | 说明 |
|---|---|---|---|
| 教师 | T1001 | 王建国 | 可录入、查看全部班级 |
| 教师 | T1002 | 李慧敏 | 同上 |
| 学生 | 2021010101 | 张伟 | 计算机2101 |
| 学生 | 2021020103 | 郑凯 | 计算机2102 |

演示数据：2 个班级各 6 名学生、4 门课程（Java EE、数据库原理、数据结构、操作系统），
其中“操作系统”尚未录入成绩，可用于演示录入流程。

## 四、运行方式

```bash
# 方式一：Maven 直接运行
mvn spring-boot:run

# 方式二：打包后运行
mvn -DskipTests package
java -jar target/ClassScoreHub-1.0.0.jar

# 方式三：IDEA 中运行 ClassScoreHubApplication
```

启动后访问 <http://localhost:8088/login>。
首次启动会自动在项目根目录创建 `data/` 目录并生成 H2 数据库文件，不会污染源码目录。

## 五、目录结构

```
ClassScoreHub
├─ pom.xml
├─ README.md
└─ src/main
   ├─ java/edu/classscore
   │  ├─ ClassScoreHubApplication.java     启动类
   │  ├─ config/WebMvcConfig.java          拦截器注册、首页跳转
   │  ├─ web/                              控制器与登录拦截
   │  │  ├─ AuthController.java            登录/退出
   │  │  ├─ TeacherController.java         概览、录入、统计
   │  │  ├─ StudentController.java         学生成绩单
   │  │  ├─ StatsApiController.java        /api/stats 统计接口
   │  │  ├─ LoginInterceptor.java          登录与角色校验
   │  │  └─ LoginUser.java                 会话对象
   │  ├─ service/ScoreService.java         成绩业务与统计规则
   │  ├─ service/Views.java                页面展示用 record
   │  ├─ domain/                           Teacher / Student / Subject / ScoreRecord
   │  └─ repo/                             4 个 JPA Repository
   └─ resources
      ├─ application.yml                   端口、数据源、JPA 配置
      ├─ schema.sql                        建表脚本
      ├─ data.sql                          演示数据（MERGE，可重复执行）
      ├─ templates/                        login / teacher/* / student/* / frag
      └─ static/css/site.css               全站样式
```

## 六、数据库设计

| 表 | 说明 | 关键字段 |
|---|---|---|
| `t_teacher` | 教师 | `tno`（工号，唯一）、`name`、`pwd` |
| `t_student` | 学生 | `sno`（学号，唯一）、`name`、`class_name`、`pwd` |
| `t_subject` | 课程 | `code`（课程代码，唯一）、`name`、`credit` |
| `t_score` | 成绩 | `student_id`、`subject_id`、`term`、`score`，`(student_id, subject_id, term)` 唯一 |

成绩表采用“唯一约束 + 新增或更新”的方式写入：录入时先按三元组查找，
存在则更新分数与 `updated_at`，不存在则插入，避免同一科目重复记录。

## 七、统计口径

- **平均分**：该范围内所有已录入成绩的算术平均（未录入的 NULL 不参与计算）。
- **及格率**：成绩 ≥ 60 的记录数 ÷ 已录入记录数 × 100%。
- **班级排名**：按学生本学期已录入成绩的总分降序排名，同分并列，未录入学生排在末尾。

## 八、HTTP 接口一览

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/login` | 登录页 |
| POST | `/login` | 登录（`role`、`account`、`pwd`） |
| GET | `/logout` | 退出登录 |
| GET | `/teacher/home?term=` | 班级概览 |
| GET | `/teacher/grade?className=&subjectId=&term=` | 成绩录入页 |
| POST | `/teacher/grade/save` | 批量保存（`s_学生ID=分数`） |
| GET | `/teacher/stats?className=&subjectId=&term=` | 单科统计页 |
| GET | `/student/home` | 学生成绩单 |
| GET | `/api/stats?className=&subjectId=&term=` | 统计 JSON（概览 + 分数段分布） |

`/api/stats` 返回示例：

```json
{"className":"计算机2101","subjectName":"Java EE 企业级开发","term":"2025-2026-1",
 "count":6,"avg":71.7,"passRate":66.7,"max":92.0,"min":45.0,
 "buckets":[2,0,2,1,1],"labels":["不及格(<60)","60-69","70-79","80-89","90-100"]}
```

## 九、已验证的功能点

| 场景 | 结果 |
|---|---|
| 教师 T1001 登录 | 302 跳转 `/teacher/home`，概览页正常显示两个班级 |
| 打开录入页（计算机2101 + Java EE） | 返回 200，表格回显已有分数（如张伟 88.0） |
| 将张伟分数改为 60 并保存 | 302 重定向后，统计接口平均分由 71.7 变为 67.0，分数段分布同步变化 |
| 学生 2021010101 登录 | 跳转 `/student/home`，成绩单显示姓名、各科成绩、班级排名 |
| 未登录访问 `/teacher/home` | 重定向到 `/login` |
