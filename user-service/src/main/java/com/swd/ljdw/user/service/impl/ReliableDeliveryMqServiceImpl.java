package com.swd.ljdw.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.user.entity.pojo.profit.ReliableDeliveryMq;
import com.swd.ljdw.user.mapper.core.ReliableDeliveryMqMapper;
import com.swd.ljdw.user.service.ReliableDeliveryMqService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zcone
 */
@Service
public class ReliableDeliveryMqServiceImpl extends ServiceImpl<ReliableDeliveryMqMapper, ReliableDeliveryMq> implements ReliableDeliveryMqService {

    @Override
    public List<ReliableDeliveryMq> getList(Integer businessType, Integer status) {
        LambdaQueryWrapper<ReliableDeliveryMq> eq = Wrappers.lambdaQuery(ReliableDeliveryMq.class)
                .eq(ReliableDeliveryMq::getBusinessType, businessType)
                .eq(ReliableDeliveryMq::getSendStatus, status);
        return list(eq);
    }

}
