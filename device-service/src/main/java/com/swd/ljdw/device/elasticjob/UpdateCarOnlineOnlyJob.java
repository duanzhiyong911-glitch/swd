package com.swd.ljdw.device.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.mapper.core.CarDao;
import com.swd.ljdw.device.service.LastPositionService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 给移动设备发送心跳数据
 * @Author ZCone
 * @Since 2023/8/4 14:01
 */
@Slf4j
// @Component
// @CustomJob(cron = "0 */5 * * * ?",
//         jobStrategy = JobStrategy.SIMPLE)
public class UpdateCarOnlineOnlyJob extends BaseSimpleJob {

    @Autowired
    private RedisService redisService;

    @Autowired
    private CarDao carDao;

    @Autowired
    private LastPositionService lastPositionService;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        updateCarOnlineOnly();
        long end = System.currentTimeMillis();
        log.info(CharSequenceUtil.format("定时任务023-更新设备在线状态（仅更新online字段）！耗时：{}毫秒",(end-start)));
    }

    /**
     * 给移动设备发送心跳数据
     * */
    private void updateCarOnlineOnly() {
        String nowTime = DateTimeUtil.getNowTime();
        redisService.add(RedisConstant.REDIS_TER_ONLINE_UPDATE, "running," + nowTime);
        // 查找所有激活&未过期的设备
        List<String> imeis = carDao.getActiveAndUnExpiredCars(nowTime);
        Set<String> hashIds = imeis.stream().map(RedisUtil::getTerHashId).collect(Collectors.toSet());
        Map<String, String> hashMap = redisService.hmGetPipeline(hashIds, RedisConstant.REDIS_TER_ONLINE);
        
        try {
            // lastPositionService.onlineUpdate(hashMap.entrySet());
            lastPositionService.onlineUpdate(hashMap.entrySet());
        } catch (Exception e) {
            redisService.add(RedisConstant.REDIS_TER_ONLINE_UPDATE, StringUtil.format("error", "已完成数量" + hashMap.size(), nowTime, DateTimeUtil.getNowTime()));
            throw new RuntimeException(e);
        }
        
        
        /*int count = 0;
        for (String imei : imeis) {
            Object onlineObject = hashMap.get(RedisUtil.getTerHashId(imei));
            if (Objects.isNull(onlineObject)) {
                continue;
            }
            String onlineString = onlineObject.toString();
            if (StringUtils.isNotBlank(onlineString)) {
                try {
                    // 仅更新设备在线状态，减少设备列表在线状态不一致的情况
                    lastPositionService.onlineUpdateOnly(imei, Integer.parseInt(onlineString));
                    count++;
                } catch (Exception e) {
                    redisService.add(RedisConstant.REDIS_TER_ONLINE_UPDATE, StringUtil.format("error", "已完成数量" + count, "imei=" + "863013820327764", nowTime, DateTimeUtil.getNowTime()));
                    throw new RuntimeException(e);
                }
            }
        }*/
        redisService.add(RedisConstant.REDIS_TER_ONLINE_UPDATE, StringUtil.format("success", "已完成数量" + hashMap.size(), nowTime, DateTimeUtil.getNowTime()));
    }

}
