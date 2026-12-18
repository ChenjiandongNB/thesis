package com.thesis.agricoop.production.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.thesis.agricoop.common.Result;
import com.thesis.agricoop.production.VO.PlantingPlanVO;
import com.thesis.agricoop.production.dto.PlanCreateDTO;
import com.thesis.agricoop.production.dto.PlanQueryDTO;
import com.thesis.agricoop.production.dto.PlanUpdateDTO;
import com.thesis.agricoop.production.entity.PlantingPlan;
import com.thesis.agricoop.production.service.MemberService;
import com.thesis.agricoop.production.service.PlantingPlanService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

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
    @PostMapping
    public Result<Void> addPlan(@Valid @RequestBody PlanCreateDTO PlanCreateDTO){
        planingPlanService.addPlan(PlanCreateDTO);
        return Result.success("添加成功",null);
    }
    @GetMapping("/{id}")
    public Result<PlantingPlanVO> getPlan(@PathVariable Integer id){
        return Result.success("查询成功",planingPlanService.getPlan(id));
    }
    @PutMapping("/{id}")
    public Result<PlantingPlanVO> updatePlan(@PathVariable Integer id,
                                             @Valid @RequestBody PlanUpdateDTO planDTO){
        return Result.success("修改成功",
                planingPlanService.updatePlan(id, planDTO));
    }
    @DeleteMapping("/{id}")
    public Result<Void> deletePlan(@PathVariable Integer id){
        planingPlanService.deletePlan(id);
        return Result.success("取消计划成功",null);
    }
}
