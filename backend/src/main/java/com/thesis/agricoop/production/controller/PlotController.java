package com.thesis.agricoop.production.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.thesis.agricoop.common.Result;
import com.thesis.agricoop.production.dto.PlotQueryDTO;
import com.thesis.agricoop.production.entity.LandPlot;
import com.thesis.agricoop.production.service.PlotService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/plots")
public class PlotController {
    private final PlotService plotService;
    public PlotController(PlotService plotService){
        this.plotService = plotService;
    }
    @GetMapping
    public Result<Page<LandPlot>> getAllPlots(
            @Valid @ModelAttribute PlotQueryDTO queryDTO){
        return Result.success("查询成功",plotService.getAllPlots(queryDTO));
    }
}
