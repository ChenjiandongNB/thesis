CREATE TABLE coop_member (
    id INT NOT NULL AUTO_INCREMENT COMMENT '社员',
    name VARCHAR(50) NOT NULL COMMENT '社员姓名',
    age INT DEFAULT NULL COMMENT '年龄',
    member_no VARCHAR(30) NOT NULL COMMENT '社员编号',
    phone VARCHAR(11) DEFAULT NULL COMMENT '手机号',
    address VARCHAR(50) DEFAULT NULL COMMENT '家庭住址',
    join_date DATE DEFAULT NULL COMMENT '入社日期',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY member_no (member_no),
    CONSTRAINT coop_member_chk_1 CHECK (age >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE land_plot (
    id INT NOT NULL AUTO_INCREMENT COMMENT '地块Id',
    plot_no VARCHAR(30) NOT NULL COMMENT '地块编号',
    plot_name VARCHAR(50) NOT NULL COMMENT '地块名称',
    location VARCHAR(225) NOT NULL COMMENT '地块位置',
    area_mu DECIMAL(10, 2) NOT NULL COMMENT '地块总面积',
    soil_type VARCHAR(50) DEFAULT NULL COMMENT '地块类型',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '地块状态',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (id),
    UNIQUE KEY plot_no (plot_no),
    CONSTRAINT land_plot_chk_1 CHECK (area_mu > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE planting_plan (
    id INT NOT NULL AUTO_INCREMENT COMMENT '种植计划ID',
    plan_no VARCHAR(50) NOT NULL COMMENT '计划编号',
    plot_id INT NOT NULL COMMENT '所属地块ID',
    crop_name VARCHAR(50) NOT NULL COMMENT '农作物名称',
    planned_area_mu DECIMAL(10, 2) NOT NULL COMMENT '计划种植面积',
    start_date DATE NOT NULL COMMENT '计划开始日期',
    end_date DATE NOT NULL COMMENT '计划结束日期',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '计划状态',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (id),
    UNIQUE KEY plan_no (plan_no),
    KEY fk_plan_plot (plot_id),
    CONSTRAINT fk_plan_plot FOREIGN KEY (plot_id) REFERENCES land_plot (id),
    CONSTRAINT chk_plan_date CHECK (end_date >= start_date),
    CONSTRAINT planting_plan_chk_1 CHECK (planned_area_mu > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
