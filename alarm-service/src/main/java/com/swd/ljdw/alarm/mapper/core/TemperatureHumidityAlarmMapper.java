package com.swd.ljdw.alarm.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.dto.req.TempHumidAlarmDto;
import com.swd.ljdw.alarm.entity.po.TemperatureHumidityAlarm;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 74023
* @description 针对表【temperature_humidity_alarm(温湿度报警记录)】的数据库操作Mapper
* @createDate 2024-07-29 18:42:35
* @Entity com.swd.ljdw.web.pojo.label.TemperatureHumidityAlarm
*/
public interface TemperatureHumidityAlarmMapper extends BaseMapper<TemperatureHumidityAlarm> {
    
    IPage<TemperatureHumidityAlarm> selectListJoin(@Param("page") Page<TemperatureHumidityAlarm> page, @Param("tempHumidAlarmDto") TempHumidAlarmDto tempHumidAlarmDto);
}




