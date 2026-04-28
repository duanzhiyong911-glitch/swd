package com.swd.ljdw.function.pack.rocketmq;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.constant.ServiceProviderConstant;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfig;
import com.swd.ljdw.function.pack.entity.pojo.serviceProvider.ServiceProviderDTO;
import com.swd.ljdw.function.pack.entity.pojo.serviceProvider.ServiceProviderHandleMsgDTO;
import com.swd.ljdw.function.pack.service.ClientPackageAgentConfigService;
import com.swd.ljdw.function.pack.service.ClientPackageService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @Description 通用套餐-服务延长
 * @Author ZCone
 * @Since 2023/4/27 3:08
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_CLIENT_SERVICE_PROVIDER,
        consumerGroup = RocketMQConstant.GROUP_CLIENT_SERVICE_PROVIDER
)
public class QueueListenerUniversalAgent implements RocketMQListener<MessageExt> {

    @Autowired
    private ClientPackageService clientPackageService;

    @Autowired
    private ClientPackageAgentConfigService clientPackageAgentConfigService;

    @Override
    public void onMessage(MessageExt message) {
        String respMsg = Optional.ofNullable(message)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse("");
        if (CharSequenceUtil.isBlank(respMsg)) {
            return;
        }
        try {
            ServiceProviderHandleMsgDTO serviceProviderHandleMsgDTO = JSONObject.parseObject(respMsg, ServiceProviderHandleMsgDTO.class);
            // 新增服务商通用代理套餐
            if (serviceProviderHandleMsgDTO.getBusinessType().equals(ServiceProviderConstant.MQ_MSG_BIS_TYPE_ADD)) {
                log.info("服务商：{}，分配默认通用套餐.", serviceProviderHandleMsgDTO.getCurrent().getId());
                createDefaultCustomPackage2(serviceProviderHandleMsgDTO);
            }

            if (serviceProviderHandleMsgDTO.getBusinessType().equals(ServiceProviderConstant.MQ_MSG_BIS_TYPE_DELETE)) {

            }

            if (serviceProviderHandleMsgDTO.getBusinessType().equals(ServiceProviderConstant.MQ_MSG_BIS_TYPE_TRANFER)) {

            }
        } catch (Exception e) {
            log.error("创建代理默认标配套餐失败: {}", respMsg, e);
        }
    }

    /**
     * 创建默认代理-不做跨级处理
     *
     * @param serviceProviderHandleMsgDTO
     */
    private void createDefaultCustomPackage(ServiceProviderHandleMsgDTO serviceProviderHandleMsgDTO) {

        ServiceProviderDTO currentProvider = serviceProviderHandleMsgDTO.getCurrent();
        // 查询通用套餐
        LambdaQueryWrapper<ClientPackage> queryWrapper = Wrappers.lambdaQuery(ClientPackage.class).eq(ClientPackage::getUniversal, 1);
        List<ClientPackage> list = clientPackageService.list(queryWrapper);

        // 创建默认通用套餐
        list.forEach(customPackage -> {
            LambdaQueryWrapper<ClientPackageAgentConfig> agentConfigQueryWrapper = Wrappers.lambdaQuery();
            agentConfigQueryWrapper.eq(ClientPackageAgentConfig::getPackId, customPackage.getPackId());
            agentConfigQueryWrapper.eq(ClientPackageAgentConfig::getEntId, currentProvider.getId());
            // 判断是否存在该记录
            ClientPackageAgentConfig clientAgent = clientPackageAgentConfigService.getOne(agentConfigQueryWrapper);
            // 如果配置不存在则创建
            if (Objects.isNull(clientAgent)) {
                ClientPackageAgentConfig clientAgentConfig = new ClientPackageAgentConfig();
                clientAgentConfig.setEntType(currentProvider.getType());
                clientAgentConfig.setEntParentId(currentProvider.getParentId());
                clientAgentConfig.setEntId(currentProvider.getId());
                clientAgentConfig.setEntName(currentProvider.getName());
                clientAgentConfig.setPackId(customPackage.getPackId());
                clientAgentConfig.setAgentPrice(customPackage.getPrimePrice());
                clientAgentConfig.setOnSale(0);
                clientAgentConfig.setSalePrice(customPackage.getGuidingPrice());
                clientAgentConfig.setDiscount(100);
                clientPackageAgentConfigService.save(clientAgentConfig);
            } else {
                log.warn("服务商Id：{}，已配置过套餐此套餐：{}", currentProvider.getId(), customPackage.getPackId());
            }

        });
    }

    /**
     * 创建默认代理-做跨级处理
     *
     * @param serviceProviderHandleMsgDTO
     */
    public void createDefaultCustomPackage2(ServiceProviderHandleMsgDTO serviceProviderHandleMsgDTO) {
        // 查询通用套餐
        LambdaQueryWrapper<ClientPackage> queryWrapper = Wrappers.lambdaQuery(ClientPackage.class).eq(ClientPackage::getUniversal, 1);
        List<ClientPackage> list = clientPackageService.list(queryWrapper);

        // 组装服务商本级及上级服务商列表
        LinkedList<ServiceProviderDTO> serviceProviderList = new LinkedList<>();
        Optional.ofNullable(serviceProviderHandleMsgDTO.getLevelOne()).ifPresent(item->serviceProviderList.add(item));
        Optional.ofNullable(serviceProviderHandleMsgDTO.getLevelTwo()).ifPresent(item->serviceProviderList.add(item));
        Optional.ofNullable(serviceProviderHandleMsgDTO.getLevelThree()).ifPresent(item->serviceProviderList.add(item));

        serviceProviderList.forEach(serviceProvider -> {
            // 创建默认通用套餐
            list.forEach(customPackage -> {
                LambdaQueryWrapper<ClientPackageAgentConfig> agentConfigQueryWrapper = Wrappers.lambdaQuery();
                agentConfigQueryWrapper.eq(ClientPackageAgentConfig::getPackId, customPackage.getPackId());
                agentConfigQueryWrapper.eq(ClientPackageAgentConfig::getEntId, serviceProvider.getId());
                // 判断是否存在该记录
                ClientPackageAgentConfig clientAgent = clientPackageAgentConfigService.getOne(agentConfigQueryWrapper);
                // 判断当前服务商的上级上级服务商是否有此通用套餐,如果配置不存在则创建
                if (Objects.isNull(clientAgent)) {
                    ClientPackageAgentConfig clientAgentConfig = new ClientPackageAgentConfig();
                    clientAgentConfig.setEntType(serviceProvider.getType());
                    clientAgentConfig.setEntParentId(serviceProvider.getParentId());
                    clientAgentConfig.setEntId(serviceProvider.getId());
                    clientAgentConfig.setEntName(serviceProvider.getName());
                    clientAgentConfig.setPackId(customPackage.getPackId());
                    clientAgentConfig.setAgentPrice(customPackage.getPrimePrice());
                    clientAgentConfig.setOnSale(0);
                    clientAgentConfig.setSalePrice(customPackage.getGuidingPrice());
                    clientAgentConfig.setDiscount(100);
                    clientPackageAgentConfigService.save(clientAgentConfig);
                } else {
                    log.warn("服务商Id：{}，已配置过套餐此套餐：{}", serviceProvider.getId(), customPackage.getPackId());
                }

            });
        });
    }
}
