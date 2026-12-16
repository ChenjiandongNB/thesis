package com.thesis.agricoop.production.dto;


import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class MemberUpdateDTO {
    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*", message = "姓名不能为空或全是空格")
    @Size(max = 50, message = "姓名不能超过50个字符")
    private String name;
    @PositiveOrZero(message = "年龄不能小于0")
    private Integer age;
    @Pattern(regexp = "[0-9]{11}", message = "手机号必须为11位数字")
    private String phone;
    @Size(max = 50, message = "地址不能超过50个字符")
    private String address;

    private LocalDate joinDate;

}