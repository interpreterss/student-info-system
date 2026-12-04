-- ============================================================
-- 学生信息管理系统 数据库脚本
-- 数据库：MySQL 8.0  字符集：utf8mb4
-- 使用方式：Navicat 中新建连接 -> 运行 SQL 文件
-- 默认账号：admin / admin123（管理员）
--          t001 / 123456   （教师 张伟）
--          S2023001 / 123456（学生 王小明）
-- ============================================================

CREATE DATABASE IF NOT EXISTS student_info_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE student_info_system;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS sys_log;
DROP TABLE IF EXISTS score;
DROP TABLE IF EXISTS course_selection;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS class_info;
DROP TABLE IF EXISTS teacher;
DROP TABLE IF EXISTS sys_user;

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------
-- 1. 系统用户表
-- ----------------------------
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(64)  NOT NULL COMMENT '登录密码（MD5）',
    real_name   VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    role        VARCHAR(20)  NOT NULL COMMENT '角色 ADMIN/TEACHER/STUDENT',
    ref_id      BIGINT       DEFAULT NULL COMMENT '关联教师或学生ID',
    status      TINYINT      DEFAULT 1 COMMENT '1启用 0停用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统用户表';

-- ----------------------------
-- 2. 教师表
-- ----------------------------
CREATE TABLE teacher (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    teacher_no  VARCHAR(20) NOT NULL COMMENT '工号',
    name        VARCHAR(50) NOT NULL COMMENT '姓名',
    gender      VARCHAR(4)  DEFAULT '男' COMMENT '性别',
    title       VARCHAR(20) DEFAULT NULL COMMENT '职称',
    phone       VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    email       VARCHAR(50) DEFAULT NULL COMMENT '邮箱',
    dept        VARCHAR(50) DEFAULT NULL COMMENT '所属院系',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_teacher_no (teacher_no)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '教师表';

-- ----------------------------
-- 3. 班级表
-- ----------------------------
CREATE TABLE class_info (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    class_no    VARCHAR(20) NOT NULL COMMENT '班级编号',
    class_name  VARCHAR(50) NOT NULL COMMENT '班级名称',
    major       VARCHAR(50) DEFAULT NULL COMMENT '专业',
    grade       VARCHAR(10) DEFAULT NULL COMMENT '年级',
    teacher_id  BIGINT      DEFAULT NULL COMMENT '班主任ID',
    remark      VARCHAR(200) DEFAULT NULL COMMENT '备注',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_class_no (class_no),
    KEY idx_class_teacher (teacher_id),
    CONSTRAINT fk_class_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (id) ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '班级表';

-- ----------------------------
-- 4. 学生表
-- ----------------------------
CREATE TABLE student (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    student_no  VARCHAR(20) NOT NULL COMMENT '学号',
    name        VARCHAR(50) NOT NULL COMMENT '姓名',
    gender      VARCHAR(4)  DEFAULT '男' COMMENT '性别',
    birthday    DATE        DEFAULT NULL COMMENT '出生日期',
    phone       VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    email       VARCHAR(50) DEFAULT NULL COMMENT '邮箱',
    class_id    BIGINT      DEFAULT NULL COMMENT '班级ID',
    enroll_date DATE        DEFAULT NULL COMMENT '入学日期',
    status      TINYINT     DEFAULT 1 COMMENT '1在读 0离校',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_no (student_no),
    KEY idx_student_class (class_id),
    CONSTRAINT fk_student_class FOREIGN KEY (class_id) REFERENCES class_info (id) ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学生表';

-- ----------------------------
-- 5. 课程表
-- ----------------------------
CREATE TABLE course (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    course_no   VARCHAR(20)  NOT NULL COMMENT '课程编号',
    course_name VARCHAR(50)  NOT NULL COMMENT '课程名称',
    credit      DECIMAL(3,1) DEFAULT 2.0 COMMENT '学分',
    hours       INT          DEFAULT 32 COMMENT '学时',
    course_type VARCHAR(10)  DEFAULT '必修' COMMENT '课程类型',
    teacher_id  BIGINT       DEFAULT NULL COMMENT '任课教师ID',
    semester    VARCHAR(20)  DEFAULT NULL COMMENT '开课学期',
    capacity    INT          DEFAULT 60 COMMENT '容量',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_no (course_no),
    KEY idx_course_teacher (teacher_id),
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (id) ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '课程表';

-- ----------------------------
-- 6. 选课表
-- ----------------------------
CREATE TABLE course_selection (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    student_id  BIGINT   NOT NULL COMMENT '学生ID',
    course_id   BIGINT   NOT NULL COMMENT '课程ID',
    select_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_course (student_id, course_id),
    KEY idx_selection_course (course_id),
    CONSTRAINT fk_selection_student FOREIGN KEY (student_id) REFERENCES student (id) ON DELETE CASCADE,
    CONSTRAINT fk_selection_course FOREIGN KEY (course_id) REFERENCES course (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '选课表';

-- ----------------------------
-- 7. 成绩表
-- ----------------------------
CREATE TABLE score (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    student_id  BIGINT       NOT NULL COMMENT '学生ID',
    course_id   BIGINT       NOT NULL COMMENT '课程ID',
    usual_score DECIMAL(5,1) DEFAULT 0 COMMENT '平时成绩',
    exam_score  DECIMAL(5,1) DEFAULT 0 COMMENT '期末成绩',
    total_score DECIMAL(5,1) DEFAULT 0 COMMENT '总评成绩',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_score_student_course (student_id, course_id),
    KEY idx_score_course (course_id),
    CONSTRAINT fk_score_student FOREIGN KEY (student_id) REFERENCES student (id) ON DELETE CASCADE,
    CONSTRAINT fk_score_course FOREIGN KEY (course_id) REFERENCES course (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '成绩表';

-- ----------------------------
-- 8. 操作日志表
-- ----------------------------
CREATE TABLE sys_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  DEFAULT NULL COMMENT '操作人',
    operation   VARCHAR(200) DEFAULT NULL COMMENT '操作内容',
    method      VARCHAR(10)  DEFAULT NULL COMMENT '请求方式',
    params      VARCHAR(500) DEFAULT NULL COMMENT '请求参数',
    ip          VARCHAR(50)  DEFAULT NULL COMMENT '来源IP',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '操作日志表';

-- ============================================================
-- 初始化数据
-- ============================================================
INSERT INTO teacher (id, teacher_no, name, gender, title, phone, email, dept) VALUES
(1, 'T001', '张伟', '男', '教授',   '13800000001', 'zhangwei@school.edu.cn', '计算机学院'),
(2, 'T002', '李娜', '女', '副教授', '13800000002', 'lina@school.edu.cn',     '计算机学院'),
(3, 'T003', '王强', '男', '讲师',   '13800000003', 'wangqiang@school.edu.cn','软件学院'),
(4, 'T004', '刘敏', '女', '讲师',   '13800000004', 'liumin@school.edu.cn',   '计算机学院'),
(5, 'T005', '陈杰', '男', '副教授', '13800000005', 'chenjie@school.edu.cn',  '计算机学院'),
(6, 'T006', '赵丽', '女', '助教',   '13800000006', 'zhaoli@school.edu.cn',   '软件学院');

INSERT INTO class_info (id, class_no, class_name, major, grade, teacher_id, remark) VALUES
(1, 'C2301', '计算机2301', '计算机科学与技术', '2023', 1, '示范班级'),
(2, 'C2302', '计算机2302', '计算机科学与技术', '2023', 2, NULL),
(3, 'C2303', '软件2301',   '软件工程',         '2023', 3, NULL),
(4, 'C2304', '网络2301',   '网络工程',         '2023', 4, NULL);

INSERT INTO student (id, student_no, name, gender, birthday, phone, email, class_id, enroll_date, status) VALUES
(1,  'S2023001', '王小明', '男', '2005-03-12', '13900001001', 'wxm@stu.edu.cn',  1, '2023-09-01', 1),
(2,  'S2023002', '李思思', '女', '2005-07-25', '13900001002', 'lss@stu.edu.cn',  1, '2023-09-01', 1),
(3,  'S2023003', '张浩然', '男', '2004-11-08', '13900001003', 'zhr@stu.edu.cn',  1, '2023-09-01', 1),
(4,  'S2023004', '刘雅静', '女', '2005-01-19', '13900001004', 'lyj@stu.edu.cn',  2, '2023-09-01', 1),
(5,  'S2023005', '陈子轩', '男', '2005-05-30', '13900001005', 'czx@stu.edu.cn',  2, '2023-09-01', 1),
(6,  'S2023006', '杨梦琪', '女', '2005-09-14', '13900001006', 'ymq@stu.edu.cn',  2, '2023-09-01', 1),
(7,  'S2023007', '赵宇航', '男', '2004-12-02', '13900001007', 'zyh@stu.edu.cn',  3, '2023-09-01', 1),
(8,  'S2023008', '周欣怡', '女', '2005-04-21', '13900001008', 'zxy@stu.edu.cn',  3, '2023-09-01', 1),
(9,  'S2023009', '吴俊杰', '男', '2005-08-07', '13900001009', 'wjj@stu.edu.cn',  3, '2023-09-01', 1),
(10, 'S2023010', '郑晓彤', '女', '2005-02-16', '13900001010', 'zxt@stu.edu.cn',  4, '2023-09-01', 1),
(11, 'S2023011', '孙博文', '男', '2005-06-05', '13900001011', 'sbw@stu.edu.cn',  4, '2023-09-01', 1),
(12, 'S2023012', '马嘉怡', '女', '2005-10-28', '13900001012', 'mjy@stu.edu.cn',  4, '2023-09-01', 0);

INSERT INTO course (id, course_no, course_name, credit, hours, course_type, teacher_id, semester, capacity) VALUES
(1, 'K001', '高等数学',     4.0, 64, '必修', 1, '2026-2027-1', 80),
(2, 'K002', '数据结构',     4.0, 64, '必修', 2, '2026-2027-1', 60),
(3, 'K003', '数据库原理',   3.0, 48, '必修', 3, '2026-2027-1', 60),
(4, 'K004', 'Java程序设计', 3.0, 48, '必修', 1, '2026-2027-1', 60),
(5, 'K005', '计算机网络',   3.0, 48, '必修', 4, '2026-2027-1', 60),
(6, 'K006', '操作系统',     3.0, 48, '必修', 5, '2026-2027-1', 60),
(7, 'K007', 'Web前端开发',  2.0, 32, '选修', 6, '2026-2027-1', 40),
(8, 'K008', '软件工程导论', 2.0, 32, '选修', 2, '2026-2027-1', 40);

INSERT INTO course_selection (student_id, course_id, select_time) VALUES
(1,1,'2026-09-05 09:00:00'),(1,2,'2026-09-05 09:01:00'),(1,3,'2026-09-05 09:02:00'),(1,4,'2026-09-05 09:03:00'),(1,5,'2026-09-05 09:04:00'),
(2,1,'2026-09-05 09:05:00'),(2,2,'2026-09-05 09:06:00'),(2,3,'2026-09-05 09:07:00'),(2,4,'2026-09-05 09:08:00'),
(3,1,'2026-09-05 09:09:00'),(3,2,'2026-09-05 09:10:00'),(3,3,'2026-09-05 09:11:00'),(3,5,'2026-09-05 09:12:00'),
(4,1,'2026-09-05 09:13:00'),(4,2,'2026-09-05 09:14:00'),(4,4,'2026-09-05 09:15:00'),
(5,1,'2026-09-05 09:16:00'),(5,3,'2026-09-05 09:17:00'),(5,4,'2026-09-05 09:18:00'),
(6,2,'2026-09-05 09:19:00'),(6,3,'2026-09-05 09:20:00'),(6,5,'2026-09-05 09:21:00'),
(7,1,'2026-09-05 09:22:00'),(7,2,'2026-09-05 09:23:00'),(7,6,'2026-09-05 09:24:00'),(7,7,'2026-09-05 09:25:00'),
(8,1,'2026-09-05 09:26:00'),(8,3,'2026-09-05 09:27:00'),(8,6,'2026-09-05 09:28:00'),(8,7,'2026-09-05 09:29:00'),
(9,2,'2026-09-05 09:30:00'),(9,4,'2026-09-05 09:31:00'),(9,6,'2026-09-05 09:32:00'),(9,8,'2026-09-05 09:33:00'),
(10,1,'2026-09-05 09:34:00'),(10,5,'2026-09-05 09:35:00'),(10,7,'2026-09-05 09:36:00'),(10,8,'2026-09-05 09:37:00'),
(11,2,'2026-09-05 09:38:00'),(11,5,'2026-09-05 09:39:00'),(11,6,'2026-09-05 09:40:00'),
(12,3,'2026-09-05 09:41:00'),(12,7,'2026-09-05 09:42:00'),(12,8,'2026-09-05 09:43:00');

INSERT INTO score (student_id, course_id, usual_score, exam_score, total_score) VALUES
(1,1,88,92,90.8),(2,1,95,88,90.1),(3,1,70,65,66.5),(4,1,80,78,78.6),(5,1,92,96,94.8),(6,1,85,72,75.9),
(7,1,78,84,82.2),(8,1,90,85,86.5),(9,1,66,58,60.4),(10,1,88,90,89.4),(11,1,75,80,78.5),(12,1,52,45,47.1),
(1,2,90,95,93.5),(2,2,86,90,88.8),(3,2,72,68,69.2),(4,2,80,85,83.5),(5,2,88,79,81.7),(6,2,95,92,92.9),
(1,3,85,88,87.1),(2,3,90,93,92.1),(3,3,68,72,70.8),(4,3,78,80,79.4),(5,3,88,84,85.2),(6,3,92,90,90.6),
(7,4,80,82,81.4),(8,4,86,90,88.8),(9,4,74,70,71.2),
(1,5,88,86,86.6),(3,5,70,64,65.8),(6,5,90,94,92.8),
(7,7,92,95,94.1),(8,7,85,88,87.1),(10,7,78,82,80.8),(12,7,68,60,62.4);

-- 登录账号（MD5 加密：admin123 / 123456）
INSERT INTO sys_user (id, username, password, real_name, role, ref_id, status) VALUES
(1, 'admin',    '0192023a7bbd73250516f069df18b500', '系统管理员', 'ADMIN',   NULL, 1),
(2, 't001',     'e10adc3949ba59abbe56e057f20f883e', '张伟',       'TEACHER', 1,    1),
(3, 't002',     'e10adc3949ba59abbe56e057f20f883e', '李娜',       'TEACHER', 2,    1),
(4, 'S2023001', 'e10adc3949ba59abbe56e057f20f883e', '王小明',     'STUDENT', 1,    1),
(5, 'S2023002', 'e10adc3949ba59abbe56e057f20f883e', '李思思',     'STUDENT', 2,    1);