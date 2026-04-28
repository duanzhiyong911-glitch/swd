package com.swd.ljdw.location.service;

import com.swd.ljdw.api.pojo.device.SpeedingDetailsRecord;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaResDto;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaResV2Dto;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaStatisticsV2Vo;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.location.entity.dto.business.OilStaBo;
import com.swd.ljdw.location.entity.dto.business.OilStaReq;
import com.swd.ljdw.location.entity.fleet.FleetCarStatementDownloadReq;

import java.util.List;

public interface ExcelHeaderBuilderService {

    /**
     * 油量统计详单表头
     * @param userDto 导出用户
     * @param car 导出车辆
     * @param req 请求结果
     * @param oilStaBo 详情数据
     * */
    String getOilStaTableHeaders(TokenUser userDto, CarDto car, OilStaReq req, OilStaBo oilStaBo);

    /**
     * 车队轨迹回放导出
     */
    String getFleetQueryHistoryTableHeaders(TokenUser user, CarDto car, Integer timeZoneSecond, String startTime, String endTime, Integer mileage, String speedUnit);

    /**
     * 超速详单表头
     * */
    String getOverSpeedDetailTableHeaders(TokenUser userDto, CarDto car, String startTime, String endTime, List<SpeedingDetailsRecord> speedPositions, String speedUnit);

    /**
     * 停留详单表头
     * */
    String getStopDetailTableHeaders(TokenUser userDto, CarDto car, String startTime, String endTime, List<StopDetail> stopDetails);

    /**
     * 行程详单表头
     * */
    String getDistanceStaTableHeaders(TokenUser userDto, CarDto car, String startTime, String endTime, List<DistanceStaResDto> distanceStaResDtos, String mileagePerfence);

    /**
     * 行程详单表头
     * */
    String getDistanceStaTableHeadersV2(TokenUser userDto, CarDto car, String startTime, String endTime, List<DistanceStaResV2Dto> distanceStaResDtos, DistanceStaStatisticsV2Vo distanceStaStatisticsV2Vo, String mileagePerfence);

    /**
     * 怠速统计表头
     * */
    String getIdlingDetailTableHeaders(TokenUser userDto, CarDto car, String startTime, String endTime, List<StopDetail> stopDetails);

    /**
     * 充电统计导出表头
     */
    String getCarChargingStaTableHeaders(String lang);

    /**
     * 轨迹回放导出
     */
    String getQueryHistoryTableHeaders(TokenUser userDto, String carNo, Integer timeZoneSecond, String startTime, String endTime, Integer mileage, Long driveTime, String speedUnit, String stateParams);

    /**
     * 怠速统计PDF导出
     */
    String getIdlingDetailPDFTableHeaders(TokenUser userDto);

    /**
     * 运行总览导出表头
     */
    String getStaOverviewTableHeaders(String lang, String mileageUnit);

    /**
     * 里程统计导出表头
     */
    String getMileageStaTableHeaders(TokenUser userDto,String speedUnit, String mileageUnit, CarDto carDto, String startTime, String endTime);

    String getDrivingAnalysisHeaders(TokenUser user);

    String getStatusStatisticsTableHeader(CarDto car, FleetCarStatementDownloadReq req, String lang, TokenUser timeZoneSecond);

    String getFleetDrivingStatisticsTableHeaders(TokenUser user, String startTime, String endTime, String mileagePreference);
    
    String getOilDetailExportTableHeaders(TokenUser user, String startTime, String endTime, String machineName);
    
    String getOilOverViewHeader(TokenUser user, String startTime, String endTime);
}
