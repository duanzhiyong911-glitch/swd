package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Pair;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.constant.FuelTankTypeEnum;
import com.swd.ljdw.alarm.convertor.StealIntervalsConvertor;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.po.StealIntervals;
import com.swd.ljdw.alarm.mapper.core.StealIntervalsMapper;
import com.swd.ljdw.alarm.service.StealIntervalsService;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.pojo.alarm.RemoteStealIntervals;
import com.swd.ljdw.commons.constant.FuelTankTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Description 针对表【t_steel_intervals(偷油记录表)】的数据库操作Service实现
 * @Author wangyi
 * @Date 2024-11-01
 */
@Service
@Slf4j
public class StealIntervalsServiceImpl extends ServiceImpl<StealIntervalsMapper, StealIntervals>
        implements StealIntervalsService {
    
    @Autowired
    private StealIntervalsMapper stealIntervalsMapper;
    /**
     * 储存偷油结束记录至数据库
     *
     * @param stealPoint
     * @param curPosition
     * @param curOil
     * @param curTime
     */
    @Override
    public void saveEndSteelRecord(Pair<BigDecimal, LocalDateTime> stealPoint, PositionDto curPosition, BigDecimal curOil, LocalDateTime curTime, Integer fuelTankType) {
        // 油箱号码：0 总油箱，1 主油箱，2 副油箱1号
        Integer oilNum = fuelTankType.equals(FuelTankTypeEnum.MAIN_FUEL_TANK.getType()) ? 1 : 2;
        StealIntervals stealIntervals = this.getStealIntervals(stealPoint, curPosition.getImei(), oilNum);
        if (stealIntervals == null) {
            log.debug("【{}】:{}未储存初始偷油记录,初始记录为: {}", fuelTankType == 0 ? "主油箱" : "副油箱", curPosition.getImei(), JSON.toJSONString(stealPoint));
            return;
        }
        // 储存偷油数据至数据库
        stealIntervals.setEndOil(curOil.doubleValue());
        stealIntervals.setEndLon(curPosition.getLon());
        stealIntervals.setEndLat(curPosition.getLat());
        stealIntervals.setEndTime(curPosition.getPointDt().substring(0, 19));
        stealIntervals.setTotalRefuelTimes(Duration.between(stealPoint.getValue(), curTime).getSeconds());
        stealIntervals.setVolume(stealPoint.getKey().subtract(curOil).doubleValue());
        stealIntervals.setUpdateTime(DateTimeUtil.getUTCNowTime());
        stealIntervalsMapper.updateById(stealIntervals);
    }

    /**
     * 储存偷油开始记录至数据库
     *
     * @param prePosition
     * @param preOil
     */
    @Override
    public void saveStartSteelRecord(PositionDto prePosition, BigDecimal preOil, Integer fuelTankType) {
        // 0 总油箱，1 主油箱，2 副油箱1号
        Integer oilNum = fuelTankType.equals(FuelTankTypeEnum.MAIN_FUEL_TANK.getType()) ? 1 : 2;
        StealIntervals stealIntervals = StealIntervals.builder()
                .imei(prePosition.getImei())
                // 默认计算总油箱
                .oilNum(oilNum)
                .lat(prePosition.getLat())
                .lon(prePosition.getLon())
                .startOil(preOil.doubleValue())
                .startTime(prePosition.getPointDt().substring(0, 19))
                .status(2)
                .totalRefuelTimes(0L)
                .volume(0.0)
                .createTime(DateTimeUtil.getUTCNowTime())
                .updateTime(DateTimeUtil.getUTCNowTime())
                .build();
        stealIntervalsMapper.insert(stealIntervals);
    }

    /**
     * 删除记录
     *
     * @param stealPoint
     * @param imei
     */
    @Override
    public void deleteStartSteelRecord(Pair<BigDecimal, LocalDateTime> stealPoint, String imei, Integer fuelTankType) {
        Integer oilNum = fuelTankType.equals(FuelTankTypeEnum.MAIN_FUEL_TANK.getType()) ? 1 : 2;
        StealIntervals stealIntervals = this.getStealIntervals(stealPoint, imei, oilNum);
        
        if (stealIntervals == null) {
            log.info("【{}】:{}未储存初始偷油记录,初始记录为: {}", fuelTankType == 0 ? "主油箱" : "副油箱", imei, JSON.toJSONString(stealPoint));
            return;
        }
        if (StringUtil.isNotBlank(stealIntervals.getEndTime())) {
            log.info("【{}】:{}偷油记录有效,不清除记录,初始记录为: {}", fuelTankType == 0 ? "主油箱" : "副油箱", imei, JSON.toJSONString(stealPoint));
            return;
        }
        stealIntervalsMapper.deleteById(stealIntervals.getId());
    }
    
    @Override
    public List<RemoteStealIntervals> getList(LambdaQueryWrapper<StealIntervals> wrapper) {
        List<StealIntervals> stealIntervals = stealIntervalsMapper.selectList(wrapper);
        return StealIntervalsConvertor.INSTANCE.entityListToRemoteList(stealIntervals);
    }
    
    /**
     * 根据偷油标记获取偷油记录
     * @param stealPoint
     * @param imei
     * @return
     */
    private StealIntervals getStealIntervals(Pair<BigDecimal, LocalDateTime> stealPoint, String imei, Integer oilNum) {
        String startTime = LocalDateTimeUtil.format(stealPoint.getValue(), DateTimeUtil.FULL_DATE_TIME_FORMATTER);
        LambdaQueryWrapper<StealIntervals> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StealIntervals::getImei, imei)
                .eq(StealIntervals::getStartTime,startTime)
                .eq(StealIntervals::getOilNum, oilNum)
                .eq(StealIntervals::getStartOil, stealPoint.getKey().doubleValue());
        return stealIntervalsMapper.selectOne(wrapper);
    }
}
