package com.thesis.agricoop.production.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.thesis.agricoop.production.VO.PlantingPlanVO;
import com.thesis.agricoop.production.dto.PlanQueryDTO;
import com.thesis.agricoop.production.entity.CoopMember;
import com.thesis.agricoop.production.entity.PlantingPlan;
import com.thesis.agricoop.production.mapper.PlantingPlanMapper;
import org.springframework.stereotype.Service;

@Service
public class PlantingPlanService {
    private final PlantingPlanMapper plantingPlanmapper;

    public PlantingPlanService(PlantingPlanMapper plantingPlanmapper) {
        this.plantingPlanmapper = plantingPlanmapper;
    }
    public Page<PlantingPlanVO> getAllPlans(PlanQueryDTO queryDTO){
        Page<PlantingPlanVO> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        return plantingPlanmapper.selectPlanPage(page, queryDTO);
    }
}
