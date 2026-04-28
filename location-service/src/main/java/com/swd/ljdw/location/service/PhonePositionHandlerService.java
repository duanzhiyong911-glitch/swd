package com.swd.ljdw.location.service;

import com.swd.ljdw.api.pojo.location.mileage.TodayMileageVo;
import com.swd.ljdw.api.pojo.location.phone.*;
import com.swd.ljdw.api.pojo.location.position.TrackParamDto;
import com.swd.ljdw.api.pojo.location.position.TrackPoint;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * The interface Phone position handler service.
 */
public interface PhonePositionHandlerService {

    /**
     * 手机设备-行程记录（1.4.0）
     *
     * @param params the params
     * @return the phone route sta vo
     */
    PhoneRouteStaVO routeSta(@RequestBody PhoneStaDTO params);

    /**
     * 手机设备-停留统计（1.4.0）
     *
     * @param params the params
     * @return the phone stop sta vo
     */
    PhoneStopStaVO stopSta(PhoneStaDTO params);

    /**
     * 手机设备-移动统计（1.4.0）
     *
     * @param params the params
     * @return the phone move sta vo
     */
    PhoneMoveStaVO moveSta(@RequestBody PhoneStaDTO params);

    /**
     * 手机设备-数据总览（1.4.0）
     *
     * @param params the params
     * @return the phone data overview vo
     */
    PhoneDataOverviewVO dataOverview(PhoneStaDTO params);

    /**
     * 手机设备-轨迹回放（1.4.0）
     *
     * @param params 传入参数
     * @return list list
     */
    List<TrackPoint> replayTrack(@RequestBody TrackParamDto params);

    TodayMileageVo getTodayMileage(Long deviceId, Integer sceneType, String startTime, String endTime);
}
