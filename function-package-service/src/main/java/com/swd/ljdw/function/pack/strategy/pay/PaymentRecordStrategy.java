package com.swd.ljdw.function.pack.strategy.pay;


import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PaymentRecordDTO;

/**
 * <p>
 * 生成支付记录策略接口
 * </p>
 *
 * @author ch
 * @since 2023-09-04
 */
public interface PaymentRecordStrategy<T extends PaymentRecordDTO> extends AbstractStrategy{

    /**
     * 生成支付记录
     *
     * @param t
     * @return
     */
    JsonResult createPaymentRecord(T t);

}
