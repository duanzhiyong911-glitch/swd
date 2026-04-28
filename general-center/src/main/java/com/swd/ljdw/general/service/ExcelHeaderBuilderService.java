package com.swd.ljdw.general.service;

import com.swd.ljdw.api.pojo.device.SpeedingDetailsRecord;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.DistanceSta;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.MachineAlarm;
import com.swd.ljdw.general.entity.pojo.handler.StaOverviewHeaderDto;
import com.swd.ljdw.general.entity.pojo.*;

import java.util.List;
import java.util.Map;

public interface ExcelHeaderBuilderService {

    /**
     * 超速详单表头
     * */
    String getOverSpeedDetailTableHeaders(TokenUser user, CarDto car, String startTime, String endTime, List<SpeedingDetailsRecord> speedPositions, String speedUnit);

    /**
     * 停留详单表头
     * */
    String getStopDetailTableHeaders(TokenUser user, CarDto car,String startTime, String endTime, List<StopDetail> stopDetails);

    /**
     * ACC统计详单表头
     * */
    String getAccStaDetailTableHeaders(TokenUser user, Map<Integer, String> translate, Integer timeZone, CarDto car, String startTime, String endTime, ExportTask exportTask);

    /**
     * 行程详单表头
     * */
    String getDistanceStaTableHeaders(TokenUser user, CarDto car,String startTime, String endTime, List<DistanceSta> distanceStas);

    /**
     * 怠速统计表头
     * */
    String getIdlingDetailTableHeaders(TokenUser user, CarDto car,String startTime, String endTime, List<StopDetail> stopDetails);
    /**
     * 怠速统计表头
     * */
    String getIdlingDetailTableHeaders(TokenUser user, CarDto car,String startTime, String endTime, List<StopDetail> stopDetails, ExportTask exportTask);

    /**
     * 告警详单表头
     * */
    String getAlarmStaDetailTableHeaders(TokenUser user, CarDto car, String startTime, String endTime, List<MachineAlarm> machineAlarms, String speedUnit, ExportTask exportTask);

    /**
     * 出入围栏统计
     * */
    String getStatisticTableHeaders(TokenUser user, String startTime, String endTime);

    /**
     * 出入围栏详单表头
     */
    String getInOutFenceDetailTableHeaders(TokenUser user, String startTime, String endTime);

    /**
     * 报表任务,出入围栏详单表头
     */
    String getInOutFenceDetailTableHeaders(TokenUser user, String startTime, String endTime, ExportTask exportTask);

    /**
     * 围栏报警详单表头
     * */
    String getFenceAlarmDetailTableHeaders(TokenUser user, String startTime, String endTime,String speedUnit);

    /**
     *围栏超速详单表头
     */
    String getFenceSpeedingAlarmDetailTableHeaders (TokenUser user, String startTime, String endTime,String speedUnit);

    /**
     * 线路统计
     */
    String routeDetailTableHeaders(TokenUser user, String startTime, String endTime);

    /**
     * 报表任务,线路统计
     */
    String routeDetailTableHeaders(TokenUser user, String startTime, String endTime, String speedUnit, ExportTask exportTask);

    /**
     * 驾驶行为统计导出
     */
    String getDriveStaExportTableHeaders(TokenUser user, String startTime, String endTime, ExportTask exportTaskCar);

    /**
     * 充电统计导出表头
     */
    String getCarChargingStaTableHeaders(TokenUser user);

    /**
     * 报表任务：充电统计导出表头
     */
    String getCarChargingStaTableHeaders(TokenUser user, String startTime, String endTime, ExportTask exportTask);

    /**
     * 打卡明细导出表头
     */
    String getPunchDetailTableHeaders(TokenUser user);

    /**
     * 报表任务，打卡明细导出表头
     */
    String getPunchDetailTableHeaders(TokenUser user, ExportTask exportTask);

    /**
     * 打卡汇总导出表头
     */
    String getPunchStaTableHeaders(TokenUser user);

    /**
     * 报表任务，打卡汇总导出表头
     */
    String getPunchStaTableHeaders(TokenUser user, ExportTask exportTask);

    /**
     * 运行总览导出表头
     */
    String getStaOverviewTableHeaders(TokenUser user);

    /**
     * 报表任务，运行总览导出表头
     */
    String getStaOverviewTableHeaders(TokenUser user, String mileageUnit, ExportTask exportTask, StaOverviewHeaderDto staOverviewHeaderDto);

    /**
     * 里程统计导出表头
     */
    String getMileageStaTableHeaders(TokenUser userString, String startTime, String endTime);

    /**
     * 报警总览表头
     */
    String getAlarmOverviewTableHeaders(TokenUser user, String alarmTypes, ExportTask exportTask, Integer size);


    /**
     * 报警统计表头
     */
    String getAlarmStaTableHeaders(TokenUser user, String alarmTypes, ExportTask exportTask, CarDto car, int count);


    /**
     * 温度统计表头
     */
    String getTemperatureStaHeaders(TokenUser user, String startTime, String endTime, ExportTask exportTask,
                                    ExportTaskCar exportTaskCar, CarDto car);

    /**
     * 条码统计表头
     */
    String getBarCodeStaHeaders(TokenUser user, String startTime, String endTime, ExportTask exportTask);

    /**
     * 离线统计导出表头
     */
    String getOfflineStaTableHeaders(TokenUser user);

    /**
     * 报表任务,离线统计导出表头
     */
    String getOfflineStaTableHeaders(TokenUser user, ExportTask exportTask);

    /**
     * 人员打卡导出表头
     */
    String getPeoplePunchTableHeaders(TokenUser user);

    /**
     * 人员打卡导出表头
     */
    String getPeoplePunchTableHeaders(TokenUser user, ExportTask exportTask);

    /**
     * 载重报表导出表头
     * @param lang
     * @return
     */
    String getLoadReportHeaders(String lang,String speedUnit);

    String getOilOverViewHeader(TokenUser user, String startTime, String endTime);

    String getTempHumidAlarmTaskHeaders(TokenUser user, String startTime, String endTime, String machineName);
}
