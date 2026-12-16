package com.thesis.agricoop.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.thesis.agricoop.production.entity.CoopMember;
import com.thesis.agricoop.production.entity.LandPlot;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.web.bind.annotation.Mapping;

@Mapper
public interface PlotMapper extends BaseMapper<LandPlot> {
}
