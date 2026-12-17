package com.thesis.agricoop.production.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PlanCreateDTO {
    @NotBlank(message = "计划编号不能为空")
    @Size(max = 50, message = "计划编号不能超过50个字符")
    private String planNo;

    @NotNull(message = "地块ID不能为空")
    @Positive(message = "地块ID必须大于0")
    private Integer plotId;

    @NotBlank(message = "作物名称不能为空")
    @Size(max = 50, message = "作物名称不能超过50个字符")
    private String cropName;

    @NotNull(message = "计划种植面积不能为空")
    @Positive(message = "计划种植面积必须大于0")
    @Digits(integer = 8, fraction = 2, message = "计划种植面积整数部分最多8位，小数部分最多2位")
    private BigDecimal plannedAreaMu;

    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;

    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;

    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;

    // 缺少日期时由 @NotNull 提示，两项都填了才比较先后顺序。
    @AssertTrue(message = "结束日期不能早于开始日期")
    public boolean isDateRangeValid() {
        return startDate == null || endDate == null || endDate.compareTo(startDate) >= 0;
    }
}
