package com.swd.ljdw.function.pack.service.feign.impl;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.api.feign.paycenter.RemotePayService;
import com.swd.ljdw.commons.result.AjaxResult;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.PayCenterResult;
import com.swd.ljdw.function.pack.service.feign.PayCenterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author zcone
 */
@Service
public class PayCenterServiceImpl implements PayCenterService {

    @Autowired
    private RemotePayService remotePayService;

    @Override
    public PayCenterResult getPayCode(String describe, String totalAmount, String payType, Integer originType,
                                      String openId, Integer platformType) {
        AjaxResult result = remotePayService.getPayCode(describe, totalAmount, payType, originType, openId, platformType);
        PayCenterResult payCenterResult = new PayCenterResult();
        if (Objects.nonNull(result)) {
            BeanUtil.copyProperties(result, payCenterResult);
            if (payCenterResult.getCode() == 0) {
                //成功
                return payCenterResult;
            }
        }
        payCenterResult.setCode(-1);
        return payCenterResult;
    }

    @Override
    public PayCenterResult queryOrder(String outTradeNo) {
        AjaxResult result = remotePayService.queryOrder(outTradeNo);
        PayCenterResult payCenterResult = new PayCenterResult();
        if (Objects.nonNull(result)) {
            BeanUtil.copyProperties(result, payCenterResult);
            if (payCenterResult.getCode() == 0) {
                //成功
                return payCenterResult;
            }
        }
        payCenterResult.setCode(-1);
        return payCenterResult;
    }

}
