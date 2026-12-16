package com.thesis.agricoop.production.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.thesis.agricoop.common.Result;
import com.thesis.agricoop.production.dto.PlotQueryDTO;
import com.thesis.agricoop.production.entity.CoopMember;
import com.thesis.agricoop.production.entity.LandPlot;
import com.thesis.agricoop.production.mapper.PlotMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
public class PlotService {
    private final PlotMapper plotMapper;

    public PlotService(PlotMapper plotMapper) {
        this.plotMapper = plotMapper;
    }

    public Page<LandPlot> getAllPlots(PlotQueryDTO queryDTO){
        String plotNo = queryDTO.getPlotNo();
        String plotName = queryDTO.getPlotName();
        String location = queryDTO.getLocation();
        BigDecimal minAreaMu = queryDTO.getMinAreaMu();
        BigDecimal maxAreaMu = queryDTO.getMaxAreaMu();
        Integer pageNum = queryDTO.getPageNum();
        Integer pageSize = queryDTO.getPageSize();
        if (minAreaMu != null && maxAreaMu != null
                && minAreaMu.compareTo(maxAreaMu) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "最小面积不能大于最大面积"
            );
        }
        //创建分页对象
        Page<LandPlot> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<LandPlot> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(plotNo),LandPlot::getPlotNo,plotNo)
                .like(StringUtils.hasText(plotName),LandPlot::getPlotName,plotName)
                .like(StringUtils.hasText(location),LandPlot::getLocation,location)
                .ge(minAreaMu != null, LandPlot::getAreaMu, minAreaMu)
                .le(maxAreaMu != null, LandPlot::getAreaMu, maxAreaMu)
                .orderByDesc(LandPlot::getId);
        return plotMapper.selectPage(page,wrapper);
    }
}
