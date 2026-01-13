-- 校园活动管理系统数据库表结构 - MySQL 5.0兼容版
-- 数据库名：campus_activity_db
-- 字符集：UTF-8

-- 创建数据库
CREATE DATABASE IF NOT EXISTS campus_activity_db CHARACTER SET utf8 COLLATE utf8_general_ci;
USE campus_activity_db;

-- 1. 用户表 (user)
CREATE TABLE IF NOT EXISTS user (
    userid INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    usertype VARCHAR(20) NOT NULL DEFAULT '普通用户',
    clubname VARCHAR(100),
    contact VARCHAR(100),
    status VARCHAR(20) NOT NULL DEFAULT '正常',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    login_count INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- 2. 活动表 (activity)
CREATE TABLE IF NOT EXISTS activity (
    activity_id INT AUTO_INCREMENT PRIMARY KEY,
    publisher_id INT NOT NULL,
    activity_name VARCHAR(100) NOT NULL,
    activity_time DATETIME NOT NULL,
    location VARCHAR(200) NOT NULL,
    content TEXT,
    rich_content TEXT,
    -- 新增图片字段
    image_path VARCHAR(500), -- 图片文件路径
    image_name VARCHAR(200), -- 图片文件名
    image_size BIGINT DEFAULT 0, -- 图片文件大小
    status VARCHAR(20) NOT NULL DEFAULT '待审核',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deadline DATETIME NOT NULL,
    max_participants INT NOT NULL DEFAULT 50,
    apply_count INT DEFAULT 0,
    scope VARCHAR(20) NOT NULL DEFAULT '全校',
    type VARCHAR(50) DEFAULT '其他',
    -- 审核相关字段
    audit_opinion TEXT,
    audit_time TIMESTAMP NULL,
    auditor_id INT,
    FOREIGN KEY (publisher_id) REFERENCES user(userid) ON DELETE CASCADE,
    FOREIGN KEY (auditor_id) REFERENCES user(userid) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- 3. 报名表 (apply)
CREATE TABLE IF NOT EXISTS apply (
    apply_id INT AUTO_INCREMENT PRIMARY KEY,
    activity_id INT NOT NULL,
    user_id INT NOT NULL,
    student_id VARCHAR(20) NOT NULL,
    student_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(50),
    additional_info TEXT,
    apply_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    audit_status VARCHAR(20) NOT NULL DEFAULT '待审核',
    audit_time TIMESTAMP NULL,
    audit_opinion TEXT,
    auditor_id INT,
    FOREIGN KEY (activity_id) REFERENCES activity(activity_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES user(userid) ON DELETE CASCADE,
    FOREIGN KEY (auditor_id) REFERENCES user(userid) ON DELETE SET NULL,
    UNIQUE KEY unique_activity_user (activity_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- 4. 签到表 (sign_in)
CREATE TABLE IF NOT EXISTS sign_in (
    sign_id INT AUTO_INCREMENT PRIMARY KEY,
    activity_id INT NOT NULL,
    user_id INT NOT NULL,
    sign_time TIMESTAMP NULL,
    sign_status VARCHAR(20) NOT NULL DEFAULT '未签到',
    sign_method VARCHAR(20),
    sign_location VARCHAR(200),
    sign_ip VARCHAR(50),
    device_info VARCHAR(200),
    operator_id INT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (activity_id) REFERENCES activity(activity_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES user(userid) ON DELETE CASCADE,
    FOREIGN KEY (operator_id) REFERENCES user(userid) ON DELETE SET NULL,
    UNIQUE KEY unique_activity_user (activity_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- 5. 活动回顾表 (activity_review)
CREATE TABLE IF NOT EXISTS activity_review (
    review_id INT AUTO_INCREMENT PRIMARY KEY,
    activity_id INT NOT NULL,
    publisher_id INT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    rich_content TEXT,
    status VARCHAR(20) NOT NULL DEFAULT '草稿',
    upload_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NULL,
    like_count INT DEFAULT 0,
    FOREIGN KEY (activity_id) REFERENCES activity(activity_id) ON DELETE CASCADE,
    FOREIGN KEY (publisher_id) REFERENCES user(userid) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- 6. 回顾点赞表 (review_like)
CREATE TABLE IF NOT EXISTS review_like (
    like_id INT AUTO_INCREMENT PRIMARY KEY,
    review_id INT NOT NULL,
    user_id INT NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (review_id) REFERENCES activity_review(review_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES user(userid) ON DELETE CASCADE,
    UNIQUE KEY unique_review_user (review_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- 创建必要的索引
CREATE INDEX idx_activity_publisher ON activity(publisher_id);
CREATE INDEX idx_activity_status ON activity(status);
CREATE INDEX idx_activity_time ON activity(activity_time);
CREATE INDEX idx_apply_activity ON apply(activity_id);
CREATE INDEX idx_apply_user ON apply(user_id);
CREATE INDEX idx_signin_activity ON sign_in(activity_id);
CREATE INDEX idx_signin_user ON sign_in(user_id);
CREATE INDEX idx_review_activity ON activity_review(activity_id);
CREATE INDEX idx_review_publisher ON activity_review(publisher_id);

-- 插入默认管理员用户
INSERT INTO user (username, password, usertype, status) 
VALUES ('admin', 'admin123', '管理员', '正常');

-- 查看表结构
SHOW TABLES;
DESCRIBE user;
DESCRIBE activity;
DESCRIBE apply;
DESCRIBE sign_in;
DESCRIBE activity_review;
DESCRIBE review_like;