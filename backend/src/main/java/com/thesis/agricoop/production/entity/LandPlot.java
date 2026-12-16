package com.thesis.agricoop.production.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("land_plot")
public class LandPlot {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String plotNo;
    private String plotName;
    private String location;
    private BigDecimal areaMu;
    private String soilType;

    @TableLogic(value = "1", delval = "0")
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

}
