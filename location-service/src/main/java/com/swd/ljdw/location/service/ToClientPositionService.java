package com.swd.ljdw.location.service;


import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.location.entity.dto.appToClient.req.*;
import com.swd.ljdw.location.entity.dto.appToClient.res.*;
import com.swd.ljdw.location.entity.dto.appToClient.ToClientUser;
import com.swd.ljdw.location.entity.dto.position.ToClientPositionHistoryDto;
import com.swd.ljdw.location.entity.po.ToClientPosition;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/12 11:10
 */
public interface ToClientPositionService {

    /**
     * 获取总里程+今日里程
     * @param carId        车辆id
     * @param toClientUser C端用户
     * @return ToClientCarPosVo
     */
    ToClientCarPosVo getTotalMileage(Long carId, ToClientUser toClientUser);

    /**
     * 按周获取设备里程
     * @param carId        车辆id
     * @param toClientUser C端用户
     * @return ToClientPosWeeklyVo
     */
    ToClientPosWeeklyVo getMileageDetailByWeek(Long carId, ToClientUser toClientUser);



    List<ToClientPosition> replayTrack(ToClientUser userToken, ToClientPositionHistoryDto toClientPositionHistoryDto);

    List<ToClientPosition> getReplayTrack(ToClientPositionHistoryDto toClientPositionHistoryDto);

    PageVO<ToClientDistanceStaVo> distanceSta(ToClientDistanceStaDto toClientDistanceStaDto);


    /**
     * 统计概览
     * @param posStaDto 点位统计入参
     * @return ToClientPosStaVo
     */
    ToClientPosStaVo getStaOverviewData(ToClientPosStaDto posStaDto, ToClientUser toClientUser,TokenUser tokenUser);

    /**
     * 里程统计概览
     * @param mileageStaDto 里程统计入参
     * @return ToClientMileageStaVo
     */
    ToClientMileageStaVo getMileageSta(ToClientMileageStaDto mileageStaDto);

    /**
     * 里程统计详单
     * @param mileageStaDto 里程统计入参
     * @return ToClientMileageDetailVo
     */
    List<ToClientMileageDetailVo> getMileageDetail(ToClientMileageStaDto mileageStaDto, TokenUser toClientUser);

    /**
     * 超速统计详单
     * @param overSpeedDetailDto 超速统计详单入参
     * @return ToClientOverSpeedDetailVo
     */
    ToClientOverSpeedDetailVo getOverSpeedDetail(ToClientOverSpeedDetailDto overSpeedDetailDto);

    /**
     * 停留统计详单
     * @param stopDetailDto 停留统计详单入参
     * @return ToClientStopDetailVo
     */
    ToClientStopDetailVo getStopDetail(ToClientStopDetailDto stopDetailDto);
}
