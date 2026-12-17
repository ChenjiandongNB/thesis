package com.thesis.agricoop.production.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PlotUpdateDTO {
    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*", message = "地块名称不能为空或全是空格")
    @Size(max = 50, message = "地块名称不能超过50个字符")
    private String plotName;

    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*", message = "位置不能为空或全是空格")
    @Size(max = 225, message = "位置不能超过225个字符")
    private String location;

    @Positive(message = "地块面积必须大于0")
    @Digits(integer = 8, fraction = 2, message = "面积整数部分最多8位，小数部分最多2位")
    private BigDecimal areaMu;

    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*", message = "土壤类型不能为空或全是空格")
    @Size(max = 50, message = "土壤类型不能超过50个字符")
    private String soilType;

    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*", message = "备注不能为空或全是空格")
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
