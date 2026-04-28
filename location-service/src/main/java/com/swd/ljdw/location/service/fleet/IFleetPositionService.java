package com.swd.ljdw.location.service.fleet;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.entity.fleet.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface IFleetPositionService {


    /**
     * 获取历史轨迹
     *
     * @param req
     * @return
     */
    List<FleetTrackSharingResp> queryHistory(FleetTrackSharingReq req, TokenUser user);


    FleetMileageAnalysisResp analysisCarInfo(FleetMileageAnalysisReq fleetMileageAnalyseDTO, TokenUser tokenUser);

    void downLoadPosition(TokenUser user, FleetTrackSharingReq req, HttpServletResponse response);

    JsonResult<List<FleetCarStatementResp>> stateStatistics(FleetCarStatementReq fleetCarStatementDTO, TokenUser user);

    void statusStatisticsDownload(FleetCarStatementDownloadReq req, TokenUser user, HttpServletResponse response, String lang);

    FleetHistoryPositionResp queryHistoryPosition(FleetHistoryPositionReq req);

    List<FleetSpeedAndMileageStatisticResp> speedAndMileagesStatistics(FleetSpeedAndMileageStatisticReq req, TokenUser tokenUser);

    Page<FleetDrivingStatisticsResp> drivingStatisticsList(FleetDrivingStatisticsReq req, TokenUser user);

    List<FleetMileageStatisticsResp> mileageStatistics(FleetMileageStatisticsReq req, TokenUser user);

    void mileageStatisticsDownload(FleetMileageStatisticsReq req, HttpServletResponse response, TokenUser user);

    void drivingStatisticsListDownload(FleetDrivingStatisticsExportReq req, TokenUser user, HttpServletResponse response);
}
