package com.swd.ljdw.alarm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.alarm.entity.dto.mq.LabelPointHistoryDto;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.dto.req.AlarmDetailDto;
import com.swd.ljdw.alarm.entity.dto.req.TempHumidAlarmDetailDto;
import com.swd.ljdw.alarm.entity.dto.req.TempHumidAlarmDto;
import com.swd.ljdw.alarm.entity.dto.res.CarTempHumidAlarmDetail;
import com.swd.ljdw.alarm.entity.dto.res.TempHumidAlarmVo;
import com.swd.ljdw.alarm.entity.po.TemperatureHumidityAlarm;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;

import javax.servlet.http.HttpServletResponse;
import java.util.Collection;
import java.util.List;

/**
* @author 74023
* @description 针对表【temperature_humidity_alarm(温湿度报警记录)】的数据库操作Service
* @createDate 2024-07-29 18:42:35
*/
public interface TemperatureHumidityAlarmService extends IService<TemperatureHumidityAlarm> {
    
    /**
     * 保存开始报警
     *
     * @param imei imei号
     * @param startPointDt 开始时间
     * @param labelPointHistory 子标签数据
     * @param alarmTypeId 报警类型
     * @return 数据库id
     */
    Long saveStartAlarm(String imei, String startPointDt, LabelPointHistoryDto labelPointHistory, int alarmTypeId);
    
    /**
     * 保存开始报警
     * @param imei imei号
     * @param position 位置信息
     * @param alarmTypeId 报警类型
     * @return 数据库id
     */
    Long saveStartAlarm(String imei, PositionDto position, Integer alarmTypeId);
    
    /**
     * 保存结束报警
     * @param id 报警表id
     * @param endPointDt 结束时间
     * @return
     */
    void saveEndAlarm(Long id, String endPointDt);
    
    /**
     * 获取温湿度报警记录
     *
     * @param tempHumidAlarmDto
     * @param carIds
     * @return
     */
    TempHumidAlarmVo queryTempAndHumidAlarm(TempHumidAlarmDto tempHumidAlarmDto, Long carId);
    
    /**
     * 导出温湿度报警汇总记录
     *
     * @param user
     * @param tempHumidAlarmDto
     * @param carIds
     * @param response
     */
    void queryTempAndHumidAlarmExport(TokenUser user, TempHumidAlarmDto tempHumidAlarmDto, Long carId, HttpServletResponse response);
    
    /**
     * 获取报警详情
     *
     * @param alarmDetailDto
     * @param mapType
     * @return
     */
    JsonResult<List<CarTempHumidAlarmDetail>> queryAlarmDetail(TempHumidAlarmDetailDto alarmDetailDto, Integer mapType);

    /**
     * 获取报警详情
     *
     * @param alarmDetailDto
     * @param mapType
     * @return
     */
    JsonResult<List<CarTempHumidAlarmDetail>> checkVersionAndQueryAlarmDetail(TempHumidAlarmDetailDto alarmDetailDto, Integer mapType);
    
    /**
     * 导出报警详情
     *
     * @param user
     * @param alarmDetailDto
     * @param mapType
     * @param response
     */
    void queryAlarmDetailExport(TokenUser user, TempHumidAlarmDetailDto alarmDetailDto, Integer mapType, HttpServletResponse response);

}
