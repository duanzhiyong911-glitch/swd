package com.swd.ljdw.location.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.constant.PointTypeGroupConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.constant.WebMapType;
import com.swd.ljdw.location.entity.dto.business.OilStatTaskMsg;
import com.swd.ljdw.location.entity.po.OilVolumeAnalysis;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.entity.vo.OilVolumeAnalysisRes;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.service.CalibrateService;
import com.swd.ljdw.location.service.OilVolumeAnalysisService;
import com.swd.ljdw.location.service.PositionService;
import com.swd.ljdw.location.service.fleet.impl.HistoryFilterWebUtil;
import com.swd.ljdw.location.util.HistoryFilterUtil;
import com.swd.ljdw.location.util.OilStatisticsHandler;
import com.swd.ljdw.location.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Description OilStatTaskConsumer
 * @Author wangyi
 * @Date 2024-11-02
 */
@Service
@Slf4j
@Component
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_OIL_STAT_TASK,
        consumerGroup = RocketMQConstant.GROUP_OIL_STAT_TASK)
public class OilStatTaskConsumer implements RocketMQListener<String> {

    @Autowired
    private OilVolumeAnalysisService oilVolumeAnalysisService;
    @Autowired
    private OilStatisticsHandler oilStatisticsHandler;
    @Autowired
    private PositionService positionService;
    @Autowired
    private CarService carService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private HistoryFilterWebUtil historyFilterWebUtil;


    @Override
    public void onMessage(String msg) {
        log.info("oil_stat_task接收到消息:{}", msg);
        try {
            if (StringUtils.isBlank(msg)) {
                return;
            }
            OilStatTaskMsg data = JSON.parseObject(msg, OilStatTaskMsg.class);
            String imei = data.getImei();

            CarDto car = carService.getByImei(imei);
            if (Objects.isNull(car)) {
                log.error("车辆不存在");
                return;
            }
            if (StringUtil.isBlank(data.getImei()) || StringUtil.isBlank(data.getStartTime()) || StringUtil.isBlank(data.getEndTime())) {
                log.error("油量归档统计失败,数据格式异常：{}", msg);
                return;
            }
            //查询轨迹
            List<Position> positions = getByImeiAndTime(imei, data.getStartTime(), data.getEndTime(), data.getMapType());
            positions = HistoryFilterUtil.filterPositionByPointType(positions, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
            List<Position> trackPositions = historyFilterWebUtil.filterPosition(true, car, positions, null, true);
            // 筛出油量统计数据
            OilVolumeAnalysisRes oilVolumeRes = oilStatisticsHandler.getOilVolumeAnalyses(trackPositions, car);
            List<OilVolumeAnalysis> refuelingInterval = oilVolumeRes.getCurCollect();
            if (CollectionUtils.isEmpty(refuelingInterval)) {
                log.info("无定位点，油量归档统计成功：{}", msg);
                return;
            }
            boolean res = oilVolumeAnalysisService.saveBatch(refuelingInterval);
            if (res) {
                log.info("油量归档统计成功：{}", msg);
            } else {
                log.error("油量归档统计失败：{}", msg);
            }


        } catch (Exception e) {
            log.error("oil_stat_task消费异常,消息:{}", msg, e);
        }
    }

    public List<Position> getByImeiAndTime(String imei, String startTime, String endTime, Integer mapType) {
        Map<String, Object> params = new HashMap<>();
        params.put("imei", imei);
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        List<Position> positions = positionService.getByImeiAndTime(imei, startTime, endTime, WebMapType.BAIDU.getCode());
        if (!positions.isEmpty() && mapType != null) {
            //轨迹校准
            calibrateService.calPosition(positions, mapType);
        }
        return positions;
    }
}
