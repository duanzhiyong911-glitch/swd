package com.swd.ljdw.location.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.location.entity.dto.position.PoisitionArchiveDto;
import com.swd.ljdw.location.entity.po.PositionArchive;
import com.swd.ljdw.location.service.PositionArchiveService;
import com.swd.ljdw.location.service.PositionJobService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author admin
 */
@Service
@Slf4j
@RefreshScope
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_POSITION_ARCHIVE,
        selectorExpression = "*",
        consumerGroup = RocketMQConstant.GROUP_POSITION_ARCHIVE)
public class PositionArchiveConsumer implements RocketMQListener<MessageExt> {

    @Autowired
    private PositionArchiveService positionArchiveService;
    @Autowired
    private PositionJobService positionJobService;

    @Value("${mileageArchiveTaskConfig.batchCount:0}")
    private Integer batchCount;
    @Value("${mileageArchiveTaskConfig.batchSleepTime:200}")
    private Integer batchSleepTime;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = "";
        try {
            respMsg = new String(messageExt.getBody(), "UTF-8");
            JSONObject object = JSON.parseObject(respMsg);
            int msgId = object.getIntValue("msgId");
            if (MqMsgIdConstant.ID_HANDLE_CAR_ARCHIVE_DATA == msgId) {
                List<PoisitionArchiveDto> poisitionArchiveDtos = JSONObject.parseArray(object.getString("data"), PoisitionArchiveDto.class);
                int count = 0;
                for (PoisitionArchiveDto poisitionArchiveDto : poisitionArchiveDtos) {
                    processPositionArchive(poisitionArchiveDto);
                    // 每 batchCount 条休息一次
                    if (batchCount > 0 && ++count % batchCount == 0) {
                        try {
                            log.debug("归档任务归档batchCount:{},休眠 {} ms",batchCount, batchSleepTime);
                            // 可从 200ms 起步，视 CPU 调整
                            Thread.sleep(batchSleepTime);
                        } catch (InterruptedException ignored) {
                            log.info("归档任务休眠中断,继续执行归档任务");
                        }
                    }
                }
                return;
            }
            if (MqMsgIdConstant.ID_INSERT_BATCH_ARCHIVE_DATA == msgId) {
                log.info(" 批量插入归档数据, List<PositionArchive> ==> {}", respMsg);
                List<PositionArchive> positionArchives = JSONObject.parseArray(object.getString("data"), PositionArchive.class);
                positionArchiveService.insertBatch(positionArchives);
                log.info("队列处理激活消息1条 == > 批量插入归档数据");
                return;
            }
            // 补充缺漏的里程归档数据，仅用于修复使用
            if (MqMsgIdConstant.ID_FIX_CAR_ARCHIVE_DATA == msgId) {
                PoisitionArchiveDto poisitionArchiveDto = JSONObject.parseObject(object.getString("data"), PoisitionArchiveDto.class);
                log.info("{},修复设备里程归档数据,imei={},日期={}", Thread.currentThread().getName(), poisitionArchiveDto.getImei(), poisitionArchiveDto.getYesterday());
                positionJobService.fixCalcPositionArchive(poisitionArchiveDto);
                return;
            }
        } catch (Exception e) {
            log.error("poisition_archive_overview队列MQ消费异常，消息内容：" + respMsg, e);
        }
    }

    private void processPositionArchive(PoisitionArchiveDto poisitionArchiveDto) {
        try {
            log.info("{}, 处理设备-archive数据,imei={},日期 = {}", Thread.currentThread().getName(), poisitionArchiveDto.getImei(), poisitionArchiveDto.getYesterday());
            positionJobService.queryCalcPosition(poisitionArchiveDto);
        } catch (Exception e) {
            log.warn("{}, 处理设备-archive数据,imei={},日期 = {}", Thread.currentThread().getName(), poisitionArchiveDto.getImei(), poisitionArchiveDto.getYesterday(), e);
        }
    }
}
