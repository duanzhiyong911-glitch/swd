package com.swd.ljdw.device.elasticjob;

import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.device.entity.dto.res.CarBriefInfoResDto;
import com.swd.ljdw.device.service.AlarmService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Slf4j
@Component
@CustomJob(cron = "0 55 */1 * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class AiSimCarsJob extends BaseSimpleJob {

    @Autowired
    private CarService carService;

    @Autowired
    private AlarmService alarmService;

    @Autowired
    private RedisService redisService;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        handleAiSimImeiToRedis();
        long end = System.currentTimeMillis();
        log.info("定时任务901-艾信网络能源更新设备imei号缓存！耗时：{}毫秒", (end-start));
    }

    private void handleAiSimImeiToRedis() {
        List<Long> entIdList = alarmService.getAisimApiEntIdList();
        for (Long entId : entIdList) {
            List<CarBriefInfoResDto> deviceList = carService.getDeviceByEnt(entId);
            if (CollectionUtils.isEmpty(deviceList)) {
                log.info("艾信网络能源账号下的{}，没有设备需要处理", entId);
                return;
            }
            Map<String, String> imeiList = deviceList.stream()
                    .map(CarBriefInfoResDto::getImei)
                    .collect(Collectors.toMap(RedisConstant::getAisimSceneKey, Function.identity()));
            redisService.multiSet(imeiList);
        }
    }

}
