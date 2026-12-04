# 学生信息管理系统

《计算机系统综合开发实训》自选题目项目，基于 Spring Boot 2.7 + MyBatis + Thymeleaf + MySQL 8 实现，数据库由 Navicat 管理，工程可直接用 IntelliJ IDEA 打开运行。

## 一、技术栈

| 层次 | 技术选型 | 版本 |
|---|---|---|
| 运行环境 | JDK | 1.8 |
| 构建工具 | Maven | 3.6+ |
| 主控框架 | Spring Boot | 2.7.18 |
| 持久层 | MyBatis | 2.3.2（XML 映射） |
| 视图层 | Thymeleaf 3 + 原生 CSS | 3.0 |
| 数据库 | MySQL | 5.7 / 8.0 |
| 连接池 | HikariCP | 随 Spring Boot |

## 二、功能模块（共 9 个）

| 序号 | 模块 | 主要功能 |
|---|---|---|
| 1 | 登录与权限 | 账号密码登录（MD5）、Session 会话、三级角色（管理员 / 教师 / 学生）、拦截器按角色控制可访问路径 |
| 2 | 数据概览 | 学生数、教师数、班级数、课程数、选课数、成绩数、平均分、及格率，班级人数分布、成绩分段分布、课程平均分可视化 |
| 3 | 学生管理 | 学生信息增删改查、按学号/姓名/电话模糊检索、按班级筛选、分页、CSV 导出 |
| 4 | 班级管理 | 班级增删改查、关联班主任、统计班级在册人数、有学生的班级禁止删除 |
| 5 | 教师管理 | 教师增删改查、职称/院系维护、统计承担课程数 |
| 6 | 课程管理 | 课程增删改查、学分/学时/类型/容量、指定任课教师、显示已选人数 |
| 7 | 选课管理 | 管理员代学生选课、选课记录查询与删除、容量校验、重复选课校验 |
| 8 | 成绩管理 | 按课程批量录入平时/期末成绩、自动计算总评（30% + 70%）、等级判定、成绩查询与删除 |
| 9 | 操作日志 | 拦截所有 POST 请求自动记录操作人、路径、参数、IP、时间，支持检索与清空 |

学生角色登录后进入个人视图：我的选课（选课 / 退课）、我的成绩（学分、平均分、平均绩点）。

## 三、数据库设计（8 张表）

| 表名 | 说明 | 关键关系 |
|---|---|---|
| sys_user | 系统用户 | ref_id 关联教师或学生 |
| teacher | 教师 | — |
| class_info | 班级 | teacher_id → teacher |
| student | 学生 | class_id → class_info |
| course | 课程 | teacher_id → teacher |
| course_selection | 选课 | student_id / course_id，唯一键防重复选课 |
| score | 成绩 | student_id / course_id，唯一键防重复录入 |
| sys_log | 操作日志 | — |

建库脚本：`sql/student_info_system.sql`（含 8 张表、6 名教师、4 个班级、12 名学生、8 门课程、44 条选课、34 条成绩、5 个登录账号）。

## 四、运行步骤

### 1. 导入数据库（Navicat）

1. 打开 Navicat，连接本机 MySQL（默认 root / 123456）。
2. 右键连接 → 「运行 SQL 文件」，选择 `sql/student_info_system.sql`，编码选 UTF-8。
3. 执行完成后刷新，可见 `student_info_system` 库及 8 张表。

### 2. 修改数据库密码（如需）

打开 `src/main/resources/application.yml`，修改：

```yaml
spring:
  datasource:
    username: root
    password: "123456"
```

### 3. IDEA 启动

1. `File → Open` 选择本项目根目录（含 `pom.xml` 的文件夹），等待 Maven 依赖下载完成。
2. `File → Project Structure → Project`，SDK 选择 JDK 1.8，Language level 选 8。
3. 打开 `src/main/java/com/example/sms/SmsApplication.java`，点击 `main` 方法左侧绿色箭头运行。
4. 控制台出现 `Started SmsApplication` 后，浏览器访问 <http://localhost:8080/login>。

## 五、默认账号

| 角色 | 账号 | 密码 | 说明 |
|---|---|---|---|
| 管理员 | admin | admin123 | 全部模块 |
| 教师 | t001 / t002 | 123456 | 除教师管理、操作日志外的业务模块 |
| 学生 | S2023001 / S2023002 | 123456 | 仅个人选课与成绩 |

## 六、接口分组（37 个请求入口）

| 分组 | 路径前缀 | 数量 | 说明 |
|---|---|---|---|
| 认证 | /login、/logout、/forbidden | 4 | 登录页、登录提交、退出、无权限页 |
| 概览 | /、/index | 2 | 首页跳转与数据概览 |
| 学生 | /student/** | 4 | 列表、保存、删除、导出 |
| 班级 | /class/** | 3 | 列表、保存、删除 |
| 教师 | /teacher/** | 3 | 列表、保存、删除 |
| 课程 | /course/** | 3 | 列表、保存、删除 |
| 选课 | /selection/** | 3 | 列表、代选、删除 |
| 成绩 | /score/** | 4 | 列表、录入页、批量保存、删除 |
| 个人 | /my/** | 4 | 我的选课、选课、退课、我的成绩 |
| 日志 | /log/** | 2 | 列表、清空 |

## 七、目录结构

```
学生信息管理系统
├── pom.xml
├── sql/student_info_system.sql        建库建表与初始化数据
└── src/main
    ├── java/com/example/sms
    │   ├── SmsApplication.java        启动类
    │   ├── common/                    分页、业务异常、统计对象
    │   ├── config/                    登录拦截器、日志拦截器、全局异常处理
    │   ├── controller/                9 个控制器
    │   ├── entity/                    8 个实体
    │   ├── mapper/                    8 个 Mapper 接口
    │   └── service/                   8 个业务类
    └── resources
        ├── application.yml            端口、数据源、MyBatis 配置
        ├── mapper/*.xml               8 个 SQL 映射文件
        ├── static/css/app.css         页面样式
        └── templates/                 Thymeleaf 页面（登录、概览、各模块、错误页）
```

## 八、常见问题

| 现象 | 原因与处理 |
|---|---|
| 启动报 `Access denied for user 'root'` | `application.yml` 中的密码与本机 MySQL 不一致，改成自己的密码 |
| 启动报 `Unknown database` | 未执行建库脚本，先在 Navicat 中运行 `sql/student_info_system.sql` |
| 8080 端口被占用 | 修改 `application.yml` 中 `server.port`，或结束占用进程 |
| 页面中文乱码 | 浏览器编码设为 UTF-8；数据库字符集为 utf8mb4 |
| 登录提示账号不存在 | 确认已执行脚本末尾的 `sys_user` 初始化语句 |