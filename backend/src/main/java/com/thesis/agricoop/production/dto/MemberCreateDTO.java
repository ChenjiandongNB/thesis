package com.thesis.agricoop.production.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class MemberCreateDTO {

    private String memberNo;
    private String name;
    private Integer age;
    private String phone;
    private String address;
    private LocalDate joinDate;
}