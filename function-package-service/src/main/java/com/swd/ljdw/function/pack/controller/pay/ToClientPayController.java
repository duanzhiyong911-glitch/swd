package com.swd.ljdw.function.pack.controller.pay;

import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.constant.PayStatusConstant;
import com.swd.ljdw.function.pack.constant.SendNotifyConstant;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfig;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientServiceProviderOrder;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.FreeExperienceDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.Callback;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientOrder;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.*;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.CheckPayVO;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.GeneratePayOrderVO;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.PayVO;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;
import com.swd.ljdw.function.pack.service.IClientServiceProviderOrderService;
import com.swd.ljdw.function.pack.service.ClientOrderService;
import com.swd.ljdw.function.pack.service.ClientPayService;
import com.swd.ljdw.function.pack.util.NumberUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * @ClassName ToClientPayController
 * @Author wuyz
 * @Date 2022/11/17 10:10
 **/
@Slf4j
@Api(tags = "C端APP-支付")
@RestController
@RequestMapping("/toClient/charge")
public class ToClientPayController extends AbstractController {

    @Autowired
    private ClientPayService clientPayService;

    @Autowired
    private ClientOrderService clientOrderService;

    @Autowired
    private IClientServiceProviderOrderService serviceProviderOrderService;

    private static final String success = "SUCCESS";

    private static final String fail = "FAIL";

    @ApiOperation("生成支付订单")
    @PostMapping(value = "/generatePayOrders", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<GeneratePayOrderVO> generatePayOrders(@RequestBody GeneratePayOrdersDTO payOrdersDTO) {
        ToClientUser user = getToClientUser();
        ClientPackageAgentConfig agentConfig = clientPayService.checkOrder(payOrdersDTO,user);
        String busTradeNo = clientPayService.createOrder(agentConfig,payOrdersDTO,user);
        GeneratePayOrderVO generatePayOrderVO = GeneratePayOrderVO.builder().busTradeNo(busTradeNo).build();
        return JsonResponseUtil.succ(generatePayOrderVO);
    }

    @ApiOperation("支付接口")
    @ApiImplicitParam(name = "busTradeNo", value = "订单号", dataType = "String", dataTypeClass = String.class, required = true)
    @PostMapping(value = "/pay", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<PayVO> pay(@RequestBody PayDTO payDTO) {
        ToClientUser user = getToClientUser();
        ClientOrder clientOrder = clientPayService.verifyOrder(payDTO,user);
        PayVO payVO = clientPayService.pay(clientOrder,payDTO.getPayType(),user);
        return JsonResponseUtil.succ(payVO);
    }

    @ApiOperation("支付中心回调接口")
    @ApiImplicitParam(name = "callbackDTO", value = "支付中心回调接口参数", dataType = "CallbackDTO", dataTypeClass = CallbackDTO.class, required = true)
    @PostMapping(value = "/callback")
    public String callback(@RequestBody CallbackDTO callbackDTO){
        log.info("请求参数{}",callbackDTO.getParam());
        if (StrUtil.isBlank(callbackDTO.getParam())) {
            return fail;
        }
        //参数解密
        Callback callback = clientPayService.decode(callbackDTO.getParam());
        if (callback == null){
            return fail;
        }
        //校验实际支付金额和订单金额是否一致
        String busTradeNo = clientPayService.queryBusTradeNoByOutTradeNo(callback.getOutTradeNo());
        ClientOrder clientOrder = clientOrderService.selectByBusTradeNo(busTradeNo);
        int multiply;
        //Stripe支付加上手续费校验金额
        if (callback.getStripeCharge() != null && callback.getStripeCharge().compareTo("0") > 0){
            multiply = NumberUtils.changeY2F(clientOrder.getAmount().add(clientOrder.getCharge()).doubleValue());
        }else {
            multiply = NumberUtils.changeY2F(clientOrder.getAmount().doubleValue());
        }
        if (! String.valueOf(multiply).equals(callback.getInCome())){
            log.info("订单号 {} 支付金额 {} 和订单金额 {} 不一致，不发货",busTradeNo,callback.getInCome(),multiply);
            return success;
        }
        Integer payStatus = SendNotifyConstant.PAY_SUCCESS.equals(callback.getSendNotify()) ? PayStatusConstant.PAY_YES :PayStatusConstant.PAY_FAIL;
        //修改支付信息和订单信息
        clientPayService.updatePaymentAndOrderStatus(callback,payStatus,busTradeNo);
        //如果是支付失败，直接返回成功
        if (! PayStatusConstant.PAY_YES.equals(payStatus)){
            log.info("订单号 {} 没有支付成功，无需发货",busTradeNo);
            return success;
        }
        //进行异步发货
        clientPayService.orderShip(busTradeNo);
        return success;
    }

    @ApiOperation("检查支付状态")
    @ApiImplicitParam(name = "dto", value = "订单号", dataType = "GetOrderInfoListDTO", dataTypeClass = GetOrderInfoListDTO.class, required = true)
    @PostMapping(value = "/checkPay", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<CheckPayVO> checkPay(@RequestBody GetOrderInfoListDTO dto) {
        Boolean isPay = clientPayService.checkPayStatus(dto.getBusTradeNo());
        CheckPayVO payVO = CheckPayVO.builder().isPay(isPay).build();
        return JsonResponseUtil.succ(payVO);
    }

    @ApiOperation("测试订单分账接口")
    @GetMapping("/testProfitSharing")
    public JsonResult<Boolean> testProfitSharing(Long orderId) {
        /*ClientOrder order = orderService.selectById(orderId);
        RechargeOrderProfitSharingDTO orderProfitSharingDTO = new RechargeOrderProfitSharingDTO();
        orderProfitSharingDTO.setOrderId(order.getOrderId());
        orderProfitSharingDTO.setAmount(order.getAmount());
        orderProfitSharingDTO.setCarId(order.getCarId());
        profitSharingBizHandler.profit(orderProfitSharingDTO);*/
        return JsonResponseUtil.succ();
    }

    @Deprecated
    @ApiOperation("向paycenter发起查询支付状态请求")
    @ApiImplicitParam(name = "outTradeNo", value = "订单号", dataType = "String", dataTypeClass = String.class, required = true)
    @PostMapping(value = "/queryPayStatusToPaycenter", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<PayCenterResult> queryPayStatusToPaycenter(@RequestParam String outTradeNo) {
        PayCenterResult payCenterResult = clientPayService.queryPayStatusToPaycenter(outTradeNo);
        // 查询失败，则直接返回支付未成功
        if(null == payCenterResult || payCenterResult.getCode() == -1 || null == payCenterResult.getData()){
            log.info("订单号 {} 未支付成功",outTradeNo);
            return JsonResponseUtil.succ(payCenterResult);
        }
        //修改支付信息
        //确定状态 支付中心返回的状态: 1下单中，2下单成功，3下单失败，4等待支付，5支付成功，6支付失败
        String status = payCenterResult.getData().getStatus();
        Integer actualPayStatus = null;
        if ("5".equals(status)){
            actualPayStatus = PayStatusConstant.PAY_YES;
        }else if ("6".equals(status)){
            actualPayStatus = PayStatusConstant.PAY_FAIL;
        }else {
            log.info("主动发起支付状态查询，订单号 {} 暂时无法同步到支付状态",outTradeNo);
            payCenterResult.setCode(-1);
            return JsonResponseUtil.succ(payCenterResult);
        }
        String tradeNo = payCenterResult.getData().getTradeNo();
        Callback callback = Callback.builder().tradeNo(tradeNo).outTradeNo(outTradeNo).build();
        clientPayService.updatePayment(callback,actualPayStatus);
        log.info("主动发起支付状态查询，订单号 {} 同步到支付状态，状态为 {}",outTradeNo,actualPayStatus.compareTo(5)==0?"支付成功":"支付失败");
        return JsonResponseUtil.succ(payCenterResult);
    }

    @ApiOperation("手动分账")
    @PostMapping(value = "/manualBilling")
    public String manualBilling(@RequestParam String busTradeNo){
        ClientOrder clientOrder = clientOrderService.selectByBusTradeNo(busTradeNo);
        clientOrderService.manualBilling(clientOrder);
        return success;
    }

    @ApiOperation("免费体验")
    @PostMapping(value = "/freeExperience")
    public JsonResult<Integer> freeExperience(@RequestBody FreeExperienceDTO dto){
        clientOrderService.freeExperience(dto.getCarId());
        return JsonResponseUtil.succ();
    }

    @ApiOperation("支付中心回调服务商支付")
    @ApiImplicitParam(name = "callbackDTO", value = "支付中心回调接口参数", dataType = "CallbackDTO", dataTypeClass = CallbackDTO.class, required = true)
    @PostMapping(value = "/serviceProvider/callback")
    public String providerCallback(@RequestBody CallbackDTO callbackDTO) {
        log.info("请求参数{}", callbackDTO.getParam());
        if (StrUtil.isBlank(callbackDTO.getParam())) {
            return fail;
        }
        //参数解密
        Callback callback = clientPayService.decode(callbackDTO.getParam());
        if (callback == null) {
            return fail;
        }
        //校验实际支付金额和订单金额是否一致
        String busTradeNo = clientPayService.queryServiceBusTradeNoByOutTradeNo(callback.getOutTradeNo());
        ClientServiceProviderOrder query = ClientServiceProviderOrder.builder().busTradeNo(busTradeNo).build();
        ClientServiceProviderOrder order = serviceProviderOrderService.selectOne(query);
        int multiply = NumberUtils.changeY2F(order.getAmount().doubleValue());
        if (! String.valueOf(multiply).equals(callback.getInCome())){
            log.info("订单号 {} 支付金额 {} 和订单金额 {} 不一致，不发货",busTradeNo,callback.getInCome(),multiply);
            return success;
        }
        Integer payStatus = SendNotifyConstant.PAY_SUCCESS.equals(callback.getSendNotify()) ? PayStatusConstant.PAY_YES :PayStatusConstant.PAY_FAIL;
        //修改支付信息和订单状态
        clientPayService.updatePaymentAndServiceProviderOrder(callback,payStatus,order);
        //如果是支付失败，直接返回成功
        if (! PayStatusConstant.PAY_YES.equals(payStatus)){
            log.info("订单号 {} 没有支付成功，无需发货",busTradeNo);
            return success;
        }
        //进行异步发货
        serviceProviderOrderService.serviceProviderOrderShip(busTradeNo);
        return success;
    }


}
