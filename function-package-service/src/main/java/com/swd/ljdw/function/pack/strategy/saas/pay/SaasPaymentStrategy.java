package com.swd.ljdw.function.pack.strategy.saas.pay;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.function.pack.entity.dto.payment.BasePaymentDTO;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.vo.payment.BasePaymentVO;

/**
 * @author zcone
 */
public interface SaasPaymentStrategy {

    Integer getPayType();

    void verifyOrder(SaasOrder saasOrder, TokenUser tokenUser);

    BasePaymentVO pay(BasePaymentDTO basePaymentDTO, SaasOrder saasOrder, TokenUser tokenUser);

}
