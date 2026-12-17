package com.thesis.agricoop.production.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.thesis.agricoop.production.VO.PlantingPlanVO;
import com.thesis.agricoop.production.dto.PlanCreateDTO;
import com.thesis.agricoop.production.dto.PlanQueryDTO;
import com.thesis.agricoop.production.entity.CoopMember;
import com.thesis.agricoop.production.entity.LandPlot;
import com.thesis.agricoop.production.entity.PlantingPlan;
import com.thesis.agricoop.production.mapper.PlantingPlanMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PlantingPlanService {
    private final PlantingPlanMapper plantingPlanmapper;
    private final PlotService plotService;
    public PlantingPlanService(PlantingPlanMapper plantingPlanmapper, PlotService plotService) {

        this.plantingPlanmapper = plantingPlanmapper;
        this.plotService = plotService;
    }
    public Page<PlantingPlanVO> getAllPlans(PlanQueryDTO queryDTO){
        Page<PlantingPlanVO> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        return plantingPlanmapper.selectPlanPage(page, queryDTO);
    }
    public void addPlan(PlanCreateDTO planCreateDTO){
        //判断地块是否存在
        LandPlot plot = plotService.getPlot(planCreateDTO.getPlotId());
        //判断申请面积是否会大于总面积
        if(planCreateDTO.getPlannedAreaMu().compareTo(plot.getAreaMu()) > 0){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "申请面积不能超过地块总面积"
            );
        }
        //pan判断计划编号是否重复
        List<PlantingPlan> plans = plantingPlanmapper.selectConflictingPlans(planCreateDTO.getPlotId(),
                planCreateDTO.getStartDate(),
                planCreateDTO.getEndDate());
        // BigDecimal area =
    }
}
