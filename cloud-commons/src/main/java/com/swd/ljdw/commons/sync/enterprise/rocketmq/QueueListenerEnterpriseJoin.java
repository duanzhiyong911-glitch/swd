package com.swd.ljdw.commons.sync.enterprise.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.sync.SyncEnterpriseJoinMsg;
import com.swd.ljdw.commons.sync.enterprise.service.EnterpriseJoinService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2024/12/30
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_SYNC_ENTERPRISE_JOIN,
        consumerGroup = RocketMQConstant.GROUP_SYNC_ENTERPRISE_JOIN
)
public class QueueListenerEnterpriseJoin implements RocketMQListener<SyncEnterpriseJoinMsg> {
    @Autowired
    private EnterpriseJoinService enterpriseJoinService;

    @Override
    public void onMessage(SyncEnterpriseJoinMsg message) {
        log.info("企业表同步消息: {}", JSON.toJSONString(message));
        try {
            enterpriseJoinService.sync(message);
        } catch (Exception ex) {
            log.error("企业表同步消息失败", ex);
        }
    }
}
