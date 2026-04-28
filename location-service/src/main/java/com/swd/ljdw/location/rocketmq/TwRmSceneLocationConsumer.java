package com.swd.ljdw.location.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.service.TwRmLocationService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

/**
 * @author zcone
 */
@Service
@Slf4j
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_OPEN_LOCATION, selectorExpression = RocketMQConstant.TAG_OPEN_LOCATION_TW_RM, consumerGroup = RocketMQConstant.GROUP_OPEN_LOCATION_TW_RM)
public class TwRmSceneLocationConsumer implements RocketMQListener<String> {

    @Lazy
    @Autowired
    private TwRmLocationService twRmLocationService;

    @Override
    public void onMessage(String posStr) {
        log.info("twRm_location接收到消息:{}", posStr);
        try {
            if (StringUtils.isBlank(posStr)) {
                return;
            }
            Position position = JSON.parseObject(posStr, Position.class);
            twRmLocationService.processLocation(position);
        } catch (Exception e) {
            log.error("twRm_location消费异常,消息:{}", posStr, e);
        }
    }

}
