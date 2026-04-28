package com.swd.ljdw.device.elasticjob;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.StatisticsBatchCarIdDto;
import com.swd.ljdw.device.entity.pojo.StatisticsBatchImeiDto;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.mq.MQProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zcone
 */
@Slf4j
@Component
@CustomJob(cron = "0 0 */1 * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class StatisticsBatchJob extends BaseSimpleJob {

    @Autowired
    private CarService carService;

    @Autowired
    private MQProducer mqProducer;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        statisticsBatchCars();
        long end = System.currentTimeMillis();
        log.info("统计报表设备分批推送！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
    }

    private void statisticsBatchCars() {
        String nowTimeWholeHour = DateTimeUtil.getNowTimeWholeHour();
        Long maxCarId = carService.getMaxCarId();
        Long curCarId = 0L;
        int size = 500;
        while (curCarId <= maxCarId) {
            List<Car> cars = carService.getActiveCarIdsLimitSize(curCarId, nowTimeWholeHour, size);
            if (CollUtil.isEmpty(cars)) {
                break;
            }
            curCarId = cars.get(cars.size() - 1).getCarId();
            sendMq(cars, nowTimeWholeHour);
        }
    }

    private void sendMq(List<Car> cars, String statisticsTime) {
        List<Long> carIds = new ArrayList<>();
        List<String> imeiList = new ArrayList<>();
        for (Car car : cars) {
            carIds.add(car.getCarId());
            imeiList.add(car.getImei());
        }
        StatisticsBatchCarIdDto carIdDto = new StatisticsBatchCarIdDto();
        carIdDto.setCarIds(carIds);
        carIdDto.setStatisticsTime(statisticsTime);
        MqMsg<StatisticsBatchCarIdDto> carIdMqMsg = new MqMsg<>();
        carIdMqMsg.setData(carIdDto);
        mqProducer.send(RocketMQConstant.TOPIC_STATISTICS_ID + ":" + RocketMQConstant.TAG_STATISTICS_ID_ALARM, JSON.toJSONString(carIdMqMsg));

        StatisticsBatchImeiDto imeiDto = new StatisticsBatchImeiDto();
        imeiDto.setImeiList(imeiList);
        imeiDto.setStatisticsTime(statisticsTime);
        MqMsg<StatisticsBatchImeiDto> imeiMqMsg = new MqMsg<>();
        imeiMqMsg.setData(imeiDto);
        mqProducer.send(RocketMQConstant.TOPIC_STATISTICS_IMEI + ":" + RocketMQConstant.TAG_STATISTICS_IMEI_LOCATION, JSON.toJSONString(imeiMqMsg));
    }

}
