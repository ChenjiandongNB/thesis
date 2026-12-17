package com.thesis.agricoop.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.thesis.agricoop.production.entity.LandPlot;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PlotMapper extends BaseMapper<LandPlot> {
}
