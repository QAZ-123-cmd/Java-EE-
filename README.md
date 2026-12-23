# ClassScoreHub 班级学生成绩管理系统

Java EE 课程设计作业：老师录成绩，学生查分数，自动算平均分和及格率。

- **老师端**：班级概览、整班成绩录入（填完一键保存，重复保存自动覆盖）、单科统计（平均分/及格率/最高分/最低分/分数段柱状图）
- **学生端**：本人成绩单、各科班级平均分对比、班级排名
- **公共**：登录/退出、未登录自动跳登录页、学生不能进老师页面

技术：Spring Boot 3.3.5 + Spring MVC + Spring Data JPA + Thymeleaf + H2 内嵌数据库（**不用装 MySQL，启动自动建库**）。

详细技术文档见 [项目说明.md](项目说明.md)。

---

## 30 秒跑起来

**环境要求：JDK 17 以上、Maven 3.6+（第一次构建要联网下依赖）**

```bash
mvn spring-boot:run
```

然后浏览器打开 <http://localhost:8088>（会自动跳到登录页）。

**演示账号（密码都是 123456）**：

| 角色 | 账号 | 姓名 |
|---|---|---|
| 老师 | T1001 | 王建国 |
| 学生 | 2021010101 | 张伟（计算机2101） |

演示数据：2 个班、每班 6 人、4 门课。"操作系统"没录成绩，正好用来演示录入功能。

---

## 目录速览

```
ClassScoreHub
├─ pom.xml              依赖配置
├─ 项目说明.md           详细文档
└─ src/main
   ├─ java/edu/classscore
   │  ├─ ClassScoreHubApplication.java   主类，跑这个启动
   │  ├─ config/         拦截器配置
   │  ├─ web/            控制器（登录/老师/学生）
   │  ├─ service/        业务逻辑（算平均分及格率）
   │  ├─ repo/           数据库接口
   │  └─ domain/         实体类
   └─ resources
      ├─ application.yml  端口、数据库配置
      ├─ schema.sql       建表
      ├─ data.sql         演示数据
      ├─ templates/       页面
      └─ static/css/      样式
```

> 数据库文件会生成在 `data/` 目录，已加入 .gitignore，不用管。
