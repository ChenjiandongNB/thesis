package com.thesis.agricoop.production.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.thesis.agricoop.common.Result;
import com.thesis.agricoop.production.VO.PlantingPlanVO;
import com.thesis.agricoop.production.dto.PlanQueryDTO;
import com.thesis.agricoop.production.entity.PlantingPlan;
import com.thesis.agricoop.production.service.MemberService;
import com.thesis.agricoop.production.service.PlantingPlanService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/planting-plans")
public class PlantingPlanController {
    private final PlantingPlanService planingPlanService;
    public PlantingPlanController(PlantingPlanService planingPlanService) {
        this.planingPlanService = planingPlanService;
    }
    @GetMapping
    public Result<Page<PlantingPlanVO>> getAllPlans(
            @Valid @ModelAttribute PlanQueryDTO queryDTO){
        return Result.success("查询成功",planingPlanService.getAllPlans(queryDTO));
    }

}
