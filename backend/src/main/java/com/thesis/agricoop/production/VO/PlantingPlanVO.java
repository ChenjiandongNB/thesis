package com.thesis.agricoop.production.VO;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PlantingPlanVO {
    // 种植计划
    private Integer id;
    private String planNo;
    private Integer plotId;
    private String cropName;
    private BigDecimal plannedAreaMu; // 本次计划种植面积（亩）
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 关联地块
    private String plotName;
    private String plotNo;
    private BigDecimal plotAreaMu; // 地块总面积（亩）
    private String soilType;
}
