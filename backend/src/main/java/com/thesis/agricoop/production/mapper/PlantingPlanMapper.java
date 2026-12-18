package com.thesis.agricoop.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.thesis.agricoop.production.VO.PlantingPlanVO;
import com.thesis.agricoop.production.dto.PlanQueryDTO;
import com.thesis.agricoop.production.entity.PlantingPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface PlantingPlanMapper extends BaseMapper<PlantingPlan> {
    Page<PlantingPlanVO> selectPlanPage(
            Page<PlantingPlanVO> page,
            @Param("queryDTO") PlanQueryDTO queryDTO
    );

    List<PlantingPlan> selectConflictingPlans(
            @Param("plotId") Integer plotId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("excludePlanId") Integer excludePlanId
    );
    PlantingPlanVO selectPlanById(@Param("id")Integer id);

    int cancelPlan(@Param("id") Integer id);
}
