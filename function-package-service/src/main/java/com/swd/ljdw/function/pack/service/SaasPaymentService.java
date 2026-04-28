package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.function.pack.RemoteCallbackDTO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.entity.dto.payment.BasePaymentDTO;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.po.SaasPayment;
import com.swd.ljdw.function.pack.entity.pojo.pay.Callback;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.CallbackDTO;
import com.swd.ljdw.function.pack.entity.vo.payment.BasePaymentVO;
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author zcone
 */
public interface SaasPaymentService extends IService<SaasPayment> {

    /**
     * saas扫码支付
     *
     * @param basePaymentDTO 支付入参
     */
    JsonResult<BasePaymentVO> pay(BasePaymentDTO basePaymentDTO, TokenUser tokenUser);

    /**
     * 支付中心回调
     * @param callbackDTO 回调入参
     * @return String
     */
    JsonResult<String> callback(RemoteCallbackDTO callbackDTO);

    /**
     * 检查支付状态
     * @param busTradeNo 业务订单号
     * @return Boolean
     */
    Boolean checkPayStatus(String busTradeNo);

    /**
     * 更新支付信息
     * @param callback 回调
     * @param payStatus 支付状态
     */
    void updatePayment(Callback callback, Integer payStatus);

    /**
     * 订单异步发货
     * @param busTradeNo 业务订单号
     */
    void asyncShip(String busTradeNo);

    @GlobalTransactional(rollbackFor = Exception.class)
//    @Transactional(rollbackFor = Exception.class)
    void ship(String busTradeNo, SaasOrder saasOrder) throws Exception;

    /**
     * 获取订单支付状态
     * @param busTradeNo 业务订单号
     * @return Integer
     */
    Integer getPayStatus(String busTradeNo);

}