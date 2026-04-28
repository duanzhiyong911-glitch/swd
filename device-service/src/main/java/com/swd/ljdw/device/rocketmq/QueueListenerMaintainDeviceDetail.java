package com.swd.ljdw.device.rocketmq;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONArray;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.device.entity.dto.MaintainDeviceDetailDTO;
import com.swd.ljdw.device.service.IMaintainDeviceDetailService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * @Description
 * @Author ZhangQin
 * @Since 2023/10/17
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_CLIENT_DEVICE_DETAIL,
        consumerGroup = RocketMQConstant.GROUP_CLIENT_DEVICE_DETAIL
)
public class QueueListenerMaintainDeviceDetail implements RocketMQListener<MessageExt> {

    @Autowired
    private IMaintainDeviceDetailService iMaintainDeviceDetailService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse(StringUtils.EMPTY);
        if (CharSequenceUtil.isEmpty(respMsg)) {
            return;
        }
        try {
            // redis添加缓存如果不存在，避免项目多节点同时执行
            Boolean success = redisTemplate.opsForValue()
                    .setIfAbsent(RedisConstant.DEVICE_DETAIL_CORE, "设备详情Core更新字段中", 60, TimeUnit.SECONDS);
            if (Boolean.TRUE.equals(success)) {
                log.info("异步处理运维-设备详情core库相关字段新增、修改,content={}", respMsg);
                List<MaintainDeviceDetailDTO> dtoList = JSONArray.parseArray(respMsg, MaintainDeviceDetailDTO.class);
                iMaintainDeviceDetailService.handleAndSave(dtoList);
            }
        } catch (Exception e) {
            log.error("异步处理设备详情数据，MQ消费异常", e);
        } finally {
            redisTemplate.delete(RedisConstant.DEVICE_DETAIL_CORE);
        }
    }

}
