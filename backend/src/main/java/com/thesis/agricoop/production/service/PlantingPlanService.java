package com.thesis.agricoop.production.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.thesis.agricoop.common.IdValidator;
import com.thesis.agricoop.production.VO.PlantingPlanVO;
import com.thesis.agricoop.production.dto.PlanCreateDTO;
import com.thesis.agricoop.production.dto.PlanQueryDTO;
import com.thesis.agricoop.production.dto.PlanUpdateDTO;
import com.thesis.agricoop.production.entity.CoopMember;
import com.thesis.agricoop.production.entity.LandPlot;
import com.thesis.agricoop.production.entity.PlantingPlan;
import com.thesis.agricoop.production.mapper.PlantingPlanMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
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
        LocalDate startDate = planCreateDTO.getStartDate();
        LocalDate endDate = planCreateDTO.getEndDate();
        //判断地块是否存在
        LandPlot plot = plotService.getPlot(planCreateDTO.getPlotId());
        List<PlantingPlan> plans = plantingPlanmapper.selectConflictingPlans(planCreateDTO.getPlotId(),
                planCreateDTO.getStartDate(),
                planCreateDTO.getEndDate(),
                null);
        BigDecimal currentMaxArea = calculateMaxArea(plans,startDate,endDate);
        // 计算最大可申请面积
        BigDecimal availableArea = plot.getAreaMu().subtract(currentMaxArea);

        if(planCreateDTO.getPlannedAreaMu().compareTo(availableArea)>0){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "该时间段内最多可申请" + availableArea + "亩"
            );
        }
        PlantingPlan plan = new PlantingPlan();
        BeanUtils.copyProperties(planCreateDTO, plan);
        try {
            plantingPlanmapper.insert(plan);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "种植计划编号已存在"
            );
        }
    }
    public PlantingPlanVO getPlan(Integer id){
        IdValidator.validate(id);
        PlantingPlanVO plan = plantingPlanmapper.selectPlanById(id);
        if (plan == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "该种植计划不存在"
            );
        }
        return plan;
    }
    public PlantingPlanVO updatePlan(Integer id, PlanUpdateDTO planDTO) {
        if (planDTO.getPlotId() == null
                && planDTO.getCropName() == null
                && planDTO.getPlannedAreaMu() == null
                && planDTO.getStartDate() == null
                && planDTO.getEndDate() == null
                && planDTO.getStatus() == null
                && planDTO.getRemark() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "请至少填写一个需要修改的字段"
            );
        }
        IdValidator.validate(id);
        PlantingPlanVO planVO = getPlan(id);//原数据

        // 校验时优先使用本次传入的值，没传的字段沿用原计划的值。
        Integer plotId = planDTO.getPlotId();
        if (plotId == null) {
            plotId = planVO.getPlotId();
        }

        BigDecimal plannedAreaMu = planDTO.getPlannedAreaMu();
        if (plannedAreaMu == null) {
            plannedAreaMu = planVO.getPlannedAreaMu();
        }

        LocalDate startDate = planDTO.getStartDate();
        if (startDate == null) {
            startDate = planVO.getStartDate();
        }

        LocalDate endDate = planDTO.getEndDate();
        if (endDate == null) {
            endDate = planVO.getEndDate();
        }

        Integer status = planDTO.getStatus();
        if (status == null) {
            status = planVO.getStatus();
        }
        //校验数据是否合规
        if (planVO.getStatus() == 2 || planVO.getStatus() == 3) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "已完成或已取消的计划不能修改"
            );
        }
        if (startDate.compareTo(endDate) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "开始日期不能晚于结束日期"
            );
        }
        if (status == 0 || status == 1) {
            LandPlot plot = plotService.getPlot(plotId);
            List<PlantingPlan> plans =
                    plantingPlanmapper.selectConflictingPlans(
                            plotId, startDate, endDate, id
                    );
            BigDecimal currentMaxArea = calculateMaxArea(plans,startDate,endDate);
            BigDecimal availableArea = plot.getAreaMu().subtract(currentMaxArea);

            if(plannedAreaMu.compareTo(availableArea)>0){
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "无法修改 已超出该地块最大容量：" + availableArea + "亩"
                );
            }
        }
        PlantingPlan plan = new PlantingPlan();
        BeanUtils.copyProperties(planDTO,plan);//想修改的数据
        plan.setId(id);
        int rows = plantingPlanmapper.updateById(plan);
        if (rows == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "该种植计划不存在");
        }
        return getPlan(id);
    }
    public void deletePlan(Integer id){
        IdValidator.validate(id);
        int rows = plantingPlanmapper.cancelPlan(id);
        if (rows == 0) {
            PlantingPlan plan = plantingPlanmapper.selectById(id);

            if (plan == null) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "该种植计划不存在"
                );
            }

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "已完成或已取消的计划不能取消"
            );
        }
    }

    //计算范围时间内最大面积
    public BigDecimal calculateMaxArea(List<PlantingPlan> plans,LocalDate startDate,LocalDate endDate){
        BigDecimal currentMaxArea = BigDecimal.ZERO;
        LocalDate today = LocalDate.now();
        for (LocalDate day = startDate;
             !day.isAfter(endDate);
             day = day.plusDays(1)) {
            BigDecimal currentArea = BigDecimal.ZERO; // 补上这一行
            for (PlantingPlan plan : plans) {
                boolean inRange =
                        day.compareTo(plan.getStartDate()) >= 0
                                && day.compareTo(plan.getEndDate()) <= 0;
                boolean overdue =
                        plan.getStatus() == 1
                                && plan.getEndDate().compareTo(today) < 0;
                if (inRange || (overdue&& !day.isBefore(plan.getStartDate()))) {
                    currentArea = currentArea.add(plan.getPlannedAreaMu());
                }
            }
            if(currentArea.compareTo(currentMaxArea) > 0){
                currentMaxArea = currentArea;
            }
        }
        return currentMaxArea;
    }
}
