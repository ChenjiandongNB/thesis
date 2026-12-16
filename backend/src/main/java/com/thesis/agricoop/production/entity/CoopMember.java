package com.thesis.agricoop.production.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("coop_member")
public class CoopMember {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String name;
    private Integer age;
    private String memberNo;
    private String phone;
    private String address;
    private LocalDate joinDate;
    @TableLogic(value = "1", delval = "0")
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
