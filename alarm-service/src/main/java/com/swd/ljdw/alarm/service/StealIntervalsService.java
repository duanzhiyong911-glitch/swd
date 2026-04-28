package com.swd.ljdw.alarm.service;


import cn.hutool.core.lang.Pair;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.po.StealIntervals;
import com.swd.ljdw.api.pojo.alarm.RemoteStealIntervals;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Description StealIntervalsService
 * @Author wangyi
 * @Date 2024-11-01
 */
public interface StealIntervalsService extends IService<StealIntervals> {
    
    void saveEndSteelRecord(Pair<BigDecimal, LocalDateTime> stealPoint, PositionDto curPosition, BigDecimal curOil, LocalDateTime curTime, Integer fuelTankType);

    void saveStartSteelRecord(PositionDto prePosition, BigDecimal preOil, Integer fuelTankType);
    
    void deleteStartSteelRecord(Pair<BigDecimal, LocalDateTime> stealPoint, String imei, Integer fuelTankType);
    
    List<RemoteStealIntervals> getList(LambdaQueryWrapper<StealIntervals> wrapper);
}
