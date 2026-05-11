-- 宿舍管理系统数据库初始化脚本
-- 使用说明：
-- 1. 确保MySQL服务已启动
-- 2. 使用 root 或有权限的用户执行：mysql -u root -p < schema.sql
-- 3. 或在MySQL客户端中执行：source /path/to/schema.sql

-- 创建数据库
CREATE DATABASE IF NOT EXISTS dormitory DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE dormitory;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    nickname VARCHAR(50) COMMENT '昵称',
    role VARCHAR(20) DEFAULT 'user' COMMENT '角色: admin, manager, user',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像URL',
    status TINYINT DEFAULT 1 COMMENT '状态: 1启用, 0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 楼栋表
CREATE TABLE IF NOT EXISTS buildings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '楼栋名称',
    floors INT DEFAULT 6 COMMENT '楼层数',
    rooms_per_floor INT DEFAULT 20 COMMENT '每层房间数',
    gender_type VARCHAR(10) DEFAULT 'MIXED' COMMENT '性别类型: MALE, FEMALE, MIXED',
    manager VARCHAR(50) COMMENT '宿管姓名',
    manager_phone VARCHAR(20) COMMENT '宿管电话',
    remark VARCHAR(500) COMMENT '备注',
    status TINYINT DEFAULT 1 COMMENT '状态: 1启用, 0停用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='楼栋表';

-- 房间表
CREATE TABLE IF NOT EXISTS rooms (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    building_id BIGINT NOT NULL COMMENT '所属楼栋ID',
    room_number VARCHAR(20) NOT NULL COMMENT '房间号',
    floor INT NOT NULL COMMENT '楼层',
    capacity INT DEFAULT 4 COMMENT '床位数',
    current_count INT DEFAULT 0 COMMENT '当前入住人数',
    status TINYINT DEFAULT 1 COMMENT '状态: 1可用, 0停用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (building_id) REFERENCES buildings(id) ON DELETE CASCADE,
    UNIQUE KEY uk_building_room (building_id, room_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房间表';

-- 学生表
CREATE TABLE IF NOT EXISTS students (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_no VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender VARCHAR(10) COMMENT '性别',
    phone VARCHAR(20) COMMENT '联系电话',
    department VARCHAR(100) COMMENT '院系',
    class_name VARCHAR(50) COMMENT '班级',
    id_card VARCHAR(18) COMMENT '身份证号',
    room_id BIGINT COMMENT '入住房间ID',
    bed_number VARCHAR(10) COMMENT '床位号',
    check_in_date DATETIME COMMENT '入住日期',
    check_out_date DATETIME COMMENT '退宿日期',
    status TINYINT DEFAULT 1 COMMENT '状态: 1在住, 0已退宿',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

-- 访客表
CREATE TABLE IF NOT EXISTS visitors (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_id BIGINT NOT NULL COMMENT '被访房间ID',
    visitor_name VARCHAR(50) NOT NULL COMMENT '访客姓名',
    visitor_phone VARCHAR(20) NOT NULL COMMENT '访客电话',
    visitor_id_card VARCHAR(18) COMMENT '访客身份证号',
    relation VARCHAR(50) COMMENT '与被访人关系',
    purpose VARCHAR(200) COMMENT '来访目的',
    visit_time DATETIME NOT NULL COMMENT '来访时间',
    leave_time DATETIME COMMENT '离开时间',
    status TINYINT DEFAULT 1 COMMENT '状态: 1在访, 0已离开',
    note TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='访客记录表';

-- 报修表
CREATE TABLE IF NOT EXISTS repairs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_id BIGINT NOT NULL COMMENT '房间ID',
    student_id BIGINT COMMENT '报修学生ID',
    type VARCHAR(30) NOT NULL COMMENT '报修类型: 电器/水管/门窗/家具/其他',
    description TEXT NOT NULL COMMENT '问题描述',
    images VARCHAR(500) COMMENT '图片URL，逗号分隔',
    status TINYINT DEFAULT 0 COMMENT '状态: 0待处理, 1处理中, 2已完成, 3已关闭',
    handler VARCHAR(50) COMMENT '处理人',
    handler_note TEXT COMMENT '处理备注',
    handle_time DATETIME COMMENT '处理时间',
    complete_time DATETIME COMMENT '完成时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报修记录表';

-- 水电费表
CREATE TABLE IF NOT EXISTS utility_fees (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_id BIGINT NOT NULL COMMENT '房间ID',
    year INT NOT NULL COMMENT '年份',
    month INT NOT NULL COMMENT '月份',
    electricity_start DECIMAL(10,2) COMMENT '电表起始读数',
    electricity_end DECIMAL(10,2) COMMENT '电表结束读数',
    electricity_usage DECIMAL(10,2) COMMENT '用电量(度)',
    electricity_fee DECIMAL(10,2) COMMENT '电费',
    water_start DECIMAL(10,2) COMMENT '水表起始读数',
    water_end DECIMAL(10,2) COMMENT '水表结束读数',
    water_usage DECIMAL(10,2) COMMENT '用水量(吨)',
    water_fee DECIMAL(10,2) COMMENT '水费',
    total_fee DECIMAL(10,2) COMMENT '总费用',
    status TINYINT DEFAULT 0 COMMENT '缴费状态: 0未缴, 1已缴',
    pay_time DATETIME COMMENT '缴费时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE,
    UNIQUE KEY uk_room_year_month (room_id, year, month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='水电费表';

-- 归寝打卡记录表
CREATE TABLE IF NOT EXISTS check_in_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL COMMENT '学生ID',
    room_id BIGINT COMMENT '房间ID',
    check_date DATE NOT NULL COMMENT '打卡日期',
    check_time DATETIME COMMENT '打卡时间',
    check_type TINYINT DEFAULT 0 COMMENT '打卡方式: 0定位, 1人脸, 2手动',
    latitude DECIMAL(10,7) COMMENT '纬度',
    longitude DECIMAL(10,7) COMMENT '经度',
    location_accuracy DECIMAL(10,2) COMMENT '定位精度(米)',
    device_info VARCHAR(200) COMMENT '设备信息',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    status TINYINT DEFAULT 0 COMMENT '状态: 0正常, 1晚归, 2未归, 3请假',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE SET NULL,
    UNIQUE KEY uk_student_date (student_id, check_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='归寝打卡记录表';

-- 请假申请表
CREATE TABLE IF NOT EXISTS leave_requests (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL COMMENT '学生ID',
    leave_type TINYINT DEFAULT 0 COMMENT '请假类型: 0事假, 1病假, 2其他',
    reason VARCHAR(500) NOT NULL COMMENT '请假原因',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    destination VARCHAR(200) COMMENT '去向',
    attachment VARCHAR(500) COMMENT '附件URL(请假条等)',
    status TINYINT DEFAULT 0 COMMENT '状态: 0待审批, 1已批准, 2已拒绝, 3已撤销, 4已销假',
    approver_id BIGINT COMMENT '审批人ID',
    approver_name VARCHAR(50) COMMENT '审批人姓名',
    approve_time DATETIME COMMENT '审批时间',
    approve_note VARCHAR(500) COMMENT '审批备注',
    actual_return_time DATETIME COMMENT '实际返回时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请假申请表';

-- 归寝规则表
CREATE TABLE IF NOT EXISTS check_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '规则名称',
    building_id BIGINT COMMENT '适用楼栋ID，NULL表示全局规则',
    check_start_time TIME NOT NULL COMMENT '归寝开始时间(如22:00)',
    check_end_time TIME NOT NULL COMMENT '归寝结束时间(如23:00)',
    late_threshold TIME COMMENT '晚归判定时间(如23:30)',
    apply_days VARCHAR(20) DEFAULT '1,2,3,4,5' COMMENT '适用日期(周几): 1-7,逗号分隔',
    allow_late_count INT DEFAULT 3 COMMENT '允许晚归次数/月',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认规则',
    status TINYINT DEFAULT 1 COMMENT '状态: 1启用, 0禁用',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (building_id) REFERENCES buildings(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='归寝规则表';

-- 归寝异常记录表
CREATE TABLE IF NOT EXISTS check_exceptions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL COMMENT '学生ID',
    exception_date DATE NOT NULL COMMENT '异常日期',
    exception_type TINYINT NOT NULL COMMENT '异常类型: 1晚归, 2未归, 3缺卡',
    check_record_id BIGINT COMMENT '关联打卡记录ID',
    handled TINYINT DEFAULT 0 COMMENT '是否已处理: 0否, 1是',
    handler_id BIGINT COMMENT '处理人ID',
    handle_time DATETIME COMMENT '处理时间',
    handle_note VARCHAR(500) COMMENT '处理备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (check_record_id) REFERENCES check_in_records(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='归寝异常记录表';

-- 公告表
CREATE TABLE IF NOT EXISTS announcements (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT NOT NULL COMMENT '内容',
    type TINYINT DEFAULT 0 COMMENT '类型: 0普通公告, 1重要通知, 2紧急通知',
    status TINYINT DEFAULT 0 COMMENT '状态: 0草稿, 1已发布, 2已下线',
    publisher_id BIGINT COMMENT '发布人ID',
    publisher_name VARCHAR(50) COMMENT '发布人姓名',
    publish_time DATETIME COMMENT '发布时间',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶: 0否, 1是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 插入默认管理员账号（密码: admin123）
INSERT INTO users (username, password, nickname, role, status) 
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTx5.Z5CfF8pMKBvKBhQ0Uz9DHy', '系统管理员', 'admin', 1);

-- 插入测试楼栋
INSERT INTO buildings (name, floors, rooms_per_floor, gender_type, manager, manager_phone) VALUES
('1号楼', 6, 20, 'MALE', '张三', '13800000001'),
('2号楼', 6, 20, 'FEMALE', '李四', '13800000002');

-- 插入测试房间（每栋楼每层5个房间作为示例）
INSERT INTO rooms (building_id, room_number, floor, capacity, current_count, status)
SELECT 
    b.id,
    CONCAT(LPAD(f.FLOOR, 2, '0'), LPAD(rn, 2, '0')) as room_number,
    f.FLOOR,
    4 as capacity,
    0 as current_count,
    1 as status
FROM buildings b
CROSS JOIN (
    SELECT 1 as FLOOR UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6
) f
CROSS JOIN (
    SELECT 1 as rn UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5
) room_nums;

-- 安全卫生检查计划表
CREATE TABLE IF NOT EXISTS inspection_plans (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '计划名称',
    description VARCHAR(500) COMMENT '计划描述',
    inspection_type VARCHAR(20) NOT NULL COMMENT '检查类型: SAFETY-安全检查, HYGIENE-卫生检查, COMPREHENSIVE-综合检查',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态: DRAFT-草稿, SCHEDULED-已安排, IN_PROGRESS-进行中, COMPLETED-已完成, CANCELLED-已取消',
    scheduled_date DATE COMMENT '计划检查日期',
    building_ids VARCHAR(500) COMMENT '检查楼栋ID列表，逗号分隔',
    inspector_ids VARCHAR(500) COMMENT '检查人员ID列表，逗号分隔',
    total_rooms INT DEFAULT 0 COMMENT '总房间数',
    completed_rooms INT DEFAULT 0 COMMENT '已完成房间数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='安全卫生检查计划表';

-- 安全卫生检查记录表
CREATE TABLE IF NOT EXISTS inspection_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    plan_id BIGINT COMMENT '关联计划ID',
    building_id BIGINT NOT NULL COMMENT '楼栋ID',
    room_id BIGINT NOT NULL COMMENT '房间ID',
    inspector_id BIGINT NOT NULL COMMENT '检查人ID',
    inspector_name VARCHAR(50) COMMENT '检查人姓名',
    inspection_time DATETIME NOT NULL COMMENT '检查时间',
    overall_score DECIMAL(5,2) COMMENT '总评分',
    result VARCHAR(20) DEFAULT 'PASS' COMMENT '检查结果: PASS-合格, FAIL-不合格',
    items_json TEXT COMMENT '检查项详情JSON',
    photos VARCHAR(1000) COMMENT '照片URL列表，逗号分隔',
    remark TEXT COMMENT '备注',
    need_rectification TINYINT DEFAULT 0 COMMENT '是否需要整改: 0否, 1是',
    rectification_status VARCHAR(20) DEFAULT 'NONE' COMMENT '整改状态: NONE-无需整改, PENDING-待整改, COMPLETED-已整改, VERIFIED-已核实',
    rectification_deadline DATE COMMENT '整改截止日期',
    rectification_photos VARCHAR(1000) COMMENT '整改后照片URL列表',
    rectification_time DATETIME COMMENT '整改完成时间',
    verified_by VARCHAR(50) COMMENT '核实人',
    verified_time DATETIME COMMENT '核实时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (plan_id) REFERENCES inspection_plans(id) ON DELETE SET NULL,
    FOREIGN KEY (building_id) REFERENCES buildings(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='安全卫生检查记录表';

-- 插入测试公告
INSERT INTO announcements (title, content, type, status, publisher_name, publish_time, view_count, is_top) VALUES
('欢迎使用宿舍管理系统', '本系统用于管理学生宿舍信息，包括楼栋、房间、学生入住、访客登记、报修等功能。', 1, 1, 'admin', NOW(), 0, 0),
('宿舍安全须知', '请注意用电安全，禁止使用大功率电器。访客请在规定时间内登记来访。', 2, 1, 'admin', NOW(), 0, 1);