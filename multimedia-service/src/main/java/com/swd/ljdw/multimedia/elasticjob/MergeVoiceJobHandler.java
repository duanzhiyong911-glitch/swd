package com.swd.ljdw.multimedia.elasticjob;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.QueryPageUtil;
import com.swd.ljdw.multimedia.entity.dto.CarImeiDto;
import com.swd.ljdw.multimedia.entity.dto.Tr11VoiceAttachInfo;
import com.swd.ljdw.multimedia.entity.dto.Voice;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.service.VoiceService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.service.mq.MQProducerService;
import com.swd.ljdw.multimedia.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author ch
 * @description 录音合并定时任务
 * @create 2024-05-31 16:52
 **/
@Slf4j
@Component
public class MergeVoiceJobHandler {
    @Autowired
    private RedisService redisService;
    @Autowired
    private MQProducerService mqProducerService;
    @Autowired
    private CarService carService;
    @Autowired
    private VoiceService voiceService;

    /**
     * 录音合并事件
     */
    public void mergeVoiceEventV3() {
        while (true) {
            ZSetOperations.TypedTuple<String> tuple = redisService.getLowScore(RedisConstant.VOICE_MERGE_ZSET);
            //无数据处理则退出
            if (tuple == null) {
                log.info("=======无 录音合并设备 需合并=======");
                break;
            }
            String imei = tuple.getValue();
            long voiceRecTime = tuple.getScore().longValue();
            long currentUtcTimeLong = DateTimeUtil.getUTCDate().getTime();
            if (voiceRecTime > currentUtcTimeLong) {
                log.info("录音合并设备：{}，【未达到】自动合包条件，触发时间：{}，当前时间：{}", imei, voiceRecTime, currentUtcTimeLong);
                break;
            }
            redisService.zrem(RedisConstant.VOICE_MERGE_ZSET, imei);
            // 获取所有设备所有会话
            String mergeVoiceSessionIdListKey = getMergeVoiceSessionCollectionKey(imei);
            Set<String> mergeVoiceSessionIdSet = redisService.getSetList(mergeVoiceSessionIdListKey);
            if (CollectionUtils.isEmpty(mergeVoiceSessionIdSet)) {
                log.info("录音合并设备：{}，待合并录音会话为空，【未达到】自动合包条件", imei);
                break;
            }
            for (String sessionId : mergeVoiceSessionIdSet) {
                // 获取会话所有录音
                String mergeVoiceListKey = getMergeVoiceSessionListKey(imei, sessionId);
                List<String> list = redisService.getList(mergeVoiceListKey);
                if (CollectionUtils.isEmpty(list)) {
                    log.info("录音合并设备：{}，合并录音列表未空【未触发】录音合并事件，触发时间：{}，当前时间：{}", imei, voiceRecTime, currentUtcTimeLong);
                    break;
                }
                Voice voice = new Voice();
                voice.setVoiceId(StringUtil.getUUID());
                voice.setImei(imei);
                voice.setRecTime(DateTimeUtil.getUTCNowTime());
                voice.setState(0);
                voice.setVoiceIdentification(0);
                voice.setVoiceQuality(1);
                Tr11VoiceAttachInfo attachInfo = Tr11VoiceAttachInfo.builder()
                        .sessionId(sessionId).build();
                voice.setVoiceExtObj(JSON.toJSONString(attachInfo));
                mqProducerService.sendMergeVoiceEvent(voice);
                log.info("录音合并设备：{}，会话id：{} 【触发】录音合并事件，触发时间：{}，当前时间：{}", imei, sessionId, voiceRecTime, currentUtcTimeLong);
            }
        }
    }

    /**
     * 录音过期处理
     */
    public void voiceExpiredProcess() {
        // 获取当前时间
        long currentTime = System.currentTimeMillis();
        Date currentDate = new Date(currentTime);
        Date oneMonthAgo = DateUtil.offset(currentDate, DateField.MONTH, -1);

        List<Integer> mergeVoiceMachineTypes = MachineTypeID.mergeVoiceMachineType;
        Integer count = carService.getActiveCountDeviceByMachineType(mergeVoiceMachineTypes);
        if (count < UserConstant.MAX_COUNT && count > 0) {
            Map<String, Object> page = QueryPageUtil.getQueryPage(1, count);
            page.put("machineTypeIds", mergeVoiceMachineTypes);
            List<CarImeiDto> carImeiDtos = carService.getActivateDeviceByMachineType(page);
            List<String> imeiList = carImeiDtos.stream()
                    .map(CarImeiDto::getImei)
                    .collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(imeiList)) {
                voiceService.deleteVoiceByImeis(imeiList, oneMonthAgo);
            } else {
                log.info("合并录音文件 无录音文件过期");
            }
        } else {
            int times = count / UserConstant.MAX_COUNT + 1;
            for (int i = 1; i <= times; i++) {
                Map<String, Object> page = QueryPageUtil.getQueryPage(i, UserConstant.MAX_COUNT);
                List<CarImeiDto> carImeiDtos = carService.getActivateDeviceByMachineType(page);
                List<String> imeiList = carImeiDtos.stream()
                        .map(CarImeiDto::getImei)
                        .collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(imeiList)) {
                    voiceService.deleteVoiceByImeis(imeiList, oneMonthAgo);
                } else {
                    log.info("合并录音文件 无录音文件过期");
                }
            }
        }
    }

    private String getMergeVoiceSessionCollectionKey(String imei) {
        return String.format(RedisConstant.MERGE_VOICE_SESSION_COLLECTION_PREFIX, imei);
    }

    /**
     * 获取合并录音队列键
     *
     * @param imei
     * @return
     */
    public String getMergeVoiceSessionListKey(String imei, String sessionId) {
        return String.format(RedisConstant.MERGE_VOICE_LIST_SESSION_ID_PREFIX, imei, sessionId);
    }

    public String getMergeVoiceListKey(String imei) {
        return String.format("%s:%s", RedisConstant.MERGE_VOICE_PREFIX, imei);
    }


    private Integer getMergeVoiceConfigSize(String imei) {
        String mergeVoiceConfig = redisService.get(RedisConstant.MERGE_VOICE_CONFIG_PREFIX + imei);
        // 此处需要转成分钟 代表1分钟，与设备段约定为最小1分钟一个包，判断是否需要合并录音包
        return Optional.ofNullable(mergeVoiceConfig)
                .filter(StringUtil::isNotEmpty)
                .map(Integer::valueOf)
                .map(item -> item / 60)
                .filter(size -> size >= 1)
                .orElse(1);
    }


    /**
     * 除法向上取整
     *
     * @param dividend 被除数
     * @param divisor  除数
     * @return 向上取整的结果
     */
    public int ceilDivide(int dividend, int divisor) {
        if (divisor == 0) {
            throw new ArithmeticException("除数不能为0");
        }
        return (dividend + divisor - 1) / divisor;
    }
}
