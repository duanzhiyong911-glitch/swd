package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfig;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientServiceProviderOrder;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;
import com.swd.ljdw.function.pack.entity.pojo.pay.Callback;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientOrder;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientPayment;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.GeneratePayOrdersDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.GetOrderInfoListDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.PayCenterResult;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.PayDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.GetOrderInfoListVO;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.PayVO;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;

import java.util.List;

/**
 * @ClassName ToClientPayService
 * @Description 支付
 * @Author wuyz
 * @Date 2022/11/17 10:23
 **/
public interface ClientPayService extends IService<ClientPayment> {

    ClientPackageAgentConfig checkOrder(GeneratePayOrdersDTO payOrdersDTO, ToClientUser user);

    String createOrder(ClientPackageAgentConfig pack, GeneratePayOrdersDTO payOrdersDTO, ToClientUser user);

    ClientOrder verifyOrder(PayDTO payDTO, ToClientUser user);

    PayVO pay(ClientOrder clientOrder, Integer payType, ToClientUser user);

    Callback decode(String param);

    void updatePayment(Callback callback,Integer payStatus);

    Boolean checkPayStatus(String busTradeNo);

    void ship(String busTradeNo);

    PayCenterResult queryPayStatusToPaycenter(String outTradeNo);

    List<GetOrderInfoListVO> getOrderInfoList(GetOrderInfoListDTO getOrderInfoListDTO,ToClientUser user );

    String queryBusTradeNoByOutTradeNo(String outTradeNo);

    GetOrderInfoListVO getOrderInfo(String busTradeNo, ToClientUser toClientUser);

    String generateBusTradeNo(Long packId);

    void profit(ClientOrder clientOrder);

    void orderShip(String busTradeNo);

    Integer getPayStatus(String busTradeNo);

    Long saveVirtualOrderPackageLog(ClientPackage aClientPackage);

    List<ClientOrderPackageFunctionRuleLog> getAllRuleByPackage(Long packId);

    void updateReShip(String busTradeNo);

    /**
     * 修改支付信息和订单状态
     * @param callback
     * @param payStatus
     * @param busTradeNo
     */
    void updatePaymentAndOrderStatus(Callback callback, Integer payStatus, String busTradeNo);

    void updatePaymentAndServiceProviderOrder(Callback callback, Integer payStatus, ClientServiceProviderOrder order);

    String queryServiceBusTradeNoByOutTradeNo(String outTradeNo);
}
