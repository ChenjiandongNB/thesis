package com.thesis.agricoop.production.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PlanQueryDTO {
    @Size(max = 50, message = "计划编号不能超过50个字符")
    private String planNo;

    @Size(max = 50, message = "作物名称不能超过50个字符")
    private String cropName;

    @Positive(message = "地块ID必须大于0")
    private Integer plotId;

    @Min(value = 0, message = "计划状态不能小于0")
    @Max(value = 3, message = "计划状态不能大于3")
    private Integer status;

    @PositiveOrZero(message = "最小计划面积不能小于0")
    @Digits(integer = 8, fraction = 2, message = "最小计划面积整数部分最多8位，小数部分最多2位")
    private BigDecimal minPlannedAreaMu;

    @Positive(message = "最大计划面积必须大于0")
    @Digits(integer = 8, fraction = 2, message = "最大计划面积整数部分最多8位，小数部分最多2位")
    private BigDecimal maxPlannedAreaMu;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDateFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDateTo;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDateFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDateTo;

    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码不能小于1")
    private Integer pageNum = 1;

    @NotNull(message = "每页数量不能为空")
    @Min(value = 1, message = "每页数量不能小于1")
    @Max(value = 100, message = "每页数量不能超过100")
    private Integer pageSize = 10;

    // 只填一端时允许单边筛选，两端都填时校验先后顺序。
    @AssertTrue(message = "最小计划面积不能大于最大计划面积")
    public boolean isPlannedAreaRangeValid() {
        return minPlannedAreaMu == null || maxPlannedAreaMu == null
                || minPlannedAreaMu.compareTo(maxPlannedAreaMu) <= 0;
    }

    @AssertTrue(message = "开始日期的下限不能晚于上限")
    public boolean isStartDateRangeValid() {
        return startDateFrom == null || startDateTo == null || !startDateFrom.isAfter(startDateTo);
    }

    @AssertTrue(message = "结束日期的下限不能晚于上限")
    public boolean isEndDateRangeValid() {
        return endDateFrom == null || endDateTo == null || !endDateFrom.isAfter(endDateTo);
    }
}
