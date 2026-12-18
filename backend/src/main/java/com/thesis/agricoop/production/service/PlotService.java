package com.thesis.agricoop.production.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.thesis.agricoop.common.IdValidator;
import com.thesis.agricoop.production.dto.PlotCreateDTO;
import com.thesis.agricoop.production.dto.PlotQueryDTO;
import com.thesis.agricoop.production.dto.PlotUpdateDTO;
import com.thesis.agricoop.production.entity.LandPlot;
import com.thesis.agricoop.production.mapper.PlotMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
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

    public LandPlot getPlot(Integer id) {
        IdValidator.validate(id);
        LandPlot plot = plotMapper.selectById(id);
        //判断地块是否存在
        if(plot == null){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "该地块不存在"
            );
        }
        return plot;
    }

    public void addPlot(PlotCreateDTO plotDTO){
        LandPlot plot = new LandPlot();
        BeanUtils.copyProperties(plotDTO,plot);
        try {
            plotMapper.insert(plot);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "地块编号已存在"
            );
        }
    }

    public LandPlot updatePlot(Integer id, PlotUpdateDTO plotUpdateDTO) {
        if (plotUpdateDTO.getPlotName() == null
                && plotUpdateDTO.getLocation() == null
                && plotUpdateDTO.getAreaMu() == null
                && plotUpdateDTO.getSoilType() == null
                && plotUpdateDTO.getRemark() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "请至少填写一个需要修改的字段"
            );
        }

        IdValidator.validate(id);

        // 用新对象只提交本次修改的字段，未传的字段保留数据库原值。
        LandPlot plot = new LandPlot();
        BeanUtils.copyProperties(plotUpdateDTO, plot);
        plot.setId(id);
        int rows = plotMapper.updateById(plot);
        if (rows == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "该地块不存在");
        }
        return getPlot(id);
    }

    public void deletePlot(Integer id) {
        IdValidator.validate(id);
        int rows = plotMapper.deleteById(id);
        if (rows == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "该地块不存在");
        }
    }
}
