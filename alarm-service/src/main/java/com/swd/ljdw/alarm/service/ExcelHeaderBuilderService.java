package com.swd.ljdw.alarm.service;


import com.swd.ljdw.alarm.entity.dto.req.DrivingBehaviorDto;
import com.swd.ljdw.api.pojo.alarm.AlarmDrivingStaVo;
import com.swd.ljdw.alarm.entity.dto.res.CarVo;
import com.swd.ljdw.alarm.entity.po.MachineAlarm;
import com.swd.ljdw.commons.pojo.TokenUser;

import java.util.List;

public interface ExcelHeaderBuilderService {

    /**
     * 驾驶详单表头
     * */
    String getDriveDataTableHeaders(TokenUser user, CarVo car, AlarmDrivingStaVo sta, DrivingBehaviorDto req);

    /**
     * 告警详单表头
     * */
    String getAlarmStaTableHeaders(TokenUser user, CarVo car, String startTime, String endTime, List<MachineAlarm> machineAlarms);

    /**
     * 出入围栏统计
     * */
    String getStatisticTableHeaders(TokenUser user, String startTime, String endTime);

    /**
     * 出入围栏详单表头
     */
    String getInOutFenceDetailTableHeaders(TokenUser user, String startTime, String endTime);

    /**
     * 围栏报警详单表头
     * */
    String getFenceAlarmDetailTableHeaders(TokenUser user, String startTime, String endTime,String speedUnit);

    String routeDetailTableHeaders(TokenUser user, String startTime, String endTime, String speedUnit);

    /**
     * 驾驶行为统计导出
     */
    String getDriveStaExportTableHeaders(TokenUser user, String startTime, String endTime);

    /**
     * 充电统计导出表头
     */
    String getCarChargingStaTableHeaders(TokenUser user);
    
    /**
     * 导出温湿度报警汇总记录
     * @param user
     * @param startTime
     * @param endTime
     * @return
     */
    String getTempHumidAlarmHeaders(TokenUser user, String startTime, String endTime);
    
    /**
     * 温湿度报警明细导出任务
     * @param user
     * @param startTime
     * @param endTime
     * @param machineName
     * @return
     */
    String getTempHumidAlarmDetailHeaders(TokenUser user, String startTime, String endTime, String machineName);
}
