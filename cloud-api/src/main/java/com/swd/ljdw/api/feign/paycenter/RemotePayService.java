package com.swd.ljdw.api.feign.paycenter;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.commons.result.AjaxResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 支付中心
 */
@FeignClient(name = ServiceName.PAY_CENTER, path = RemotePayService.PATH)
public interface RemotePayService {

    String PATH = "/payCenter";

    /**
     * 下单
     */
    @GetMapping("/getPayCode")
    AjaxResult getPayCode(@RequestParam(required = false, name = "describe") String describe,
                          @RequestParam(required = false, name = "totalAmount") String totalAmount,
                          @RequestParam(required = false, name = "payType") String payType,
                          @RequestParam("originType") Integer originType,
                          @RequestParam(required = false, name = "openId") String openId,
                          @RequestParam("platformType") Integer platformType);


    /**
     * 查询订单
     */
    @GetMapping("/queryOrder")
    AjaxResult queryOrder(@RequestParam(required = false, name = "outTradeNo") String outTradeNo);


}
