package com.thesis.agricoop.production.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PlanUpdateDTO {
    @Positive(message = "地块ID必须大于0")
    private Integer plotId;

    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*", message = "作物名称不能为空或全是空格")
    @Size(max = 50, message = "作物名称不能超过50个字符")
    private String cropName;

    @Positive(message = "计划种植面积必须大于0")
    @Digits(integer = 8, fraction = 2, message = "计划种植面积整数部分最多8位，小数部分最多2位")
    private BigDecimal plannedAreaMu;

    // 日期可以只改一端，Service 用原计划补齐另一端后再校验先后顺序。
    private LocalDate startDate;
    private LocalDate endDate;

    // 0 待种植，1 种植中，2 已完成。取消计划走 DELETE 接口。
    @Min(value = 0, message = "计划状态不能小于0")
    @Max(value = 2, message = "计划状态不能大于2")
    private Integer status;

    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*", message = "备注不能为空或全是空格")
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
