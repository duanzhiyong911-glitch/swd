package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.user.entity.pojo.profit.ReliableDeliveryMq;

import java.util.List;

/**
 * @author zcone
 */
public interface ReliableDeliveryMqService extends IService<ReliableDeliveryMq> {

    List<ReliableDeliveryMq> getList(Integer businessType, Integer status);

}
