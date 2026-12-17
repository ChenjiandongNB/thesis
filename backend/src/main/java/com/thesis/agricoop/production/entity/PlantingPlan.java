package com.thesis.agricoop.production.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("planting_plan")
public class PlantingPlan {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String planNo;

    // 所属地块，数据库外键指向 land_plot.id。
    @TableField("plot_id")
    private Integer plotId;
    private String cropName;
    private BigDecimal plannedAreaMu;
    private LocalDate startDate;
    private LocalDate endDate;
    // 0 待种植，1 种植中，2 已完成，3 已取消。
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
