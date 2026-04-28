package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.function.pack.constant.YseOrNoConstant;
import com.swd.ljdw.function.pack.convertor.AgentConfigConvertor;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfig;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfigLog;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientOrder;
import com.swd.ljdw.function.pack.entity.pojo.serviceProvider.ServiceProviderDTO;
import com.swd.ljdw.function.pack.mapper.core.ClientPackageAgentConfigLogMapper;
import com.swd.ljdw.function.pack.service.ClientPackageAgentConfigLogService;
import com.swd.ljdw.function.pack.service.ClientPackageAgentConfigService;
import com.swd.ljdw.function.pack.service.ServiceProviderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName ClientAgentConfigLogServiceImpl
 * @Author wuyz
 * @Date 2023/4/17 16:16
 **/
@Slf4j
@Service
public class ClientPackageAgentConfigLogServiceImpl extends ServiceImpl<ClientPackageAgentConfigLogMapper, ClientPackageAgentConfigLog> implements ClientPackageAgentConfigLogService {

    @Autowired
    private ServiceProviderService serviceProviderService;

    @Autowired
    private ClientPackageAgentConfigService clientPackageAgentConfigService;

    @Override
    public void recordAgentLog(ClientOrder clientOrder) {
        List<ServiceProviderDTO> link = serviceProviderService.getLinkById(clientOrder.getPayParentId());
        List<ClientPackageAgentConfigLog> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(link)){
            for (ServiceProviderDTO dto : link) {
                LambdaQueryWrapper<ClientPackageAgentConfig> query = Wrappers.lambdaQuery(ClientPackageAgentConfig.class)
                        .eq(ClientPackageAgentConfig::getEntId, dto.getId())
                        .eq(ClientPackageAgentConfig::getPackId, clientOrder.getPackId())
                        .eq(ClientPackageAgentConfig::getDeleted, YseOrNoConstant.NO);
                ClientPackageAgentConfig clientPackageAgentConfig = clientPackageAgentConfigService.getOne(query);
                ClientPackageAgentConfigLog clientPackageAgentConfigLog = AgentConfigConvertor.INSTANCE.configToConfigLog(clientPackageAgentConfig);
                clientPackageAgentConfigLog.setOrderId(clientOrder.getOrderId());
                clientPackageAgentConfigLog.setLevel(dto.getLevel());
                list.add(clientPackageAgentConfigLog);
            }
            this.saveBatch(list);
        }
        log.info("代理日志记录成功");
    }
}
