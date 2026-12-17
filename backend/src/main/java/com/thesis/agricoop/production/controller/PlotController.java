package com.thesis.agricoop.production.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.thesis.agricoop.common.Result;
import com.thesis.agricoop.production.dto.PlotCreateDTO;
import com.thesis.agricoop.production.dto.PlotQueryDTO;
import com.thesis.agricoop.production.dto.PlotUpdateDTO;
import com.thesis.agricoop.production.entity.LandPlot;
import com.thesis.agricoop.production.service.PlotService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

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
    @GetMapping("/{id}")
    public Result<LandPlot> getPlot(@PathVariable Integer id){
        return Result.success("查询成功",plotService.getPlot(id));
    }
    @PostMapping
    public Result<Void> addPlot(@Valid @RequestBody PlotCreateDTO plotDTO){
        plotService.addPlot(plotDTO);
        return Result.success("新增成功",null);
    }
    @PutMapping("/{id}")
    public Result<Void> updatePlot(@PathVariable Integer id,
                                   @Valid @RequestBody PlotUpdateDTO plotDTO){
        plotService.updatePlot(id,plotDTO);
        return Result.success("修改成功",null);
    }
    @DeleteMapping("/{id}")
    public Result<Void> deletePlot(@PathVariable Integer id){
        plotService.deletePlot(id);
        return Result.success("删除成功",null);
    }
}
