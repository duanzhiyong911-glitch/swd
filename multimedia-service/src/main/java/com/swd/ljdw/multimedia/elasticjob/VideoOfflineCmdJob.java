package com.swd.ljdw.multimedia.elasticjob;

import com.alibaba.fastjson.JSON;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.api.pojo.device.RemoteRemoteControlReqDto;
import com.swd.ljdw.api.pojo.device.RemoteRemoteControlResDto;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.multimedia.constant.VideoParamNameConstant;
import com.swd.ljdw.multimedia.entity.dto.RemoteControl;
import com.swd.ljdw.multimedia.entity.dto.VideoInfoDto;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Map;
import java.util.Set;

/**
 * openApi视频时长控制任务
 *
 * @author 20438
 */
@Slf4j
@Component
@CustomJob(cron = "0 */1 * * * ?", jobStrategy = JobStrategy.SIMPLE)
public class VideoOfflineCmdJob extends BaseSimpleJob {

    @Autowired
    private CarService carService;

    @Autowired
    private RedisService redisService;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        videoOfflineCmd();
        long end = System.currentTimeMillis();
        log.info("执行openApi视频时长控制任务！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end - start);
    }

    void videoOfflineCmd() {
        Set<String> keys = redisService.smber(RedisConstant.VIDEO_OPEN_API_PLAYING_SETS);
        if (CollectionUtils.isEmpty(keys)) {
            return;
        }
        for (String key : keys) {
            try {
                Map<String, String> sessionData = redisService.getAll(key);
                if (CollectionUtils.isEmpty(sessionData)) {
                    redisService.del(key);
                    redisService.srem(RedisConstant.VIDEO_OPEN_API_PLAYING_SETS, key);
                    continue;
                }
                long startTime = Long.parseLong(sessionData.get("startTime"));
                long durationLimit = Long.parseLong(sessionData.get("durationLimit"));
                if (System.currentTimeMillis() - startTime > durationLimit) {
                    log.info("设备{}的视频播放超时，准备下发断开指令", sessionData.get("deviceId"));

                    RemoteControl remoteControlDto = new RemoteControl();
                    RemoteRemoteControlReqDto remoteRemoteControlReqDto = new RemoteRemoteControlReqDto();
                    VideoInfoDto videoInfoDto = new VideoInfoDto();
                    videoInfoDto.setChannelNumber(Integer.valueOf(sessionData.get("channelNumber")));
                    videoInfoDto.setTag(Integer.valueOf(sessionData.get("tag")));

                    remoteControlDto.setControlType(6);
                    remoteControlDto.setCarId(Long.valueOf(sessionData.get("carId")));
                    remoteControlDto.setParamValue(JSON.toJSONString(videoInfoDto));
                    remoteControlDto.setParamName(VideoParamNameConstant.VIDEO_REAL_CONTROLLER);

                    BeanUtils.copyProperties(remoteControlDto, remoteRemoteControlReqDto);
                    RemoteRemoteControlResDto remoteRemoteControlResDto = carService.remoteControlWithOutToken(remoteRemoteControlReqDto);
                    log.info("关闭实时视频流{}-----{}", JSON.toJSONString(sessionData), JSON.toJSONString(remoteRemoteControlResDto));
                    redisService.del(key);
                    redisService.srem(RedisConstant.VIDEO_OPEN_API_PLAYING_SETS, key);
                }
            } catch (Exception e) {
                log.error("处理视频超时任务失败, key:{}, error:{}", key, e.getMessage(), e);
                redisService.del(key);
                redisService.srem(RedisConstant.VIDEO_OPEN_API_PLAYING_SETS, key);
            }
        }
    }
}
