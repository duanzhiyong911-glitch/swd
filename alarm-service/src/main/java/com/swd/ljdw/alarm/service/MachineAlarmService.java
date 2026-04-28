package com.swd.ljdw.alarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.dto.mq.DrivingStatisticsMsgDto;
import com.swd.ljdw.alarm.entity.dto.req.DriveOverViewDto;
import com.swd.ljdw.alarm.entity.dto.req.DrivingBehaviorDto;
import com.swd.ljdw.alarm.entity.dto.req.GetCountByCarIdReqDto;
import com.swd.ljdw.alarm.entity.dto.req.MachineAlarmDto;
import com.swd.ljdw.alarm.entity.dto.res.*;
import com.swd.ljdw.alarm.entity.po.MachineAlarm;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.alarm.api.AlarmGroupByCar;
import com.swd.ljdw.api.pojo.alarm.api.QueryGroupByCarApiDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author LSY
 * @since 2023/8/17
 */
public interface MachineAlarmService {
    Integer getAlarmCountByCarIds(List<Long> carIds, String startTime, String endTime);


    /**
     * 获取事件总数
     * @param getEventListPageDto
     * @return
     */
    Integer getEventListTotal(GetEventListPageDto getEventListPageDto);

    List<MachineAlarmVo> getEventListPage(GetEventListPageDto getEventListPageDto);

    List<MachineAlarmVo> getEventList(GetEventListDto getEventListDto);

    List<MachineAlarm> queryDetail(List<Long> carIds, List<Integer> alarmTypes, String startTime, String endTime);

    List<MachineAlarm> queryDetail(Long carId, List<Integer> alarmTypesArray, String startTime, String endTime);

    IPage<MachineAlarm> queryDetailPage(List<Long> carIds, List<Integer> alarmTypes, String startTime, String endTime, Integer rowCount, Integer pageNO);

    IPage<MachineAlarm> queryDetailPage(Long carId, List<Integer> alarmTypes, String startTime, String endTime, Integer pageSize, Integer pageIndex);

    List<AlarmGroupByDayVo> queryGroupByDay(Long carId, String startTime, String endTime, Integer timeZoneSecond);

    List<AlarmDayStaVo> staByDay(Long carId, String startTime, String endTime, Integer timeZoneSecond);

    List<AlarmCountVo> findMachineAlarmByUserView(MachineAlarmDto machineAlarmVO);

    List<AlarmGroupByCarVo> queryGroupByCar(Long entId, List<CarVo> cars, Long carId, String startTime, String endTime);

    List<AlarmGroupByCarVo> queryGroupByCar(Long entId, List<CarVo> cars, String startTime, String endTime,
                                            Long carId, List<Integer> alarmTypes, Boolean showZero);

    List<AlarmCarStaVo> staByCar(Long entId, Long carId, List<Long> carIds, String startTime, String endTime, List<Integer> alarmTypes);

    List<AlarmCountVo> staByAlaramType(List<Long> carIds, String startTime, String endTime);

    List<AlarmCountVo> staBySubFlagAndAlaramType(Integer subFlag,Long objId, Integer objType,String parentLink, String startTime, String endTime);

    List<AlarmCarCountVo> getAlarmCountRank(List<Long> carIds, String startTime, String endTime, Integer rank);

    List<AlarmDayStaVo> staAlarmCountByDay(List<Long> carIds, String startTime, String endTime, Integer timeZoneSecond);

    JsonResult<AlarmDrivingStaVo> getDriveOverView(DriveOverViewDto req);

    JsonResult<AlarmDrivingStaVo> getDriveOverViewResult(List<Long> cars,String startTime,String endTime);

    JsonResult<List<AlarmDrivingStaVo>> getDriveStaByPage(DriveOverViewDto req);

    void drivingStatistics(DrivingStatisticsMsgDto drivingStatisticsMsgDto);

//    List<AlarmDrivingStaVo> getDriveSta(List<Long> carIds,String startTime,String endTime);

    List<AlarmDrivingStaVo> getDriveSta(List<Long> carIds, String startTime, String endTime);

    void getDriveStaExport(DrivingBehaviorDto req, TokenUser userToken, HttpServletResponse response);

    IPage<MachineAlarm> getByCarIdsAndAlarmTypesPage(List<Long> carIds, List<Integer> alarmTypes, String startTime, String endTime, Integer rowCount, Integer pageNO);

    List<MachineAlarm> getByCarIdsAndAlarmTypes(List<Long> carIds, List<Integer> alarmTypeArray, String startTime, String endTime);

    void add(MachineAlarm machineAlarm);

    List<StaGroupAlarmTypeByCarsVo> staGroupAlarmTypeByCars(StaGroupAlarmTypeByCarsDto staGroupAlarmTypeByCarsDto);

    GetCountByCarIdResDto getCountByCarId(GetCountByCarIdReqDto resDto);
    
    JsonResult<List<Long>> getExitCarIds(GetEventListPageDto reqDto);

    Page<AlarmGroupByCar> queryGroupByCarApi(QueryGroupByCarApiDto queryGroupByCarApiDto);

    Page<com.swd.ljdw.api.pojo.alarm.api.MachineAlarm> queryDetailApi(Long carId, List<Integer> alarmTypesArray, String startTime, String endTime, Integer rowCount, Integer pageNO, Integer mapType, String userName);
    
    List<MachineAlarmVo> staMachineAlarmByCarsAndType(StaGroupAlarmTypeByCarsDto build);

    List<AlarmCarStaVo> staDrivingByCar(Long carId, String startTime, String endTime);

    /**
     * 根据车辆id和告警时间获取告警信息
     *
     * @param carId     车辆id
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 告警信息
     */
    List<MachineAlarm> getByCarIdAndTime(Long carId, String startTime, String endTime);
}
