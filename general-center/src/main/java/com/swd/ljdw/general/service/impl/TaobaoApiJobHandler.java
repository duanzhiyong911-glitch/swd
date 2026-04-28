package com.swd.ljdw.general.service.impl;


import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByDeptReqDto;
import com.swd.ljdw.commons.constant.PointTypeConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.config.properties.TaobaoProperty;
import com.swd.ljdw.general.constant.taobao.TaobaoEventTypeConstant;
import com.swd.ljdw.general.entity.api.taobao.TrackDetail;
import com.swd.ljdw.general.entity.pojo.Position;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.PositionService;
import com.swd.ljdw.general.service.MapService;
import com.swd.ljdw.general.util.AlarmUtil;
import com.swd.ljdw.general.util.HistoryFilterUtil;
import com.swd.ljdw.general.util.openApi.TaobaoSignUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description 淘宝api推送
 * @Author ZCone
 * @Since 2022/5/26 15:40
 */
@Component
@Slf4j
public class TaobaoApiJobHandler {

    @Autowired
    private CarService carService;

    @Autowired
    private PositionService positionService;

    @Autowired
    private MapService mapService;

    @Autowired
    private TaobaoProperty taobaoProperty;

    /**
     * 淘宝api推送位置信息和告警信息
     */
    public void pushTaoBaoPositionMsg(){
        try {
//            List<Car> cars = carService.getCarsByUserId(1768L);
            List<RemoteCarResDto> cars = carService.getCarsByEnt(new RemoteCarsByDeptReqDto(taobaoProperty.getEntIdAlibaba(), true));
            for (RemoteCarResDto car : cars) {
                log.info("淘宝api推送的设备==={}", car.getImei());
                List<TrackDetail> trackDetails = new ArrayList<>();
                // 获取前5分钟的位置信息
                String startTime = DateTimeUtil.getUTCNowTime(DateTimeUtil.getBeforeTime(Calendar.MINUTE, -5));
                String endTime = DateTimeUtil.getUTCNowTime();
                List<Position> positions = positionService.getTaoBaoPosition(car, startTime, endTime);
                // 位置数据为空则不推送
                if (CollectionUtils.isEmpty(positions)) {
                    continue;
                }
                int onlyCount = 0;
                // 过滤出GPS定位和wifi定位的
                List<Position> filterPositions = HistoryFilterUtil.filterPositionByPointType(positions, PointTypeConstant.POINT_TYPE_GPS, PointTypeConstant.POINT_TYPE_WIFI);
                // 按定位时间倒序
                filterPositions = filterPositions.stream().sorted(Comparator.comparing(Position::getPointDt).reversed()).collect(Collectors.toList());
                for (int i = 0; i < filterPositions.size(); i++) {
                    Position pos = filterPositions.get(i);
                    TrackDetail trackDetail = new TrackDetail();
                    trackDetail.setCollection_time(DateTimeUtil.DateTimeToString(DateTimeUtil.StringToDateTime(pos.getPointDt())));
                    trackDetail.setLongitude(pos.getLon());
                    trackDetail.setLatitude(pos.getLat());
                    trackDetail.setSpeed(Double.valueOf(String.valueOf(pos.getSpeed())));
                    // 地址解析
                    String address = mapService.getAddress(pos.getLon(), pos.getLat());
                    trackDetail.setLocation(address);
                    // 事件类型（未报警，入围栏报警，出围栏报警）
                    String eventType = AlarmUtil.getEventType(pos.getAlarm());
                    // 未报警的事件类型只上报一次
                    if (eventType.equals(TaobaoEventTypeConstant.NONE)) {
                        if (onlyCount == 1) {
                           continue;
                        } else {
                            onlyCount++;
                        }
                    }
                    trackDetail.setEvent_type(eventType);
                    trackDetails.add(trackDetail);
                }
                // 推送到淘宝taobao.ais.common.service
                TaobaoSignUtils.getSellerItem(car.getImei(), trackDetails);
            }
        } catch (Exception e) {
            log.error("淘宝TOP服务推送异常，{}", e);
        }
    }
}
