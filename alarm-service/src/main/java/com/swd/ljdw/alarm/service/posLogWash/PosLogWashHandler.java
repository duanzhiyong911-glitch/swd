package com.swd.ljdw.alarm.service.posLogWash;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.service.MQProducer;
import com.swd.ljdw.alarm.service.RedisService;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.feign.device.RemoteLastPositionService;
import com.swd.ljdw.api.feign.location.RemotePositionService;
import com.swd.ljdw.api.pojo.device.LastPosDto;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.result.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Predicate;

@Slf4j
@Component
public class PosLogWashHandler implements Predicate<String> {
    @Autowired
    private MQProducer mqProducer;

    @Autowired
    @Qualifier("posLogThreadPool")
    private Executor posLogThreadPool;
    @Autowired
    private RemoteLastPositionService remoteLastPositionService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private RemotePositionService remotePositionService;


    private final String lastPosDtField = "lastPosDt";
    private final String oldPosDtField = "oldPosDt";
    public static final String insertCountField = "insertCount";
    public static final String lastPointDtField = "lastPointDt";

    /**
     * 处理单行日志，返回是否停止处理
     *
     * @param line 日志行
     * @return true 表示停止处理当前文件，false 表示继续处理
     */
    @Override
    public boolean test(String line) {
        try {
            // 示例：解析和清洗日志行
            if (line != null && !line.trim().isEmpty()) {
                PositionDto position = JSONObject.parseObject(line, PositionDto.class);
                String imei = position.getImei();

                if (StringUtil.isBlank(position.getPointDt())) {
                    log.warn("[POS_LOG_CONSUMER] 获取定位时间失败,跳过数据清洗");
                    return false;
                }

                Map<String, String> imeiCache = redisService.getAll(RedisConstant.POS_LOG_INSERT_IMEI_KEY + imei);
                String oldPosDtCache = imeiCache.get(oldPosDtField);
                String lastPosDtCache = imeiCache.get(lastPosDtField);


                String oldPosTime = null;

                // 查询td最旧数据
                HashMap<String, String> imeiInsertCache = new HashMap<>();
                if (StringUtil.isBlank(oldPosDtCache)) {
                    JsonResult<PositionDto> oldTimePosition = remotePositionService.getOldTimePosition(imei);
                    PositionDto oldTimePosData = oldTimePosition.getData();
                    if (Objects.nonNull(oldTimePosData)) {
                        oldPosDtCache = oldTimePosData.getPointDt();

                        if ("2026-01-13 16:00:00".compareTo(oldPosDtCache) > 0) {
                            log.warn("[POS_LOG_CONSUMER] 获取IMEI={} 数据无需补偿，oldPosDtCache={} ,跳过数据清洗", position.getImei(), oldPosDtCache);
                            return true;
                        }
                        imeiInsertCache.put(oldPosDtField, oldPosDtCache);
                    }
                }

                // 查询tlastpos表
                if (StringUtil.isBlank(oldPosDtCache) && StringUtil.isBlank(lastPosDtCache)) {
                    JsonResult<LastPosDto> lastPosRes = remoteLastPositionService.getByImei(position.getImei());
                    if (Objects.isNull(lastPosRes.getData())) {
                        log.warn("[POS_LOG_CONSUMER] 获取IMEI={}的旧位置数据失败,跳过数据清洗", position.getImei());
                        return true;
                    }
                    LastPosDto lastPosData = lastPosRes.getData();
                    lastPosDtCache = lastPosData.getPointDt();
                    imeiInsertCache.put(lastPosDtField, lastPosDtCache);
                }

                if (StringUtil.isNotBlank(oldPosDtCache)) {
                    // 如果定位时间小于旧位置时间，则发送
                    if (position.getPointDt().compareTo(oldPosDtCache) < 0) {
                        redisService.hincrBy(RedisConstant.POS_LOG_INSERT_IMEI_KEY + imei, insertCountField, 1);
                        redisService.set(RedisConstant.POS_LOG_INSERT_IMEI_KEY + imei, lastPointDtField, position.getPointDt());
                        sendPositionToMQ(position);
                    }
                } else if (StringUtil.isNotBlank(lastPosDtCache)) {
                    // 如果定位时间小于旧位置时间，则发送
                    if (position.getPointDt().compareTo(lastPosDtCache) < 0) {
                        redisService.hincrBy(RedisConstant.POS_LOG_INSERT_IMEI_KEY + imei, insertCountField, 1);
                        redisService.set(RedisConstant.POS_LOG_INSERT_IMEI_KEY + imei, lastPointDtField, position.getPointDt());
                        sendPositionToMQ(position);
                    }
                } else {
                    log.warn("[POS_LOG_CONSUMER] 获取IMEI={} td与tlastpos最早点位都为null ,跳过数据清洗", position.getImei());
                    return true;
                }


                // 缓存时间
                if (!imeiInsertCache.isEmpty()) {
                    redisService.setAll(RedisConstant.POS_LOG_INSERT_IMEI_KEY + imei, imeiInsertCache);
                }

            }
            return false; // 继续处理
        } catch (Exception e) {
            log.warn("[POS_LOG_FILE_HANDLER] 处理日志行失败: {}", line, e);
            return false; // 出错时继续处理
        }
    }


    /**
     * 发送位置数据到MQ
     */
    public void sendPositionToMQ(PositionDto position) {
        // 使用线程池异步发送
        CompletableFuture.runAsync(() -> {
            try {
                mqProducer.sendPosLogInsertPosition(JSON.toJSONString(position), position.getImei());
            } catch (Exception e) {
                log.error("[POS_LOG_FILE_HANDLER] MQ发送失败: imei={}, position={}",
                        position.getImei(), position, e);
            }
        }, posLogThreadPool);
    }

}