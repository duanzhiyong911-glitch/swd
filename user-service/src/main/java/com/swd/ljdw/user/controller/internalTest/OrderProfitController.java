package com.swd.ljdw.user.controller.internalTest;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.mid.profit.SaasOrderProfitDTO;
import com.swd.ljdw.user.rabbitmq.QueueListenerSaasOrderProfit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 订单分账 (内部做调试定位问题用)
 * @author huangjd
 * @date 2024/7/24 17:07
 */
@RequestMapping("/internal-test")
@RestController
public class OrderProfitController {
    @Autowired
    private QueueListenerSaasOrderProfit profit;

    /**
     * 订单分账 测试接口
     * @param respMsg
     * @return
     */
    @PostMapping("/orderProfit")
    public JsonResult testOrderProfit(@RequestParam("respMsg") String respMsg ){
        SaasOrderProfitDTO orderProfitDTO = JSONObject.parseObject(respMsg, SaasOrderProfitDTO.class);
        profit.profit(orderProfitDTO);
        //todo 测试
//        System.out.println("测试订单分账");
        return JsonResponseUtil.succ();
    }
}
