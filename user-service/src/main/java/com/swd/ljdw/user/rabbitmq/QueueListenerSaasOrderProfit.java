package com.swd.ljdw.user.rabbitmq;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.base.core.model.MqMsg;
import com.swd.ljdw.commons.constant.AccountConstant;
import com.swd.ljdw.commons.constant.ProfitSharingConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.LongSpanTimingMessageMsg;
import com.swd.ljdw.user.constant.ReliableDeliveryMqConstant;
import com.swd.ljdw.user.entity.dto.mid.profit.SaasEnterpriseProfitDTO;
import com.swd.ljdw.user.entity.dto.mid.profit.SaasOrderProfitDTO;
import com.swd.ljdw.user.entity.dto.mid.profit.VersionAgentConfigProfitDTO;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.po.SaasProfitSharingDetail;
import com.swd.ljdw.user.entity.pojo.profit.ReliableDeliveryMq;
import com.swd.ljdw.user.entity.vo.SaasAccountInfoVO;
import com.swd.ljdw.user.enums.AccountTypeEnum;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.service.mq.MQProducer;
import com.swd.ljdw.user.util.RedissonUtils;
import com.swd.ljdw.user.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_SAAS_ORDER_PROFIT,
        consumerGroup = RocketMQConstant.GROUP_SAAS_ORDER_PROFIT
)
public class QueueListenerSaasOrderProfit implements RocketMQListener<MessageExt> {

    @Autowired
    private SaasProfitSharingDetailService saasProfitSharingDetailService;
    @Autowired
    private RedissonUtils redissonUtils;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private SaasAccountInfoService saasAccountInfoService;
    @Autowired
    private SaasAccountInoutDetailService saasAccountInoutDetailService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private ReliableDeliveryMqService reliableDeliveryMqService;
    @Autowired
    private FuncPackService funcPackService;

    /**
     * 事件发布器：注入应用事件发布器，用于在应用上下文中发布事件，便于采用事件驱动的设计模式
     */
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Value("${profit.delay.seconds:604800}")
    private Integer profitDelaySeconds;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse("");
        try {
            if (StringUtil.isBlank(respMsg)) {
                return;
            }
            log.info("consumerGroup[{}]收到推送消息={}", RocketMQConstant.GROUP_SAAS_ORDER_PROFIT, respMsg);
            SaasOrderProfitDTO orderProfitDTO = JSONObject.parseObject(respMsg, SaasOrderProfitDTO.class);
            profit(orderProfitDTO);
        } catch (Exception e) {
            log.error("consumerGroup[{}]消费异常，消息内容：{}，异常信息：{}", RocketMQConstant.GROUP_SAAS_ORDER_PROFIT, respMsg, e);
        }
    }

    /**
     * 按企业代理差价分润
     * 计算方式如下：
     * 平台设置版本某一周期成本价为5元，1级代理价15元，2级代理价30元，3级级代理价45元
     * 平台收益=【（15-5）+5】=15元
     * 1级代理收益=【30 - 15】=15元
     * 2级代理收益=【45 - 30】=15元
     * 3级代理收益=【45 - 45】=0元
     *
     * @param orderProfitDTO 订单分账实体
     */
    public void profit(SaasOrderProfitDTO orderProfitDTO) {
        String currency = orderProfitDTO.getCurrency();
        // 分账详单存储的是业务编号
        Long orderId = orderProfitDTO.getOrderId();
        String profitLock = RedisConstant.SAAS_ORDER_PROFIT_LOCK + orderId;
        try {
            Boolean lock = redissonUtils.tryLockWithDog(profitLock);
            if (!lock) {
                log.info("订单分润流程，获取锁失败，订单id={}", orderId);
                return;
            }
            // 判断订单是否已经进行过分润
            if (checkOrderProfit(orderId)) {
                log.info("订单已完成分润，不重复进行分润操作，订单id={}", orderId);
                return;
            }

            BigDecimal amount = orderProfitDTO.getAmount();
            // 获取批次包含的设备数量
            BigDecimal deviceCount = BigDecimal.valueOf(getCarBatchDeviceCount(orderProfitDTO.getCarBatchId()));
            // 各级企业的代理价格
            VersionAgentConfigProfitDTO levelOne = orderProfitDTO.getLevelOne();
            VersionAgentConfigProfitDTO levelTwo = orderProfitDTO.getLevelTwo();
            VersionAgentConfigProfitDTO levelThree = orderProfitDTO.getLevelThree();
            // 计算各级企业的代理差价
            Map<Long, BigDecimal> fixedCostProfitMap = new HashMap<>();
            // 记录开始分润的当前代理价
            BigDecimal agentPrice;
            if (levelThree != null) {
                agentPrice = levelThree.getAgentPrice().multiply(deviceCount);
                fixedCostProfitMap.put(levelThree.getEntId(), amount.subtract(agentPrice));
                fixedCostProfitMap.put(levelTwo.getEntId(), levelThree.getAgentPrice().subtract(levelTwo.getAgentPrice()).multiply(deviceCount));
                fixedCostProfitMap.put(levelOne.getEntId(), levelTwo.getAgentPrice().subtract(levelOne.getAgentPrice()).multiply(deviceCount));
            } else if (levelTwo != null) {
                agentPrice = levelTwo.getAgentPrice().multiply(deviceCount);
                fixedCostProfitMap.put(levelTwo.getEntId(), amount.subtract(agentPrice));
                fixedCostProfitMap.put(levelOne.getEntId(), levelTwo.getAgentPrice().subtract(levelOne.getAgentPrice()).multiply(deviceCount));
            } else if (levelOne != null) {
                agentPrice = levelOne.getAgentPrice().multiply(deviceCount);
                fixedCostProfitMap.put(levelOne.getEntId(), amount.subtract(agentPrice));
            } else {
                agentPrice = BigDecimal.ZERO;
            }

            // 获取分润金额
            List<SaasEnterpriseProfitDTO> enterpriseProfitDTOList = this.calcProfit(fixedCostProfitMap, amount, agentPrice, currency);
            // 将分润金额累加至企业与平台冻结账户中
            int alert = saasAccountInfoService.addBalanceBatch(enterpriseProfitDTOList);
            if (alert <= 0) {
                log.error("充值订单{}分账失败！", orderId);
                throw new BaseException(SourceErrorType.SERVICE);
            }
            // 生成分账详情
            List<SaasProfitSharingDetail> detailList = saasProfitSharingDetailService.generateAndSaveBatch(enterpriseProfitDTOList, orderId, amount);
            // 生成账户的收支明细
            saasAccountInoutDetailService.generateAndSaveBatch(enterpriseProfitDTOList, detailList, AccountConstant.InoutTypeEnum.IN.getInoutType(), AccountConstant.TradeTypeEnum.PROFIT_SHARING_FREEZE.getTradeType());
            // 本事务成功提交后，通过监听事件，发送冻结mq
            eventPublisher.publishEvent(new EventProfitSharingDTO(orderId, detailList));

        } catch (Exception e) {
            log.error("订单分润异常，订单id={}", orderId, e);
            throw new BaseException(SourceErrorType.SERVICE);
        } finally {
            redissonUtils.unlock(profitLock);
            log.info("订单分润结束，锁释放成功，订单id={}", orderId);
        }
    }

    private Long getCarBatchDeviceCount(Long carBatchId) {
        return funcPackService.getCarBatchDeviceCount(carBatchId);
    }

    private Boolean checkOrderProfit(Long orderId) {
        LambdaQueryWrapper<SaasProfitSharingDetail> profitSharingDetailQuery = Wrappers.lambdaQuery(SaasProfitSharingDetail.class)
                .eq(SaasProfitSharingDetail::getOrderId, orderId)
                .last("limit 1");
        SaasProfitSharingDetail profitSharingDetail = saasProfitSharingDetailService.getOne(profitSharingDetailQuery);
        return Objects.nonNull(profitSharingDetail);
    }

    /**
     * 计算分账
     * ps：平台获利金额=充值总额-各级企业获利总额
     *
     * @param fixedCostProfitMap 各个企业的固定成本收益
     * @param amount             订单价格
     * @param agentPrice         最终代理价格
     * @param currency           币种
     * @return SaasEnterpriseProfitDTO 企业分账DTO
     */
    private List<SaasEnterpriseProfitDTO> calcProfit(Map<Long, BigDecimal> fixedCostProfitMap, BigDecimal amount, BigDecimal agentPrice, String currency) {
        // 按比例分账的金额（订单价格-最终代理价格）
        BigDecimal sharingPrice = amount.subtract(agentPrice);
        // 查询所有的分润账户信息
        List<SaasAccountInfoVO> accountInfoVOList = saasAccountInfoService.getProfitAccountBatch(fixedCostProfitMap.keySet(), currency, AccountTypeEnum.ACCOUNT_TYPE_FREEZE.getAccountType());
        Map<Long, Long> entIdAndAccountMap = accountInfoVOList.stream().collect(Collectors.toMap(SaasAccountInfoVO::getEntId, SaasAccountInfoVO::getId, (k, v) -> k));
        // 企业总获利
        BigDecimal entTotalAmount = BigDecimal.ZERO;
        // 计算每个分润账户应得获利
        List<SaasEnterpriseProfitDTO> resultList = new ArrayList<>(fixedCostProfitMap.size() + 1);
        Map<Long, SaasEnterpriseProfitDTO> resultMap = new HashMap<>();
        for (Map.Entry<Long, BigDecimal> entry : fixedCostProfitMap.entrySet()) {
            // 企业id
            Long entId = entry.getKey();
            // 当前企业
            Enterprise enterprise = enterpriseService.getEnterpriseByEntId(entId);
            // 企业的账户id
            Long accountId = entIdAndAccountMap.get(entId);
            // 分账总额
            sharingPrice = sharingPrice.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : sharingPrice;
            // 企业收益=下级代理价-自己的代理价
            BigDecimal fixedCostProfit = entry.getValue();
            // 累计到各级获利总额
            entTotalAmount = entTotalAmount.add(fixedCostProfit);
            // 构建dto
            SaasEnterpriseProfitDTO enterpriseProfitDTO = new SaasEnterpriseProfitDTO(entId, enterprise.getEntName(), fixedCostProfit, accountId, currency);
            resultList.add(enterpriseProfitDTO);
            resultMap.put(entId, enterpriseProfitDTO);
        }
        // 计算平台获利
        BigDecimal swdProfit = amount.subtract(entTotalAmount);
        SaasEnterpriseProfitDTO swdProfitDTO = resultMap.get(ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID);
        if (Objects.isNull(swdProfitDTO)) {
            SaasAccountInfoVO accountInfoVO = saasAccountInfoService.getProfitAccount(ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID, currency, AccountTypeEnum.ACCOUNT_TYPE_FREEZE.getAccountType());
            swdProfitDTO = new SaasEnterpriseProfitDTO(
                    ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID,
                    ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_NAME,
                    swdProfit,
                    accountInfoVO.getId(),
                    currency
            );
            resultList.add(swdProfitDTO);
        } else {
            swdProfit = (Objects.nonNull(swdProfitDTO.getProfit()) ? swdProfitDTO.getProfit() : BigDecimal.ZERO).add(swdProfit);
            swdProfitDTO.setProfit(swdProfit);
        }
        return resultList;
    }

    private void sendMqInfo(SaasProfitSharingDetail profitSharingDetail) {
        Long id = profitSharingDetail.getId();
        try {

            // 延迟队列，延迟7天
            LongSpanTimingMessageMsg msg = new LongSpanTimingMessageMsg(RocketMQConstant.TOPIC_SAAS_ORDER_PROFIT_FREEZE,
                                                                                            Objects.toString(id),
                                                                                            LocalDateTime.now(ZoneOffset.UTC)
                                                                                                    .plusSeconds(profitDelaySeconds));
            MqMsg<LongSpanTimingMessageMsg> mqMsg = new MqMsg<>(RocketMQConstant.TOPIC_LONG_SPAN_TIMING_MESSAGE, null, msg);
            mqProducer.send(RocketMQConstant.TOPIC_LONG_SPAN_TIMING_MESSAGE, JSONObject.toJSONString(mqMsg));
            // 记录发送成功记录
            ReliableDeliveryMq reliableDeliveryMq = buildReliableDeliveryMq(id, ReliableDeliveryMqConstant.SEND_SUCCESS, ReliableDeliveryMqConstant.BUSINESS_TYPE_SAAS_PROFIT_FREEZE);
            reliableDeliveryMqService.save(reliableDeliveryMq);
            log.info("saas-分账冻结投递成功，分账详单id为{}", id);
        } catch (Exception e) {
            // 记录发送失败记录
            ReliableDeliveryMq reliableDeliveryMq = buildReliableDeliveryMq(id, ReliableDeliveryMqConstant.SEND_FAIL, ReliableDeliveryMqConstant.BUSINESS_TYPE_SAAS_PROFIT_FREEZE);
            reliableDeliveryMqService.save(reliableDeliveryMq);
            log.info("saas-分账冻结投递失败，分账详单id为{}", id);
        }
    }

    public ReliableDeliveryMq buildReliableDeliveryMq(Long id, Integer sendType, Integer businessType) {
        return ReliableDeliveryMq.builder()
                .businessType(businessType)
                .uniqueIdentification(String.valueOf(id))
                .sendStatus(sendType)
                .build();
    }

    /**
     * 监听订单分账事件
     *
     * 该方法关注事务的提交阶段，确保在事务成功提交后执行发送消息队列的相关操作
     *
     * @param eventProfitSharingDTO 订单分账详情的DTO
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onProfitSharingEvent(EventProfitSharingDTO eventProfitSharingDTO) {
        for (SaasProfitSharingDetail profitSharingDetail : eventProfitSharingDTO.getDetailLis()) {
            sendMqInfo(profitSharingDetail);
        }
    }


    /**
     * 订单分账详情的DTO
     * 该类用于发布事件时传递参数
     */
    @Data
    @AllArgsConstructor
    private static class EventProfitSharingDTO {

        /**
         * 订单id
         */
        private Long orderId;

        /**
         * 分账详细信息
         */
        private List<SaasProfitSharingDetail> detailLis;
    }
}
