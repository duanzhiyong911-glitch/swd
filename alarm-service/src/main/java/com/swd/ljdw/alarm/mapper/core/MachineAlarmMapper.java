package com.swd.ljdw.alarm.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.dto.req.GetCountByCarIdReqDto;
import com.swd.ljdw.alarm.entity.dto.res.AlarmCarCountVo;
import com.swd.ljdw.alarm.entity.dto.res.AlarmCarStaVo;
import com.swd.ljdw.alarm.entity.dto.res.AlarmDayStaVo;
import com.swd.ljdw.alarm.entity.dto.res.GetCountByCarIdResDto;
import com.swd.ljdw.alarm.entity.po.MachineAlarm;
import com.swd.ljdw.api.pojo.alarm.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Mapper
public interface MachineAlarmMapper {
    /**
     * 获取批量车辆的报警总数
     *
     * @Date: 2021/2/2  16:27
     */
    Integer getAlarmCountByCarIds(Map<String,Object> params);


    Integer getEventListTotal(@Param("params") GetEventListPageDto getEventListPageDto);
    
    Integer getEventListTotalJoin(@Param("params") GetEventListPageDto getEventListPageDto);

    List<MachineAlarmVo> getEventListPage(@Param("params") GetEventListPageDto getEventListPageDto);
    
    List<MachineAlarmVo> getEventListPageJoin(@Param("params") GetEventListPageDto getEventListPageDto);
    
    List<MachineAlarmVo> getEventListExJoin(@Param("params") GetEventListDto getEventListPageDto);

    List<MachineAlarmVo> getEventList(@Param("params") GetEventListDto getEventListDto);

    List<MachineAlarm> queryAll(Map<String, Object> params);

    IPage<MachineAlarm> queryPage(Page<Object> of, @Param("params") Map<String, Object> params);

    List<AlarmDayStaVo> staByDay(Map<String, Object> params);

    List<AlarmCountVo> findMachineAlarmByUserView(Map<String, Object> params);

    List<AlarmCarStaVo> staByCar(Map<String, Object> params);

    List<AlarmCountVo> staByAlaramType(Map<String, Object> params);

    List<AlarmCountVo> staBySubFlagAndAlaramType(Map<String, Object> params);

    List<AlarmCarCountVo> getAlarmCountRank(Map<String, Object> params);

    List<AlarmDayStaVo> staAlarmCountByDay(Map<String, Object> params);

//    List<AlarmCarStaVo> staDrivingByUser(Map<String, Object> params);

    List<AlarmCarStaVo> staDrivingByCar(Map<String, Object> params);

    List<AlarmCarStaVo> staGroupAlarmTypeByCar(Map<String, Object> params);

    IPage<MachineAlarm> getByCarIdsAndAlarmTypesPage(Page<Object> of, @Param("params") Map<String, Object> params);

    List<MachineAlarm> getByCarIdsAndAlarmTypes(@Param("params") Map<String, Object> params);

    void add(MachineAlarm machineAlarm);

    List<StaGroupAlarmTypeByCarsVo> staGroupAlarmTypeByCars(Map<String, Object> params);

    GetCountByCarIdResDto getCountByCarId(GetCountByCarIdReqDto resDto);
    
    List<Long> getExitCarIds(GetEventListPageDto reqDto);

    Page<com.swd.ljdw.api.pojo.alarm.api.MachineAlarm> queryDetailApi(@Param("page") Page<com.swd.ljdw.api.pojo.alarm.api.MachineAlarm> page, @Param("carId") Long carId, @Param("alarmTypes") String alarmTypes, @Param("startTime") String startTime, @Param("endTime") String endTime);
    
    List<MachineAlarmVo> staMachineAlarmByCarsAndType(Map<String, Object> params);

    List<AlarmCarStaVo> staDrivingByCarId(Map<String, Object> params);

    void updateExperienceAccountPathPlanAlarm(@Param("time") String time, @Param("carIds") List<Long> carIds);

    /**
     * 根据车辆id和告警时间获取告警信息
     *
     * @param carId     车辆id
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 告警信息
     */
    List<MachineAlarm> getByCarIdAndTime(@Param("carId") Long carId, @Param("startTime") String startTime, @Param("endTime") String endTime);
}
