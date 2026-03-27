-- 高校活动报名系统数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS university_event DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE university_event;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名/学号',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    name VARCHAR(50) COMMENT '姓名',
    student_id VARCHAR(50) COMMENT '学号',
    college VARCHAR(50) COMMENT '学院',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    role VARCHAR(20) DEFAULT 'STUDENT' COMMENT '角色: STUDENT, TEACHER, ADMIN',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE, DISABLED',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_student_id (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 活动表
CREATE TABLE IF NOT EXISTS events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL COMMENT '活动名称',
    type VARCHAR(50) COMMENT '活动类型',
    college VARCHAR(50) COMMENT '主办学院',
    description TEXT COMMENT '活动描述',
    cover_image VARCHAR(500) COMMENT '封面图片',
    registration_start_time DATETIME NOT NULL COMMENT '报名开始时间',
    registration_end_time DATETIME NOT NULL COMMENT '报名结束时间',
    start_time DATETIME NOT NULL COMMENT '活动开始时间',
    end_time DATETIME NOT NULL COMMENT '活动结束时间',
    location VARCHAR(200) NOT NULL COMMENT '活动地点',
    address VARCHAR(200) COMMENT '详细地址',
    max_registrations INT DEFAULT 100 COMMENT '最大报名人数',
    current_registrations INT DEFAULT 0 COMMENT '当前报名人数',
    registration_method VARCHAR(20) DEFAULT 'online' COMMENT '报名方式',
    need_audit BOOLEAN DEFAULT FALSE COMMENT '是否需要审核',
    need_check_in BOOLEAN DEFAULT FALSE COMMENT '是否需要签到',
    allow_cancel BOOLEAN DEFAULT TRUE COMMENT '是否允许取消报名',
    send_notification BOOLEAN DEFAULT TRUE COMMENT '是否发送通知',
    credit INT DEFAULT 0 COMMENT '学分',
    manager_name VARCHAR(50) COMMENT '负责人姓名',
    manager_phone VARCHAR(20) COMMENT '负责人电话',
    manager_email VARCHAR(100) COMMENT '负责人邮箱',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态: PENDING, ACTIVE, COMPLETED, CANCELLED',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status),
    INDEX idx_type (type),
    INDEX idx_college (college),
    INDEX idx_start_time (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动表';

-- 报名表
CREATE TABLE IF NOT EXISTS registrations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    event_id BIGINT NOT NULL COMMENT '活动ID',
    name VARCHAR(50) COMMENT '报名姓名',
    student_id VARCHAR(50) COMMENT '学号',
    college VARCHAR(50) COMMENT '学院',
    phone VARCHAR(20) COMMENT '手机号',
    class_name VARCHAR(50) COMMENT '班级',
    grade VARCHAR(20) COMMENT '年级',
    qq VARCHAR(20) COMMENT 'QQ号',
    remark TEXT COMMENT '备注',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态: PENDING, APPROVED, REJECTED, CHECKED_IN',
    reject_reason VARCHAR(500) COMMENT '拒绝原因',
    check_in_time DATETIME COMMENT '签到时间',
    check_in_code VARCHAR(50) COMMENT '签到码',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_event_id (event_id),
    INDEX idx_status (status),
    UNIQUE KEY uk_user_event (user_id, event_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报名表';

-- 收藏表
CREATE TABLE IF NOT EXISTS favorites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    event_id BIGINT NOT NULL COMMENT '活动ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_event (user_id, event_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- 消息表
CREATE TABLE IF NOT EXISTS messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '接收用户ID',
    title VARCHAR(100) NOT NULL COMMENT '消息标题',
    content TEXT COMMENT '消息内容',
    type VARCHAR(20) DEFAULT 'system' COMMENT '消息类型: system, activity',
    is_read BOOLEAN DEFAULT FALSE COMMENT '是否已读',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_is_read (is_read),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息表';

-- 用户数据由后端 DataInitializer 自动创建，使用正确的 BCrypt 加密密码
-- 默认账号：
-- admin / admin123 (管理员)
-- 20210001 / 123456 (学生)
-- 20210002 / 123456 (学生)
-- teacher01 / 123456 (教师)

-- 插入测试活动数据
INSERT INTO events (name, type, college, description, cover_image, registration_start_time, registration_end_time, start_time, end_time, location, address, max_registrations, current_registrations, need_audit, need_check_in, credit, manager_name, manager_phone, status) VALUES
('人工智能与未来教育发展学术讲座', '学术讲座', '计算机学院', '本次讲座邀请到业界知名专家，深入探讨人工智能技术在教育领域的应用前景与实践案例。', 'https://picsum.photos/seed/event1/800/400', NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 10 DAY) + INTERVAL 2 HOUR, '主楼302报告厅', '主楼3楼', 100, 55, FALSE, TRUE, 2, '李老师', '13900139001', 'ACTIVE'),
('校园篮球联赛 - 决赛阶段', '文体活动', '体育学院', '校园篮球联赛决赛，各学院代表队角逐冠军。欢迎同学们前来观赛加油！', 'https://picsum.photos/seed/event2/800/400', NOW(), DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 8 DAY), DATE_ADD(NOW(), INTERVAL 8 DAY) + INTERVAL 3 HOUR, '体育馆', '学校体育馆', 200, 200, FALSE, FALSE, 1, '张教练', '13900139002', 'ACTIVE'),
('校园志愿服务日 - 社区环境美化活动', '志愿服务', '校团委', '组织学生志愿者前往周边社区开展环境美化志愿服务活动，培养社会责任感。', 'https://picsum.photos/seed/event3/800/400', NOW(), DATE_ADD(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 4 DAY), DATE_ADD(NOW(), INTERVAL 4 DAY) + INTERVAL 4 HOUR, '校外社区', '学校周边社区', 50, 30, TRUE, TRUE, 3, '王老师', '13900139003', 'ACTIVE'),
('校园音乐节 - 乐队演出与音乐工作坊', '文体活动', '艺术学院', '校园音乐节精彩来袭！现场乐队演出、音乐工作坊，感受音乐的魅力。', 'https://picsum.photos/seed/event4/800/400', NOW(), DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 15 DAY), DATE_ADD(NOW(), INTERVAL 15 DAY) + INTERVAL 5 HOUR, '大学生活动中心', '学生活动中心广场', 300, 120, FALSE, FALSE, 1, '陈老师', '13900139004', 'ACTIVE'),
('生物医学工程前沿技术与应用研讨会', '学术讲座', '医学院', '探讨生物医学工程领域的最新研究成果与技术应用，促进学术交流与合作。', 'https://picsum.photos/seed/event5/800/400', NOW(), DATE_ADD(NOW(), INTERVAL 6 DAY), DATE_ADD(NOW(), INTERVAL 12 DAY), DATE_ADD(NOW(), INTERVAL 12 DAY) + INTERVAL 4 HOUR, '医学楼报告厅', '医学楼1楼', 80, 25, FALSE, TRUE, 2, '刘教授', '13900139005', 'ACTIVE'),
('传统文化艺术节 - 书法绘画作品展', '文体活动', '文学院', '展示传统书法绘画艺术，传承中华优秀传统文化。现场有书法体验活动。', 'https://picsum.photos/seed/event6/800/400', NOW(), DATE_ADD(NOW(), INTERVAL 4 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 9 DAY), '图书馆展厅', '图书馆2楼', 150, 80, FALSE, FALSE, 1, '赵老师', '13900139006', 'ACTIVE');

-- 插入测试消息
INSERT INTO messages (user_id, title, content, type, is_read) VALUES
(2, '报名审核通过', '您报名的"校园志愿服务日 - 社区环境美化活动"已通过审核，请按时参加。', 'activity', FALSE),
(2, '活动提醒', '"人工智能与未来教育发展学术讲座"将于明天14:00开始，请提前15分钟到场签到。', 'activity', FALSE),
(2, '学分发放', '您参与的"校园音乐节"已发放1个第二课堂学分，请注意查收。', 'system', TRUE);

SELECT '数据库初始化完成！' AS message;
