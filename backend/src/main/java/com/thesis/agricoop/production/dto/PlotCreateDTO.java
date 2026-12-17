package com.thesis.agricoop.production.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
@Data
public class PlotCreateDTO {
    @NotBlank(message = "地块编号不能为空")
    @Size(max = 30, message = "地块编号不能超过30个字符")
    private String plotNo;
    @NotBlank(message = "地块名称不能为空")
    @Size(max = 50,message = "地块名称不能超过50个字符")
    private String plotName;
    @NotBlank(message = "位置不能为空")
    @Size(max = 225, message = "不能超过225个字符")
    private String location;
    @NotNull(message = "地块面积不能为空")
    @Positive(message = "地块面积必须大于0")
    @Digits(integer = 8, fraction = 2, message = "面积整数部分最多8位，小数部分最多2位")
    private BigDecimal areaMu;
    @Size(max = 50, message = "土壤类型不能超过50个字符")
    private String soilType;
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
