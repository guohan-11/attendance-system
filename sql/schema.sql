-- 考勤系统表结构（MySQL 8）
-- 用法：mysql -uroot -p < sql/schema.sql
-- 说明：只创建不存在的库/表，不会删除已有数据。

CREATE DATABASE IF NOT EXISTS attendance_clean
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE attendance_clean;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS sys_user (
    user_id     BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(30)  NOT NULL COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码（演示项目为明文）',
    role        VARCHAR(20)  NOT NULL DEFAULT 'employee' COMMENT '角色：admin/employee',
    status      TINYINT      DEFAULT 1 COMMENT '状态：0禁用 1启用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统用户';

CREATE TABLE IF NOT EXISTS sys_dept (
    dept_id   BIGINT      NOT NULL AUTO_INCREMENT,
    dept_name VARCHAR(50) NOT NULL,
    parent_id BIGINT      DEFAULT 0,
    sort      INT         DEFAULT 0,
    status    TINYINT     DEFAULT 1,
    PRIMARY KEY (dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='部门';

CREATE TABLE IF NOT EXISTS emp (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    job_no          VARCHAR(20) NOT NULL COMMENT '工号',
    emp_name        VARCHAR(30) NOT NULL,
    dept_id         BIGINT      DEFAULT NULL COMMENT '部门ID',
    phone           VARCHAR(20) DEFAULT NULL,
    face_url        VARCHAR(255) DEFAULT NULL COMMENT '人脸照片路径',
    status          TINYINT     DEFAULT 1 COMMENT '0离职 1在职',
    create_time     DATETIME    DEFAULT CURRENT_TIMESTAMP,
    face_descriptor TEXT        COMMENT '人脸特征向量（JSON数组）',
    PRIMARY KEY (id),
    UNIQUE KEY uk_emp_job_no (job_no),
    KEY idx_emp_dept_id (dept_id),
    KEY idx_emp_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='员工';

CREATE TABLE IF NOT EXISTS att_device (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    device_no    VARCHAR(30) NOT NULL COMMENT '设备编号',
    device_name  VARCHAR(50) DEFAULT NULL,
    status       TINYINT     DEFAULT 0 COMMENT '0离线 1在线 2故障',
    bind_emp_id  BIGINT      DEFAULT NULL COMMENT '绑定的员工ID（emp.id）',
    center_lon   DECIMAL(10,6) DEFAULT NULL COMMENT '围栏经度',
    center_lat   DECIMAL(10,6) DEFAULT NULL COMMENT '围栏纬度',
    fence_radius INT         DEFAULT 100 COMMENT '围栏半径（米）',
    create_time  DATETIME    DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_device_no (device_no),
    KEY idx_device_status (status),
    KEY idx_device_bind_emp (bind_emp_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='考勤设备';

CREATE TABLE IF NOT EXISTS att_record (
    record_id   BIGINT        NOT NULL AUTO_INCREMENT,
    job_no      VARCHAR(20)   NOT NULL COMMENT '工号',
    clock_time  DATETIME      NOT NULL,
    clock_type  TINYINT       DEFAULT NULL COMMENT '1上班 2下班 3外勤',
    longitude   DECIMAL(10,6) DEFAULT NULL,
    latitude    DECIMAL(10,6) DEFAULT NULL,
    address     VARCHAR(255)  DEFAULT NULL,
    face_url    VARCHAR(255)  DEFAULT NULL,
    att_status  TINYINT       DEFAULT NULL COMMENT '1正常 2迟到 3旷工 4早退',
    create_time DATETIME      DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (record_id),
    KEY idx_record_job_no (job_no),
    KEY idx_record_clock_time (clock_time),
    KEY idx_record_att_status (att_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='考勤记录';

CREATE TABLE IF NOT EXISTS rp_rule (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    rule_name     VARCHAR(50)   NOT NULL,
    rule_type     TINYINT       DEFAULT NULL COMMENT '1迟到 2早退 3缺卡 4旷工 5全勤',
    trigger_value DECIMAL(10,2) DEFAULT NULL COMMENT '触发阈值（如迟到分钟数）',
    money         DECIMAL(10,2) DEFAULT NULL COMMENT '奖惩金额（正为奖，负为惩）',
    status        TINYINT       DEFAULT 1,
    create_time   DATETIME      DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='奖惩规则';

CREATE TABLE IF NOT EXISTS rp_record (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    emp_no          VARCHAR(20)   DEFAULT NULL COMMENT '工号',
    rp_type         TINYINT       DEFAULT NULL COMMENT '1迟到扣款 2旷工扣款 3加班奖励 4全勤奖',
    money           DECIMAL(10,2) DEFAULT NULL,
    attendance_date DATE          DEFAULT NULL COMMENT '关联的打卡日期',
    audit_status    TINYINT       DEFAULT 0 COMMENT '0待复核 1已复核',
    create_time     DATETIME      DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_rp_emp_no (emp_no),
    KEY idx_rp_date (attendance_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='奖惩记录';

CREATE TABLE IF NOT EXISTS knowledge_document (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    file_id     VARCHAR(36)  NOT NULL COMMENT '文件唯一标识（UUID）',
    file_name   VARCHAR(255) NOT NULL COMMENT '原始文件名',
    file_size   BIGINT       DEFAULT NULL COMMENT '文件大小（字节）',
    content     LONGTEXT     COMMENT '文档全文内容',
    user_id     BIGINT       DEFAULT NULL COMMENT '上传用户ID',
    file_type   VARCHAR(20)  DEFAULT NULL COMMENT '文件类型（pdf/docx/txt/md等）',
    upload_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_file_id (file_id),
    KEY idx_knowledge_user_id (user_id),
    KEY idx_knowledge_upload_time (upload_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='知识库文档';
