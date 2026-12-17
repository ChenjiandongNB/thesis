package com.thesis.agricoop.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.thesis.agricoop.production.VO.PlantingPlanVO;
import com.thesis.agricoop.production.dto.PlanQueryDTO;
import com.thesis.agricoop.production.entity.PlantingPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PlantingPlanMapper extends BaseMapper<PlantingPlan> {
    Page<PlantingPlanVO> selectPlanPage(
            Page<PlantingPlanVO> page,
            @Param("queryDTO") PlanQueryDTO queryDTO
    );
}
