package com.swd.ljdw.user.rabbitmq;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.commons.constant.ProfitSharingConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.user.entity.po.SaasProfitSharingDetail;
import com.swd.ljdw.user.service.SaasProfitSharingDetailService;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;

/**
 * @author zcone
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_SAAS_ORDER_PROFIT_FREEZE,
        consumerGroup = RocketMQConstant.GROUP_SAAS_ORDER_PROFIT_FREEZE
)
public class QueueListenerSaasOrderProfitUnfreeze implements RocketMQListener<MessageExt> {

    @Autowired
    private SaasProfitSharingDetailService saasProfitSharingDetailService;


    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse("");
        try {
            if (StringUtil.isBlank(respMsg)) {
                return;
            }
            log.info("consumerGroup[{}]收到推送消息={}", RocketMQConstant.GROUP_SAAS_ORDER_PROFIT_FREEZE, respMsg);
            Long id = JSONObject.parseObject(respMsg, Long.class);
            LambdaQueryWrapper<SaasProfitSharingDetail> profitSharingDetailQuery = Wrappers.lambdaQuery(SaasProfitSharingDetail.class)
                    .eq(SaasProfitSharingDetail::getId, id);
            SaasProfitSharingDetail profitSharingDetail = saasProfitSharingDetailService.getOne(profitSharingDetailQuery);
            if (Objects.isNull(profitSharingDetail)) {
                log.info("saas-分账订单{}不存在", id);
                return;
            }
            Integer status = profitSharingDetail.getStatus();
            if (ProfitSharingConstant.PROFIT_SHARING_DETAIL_STATUS_SUCCESS.equals(status)) {
                log.info("saas-分账订单{}已解冻，无需再解冻", profitSharingDetail.getId());
                return;
            }

            saasProfitSharingDetailService.profitFreeze(profitSharingDetail);
        } catch (Exception e) {
            log.error("consumerGroup[{}]消费异常，消息内容：{}", RocketMQConstant.GROUP_SAAS_ORDER_PROFIT_FREEZE, respMsg, e);
        }
    }
}
