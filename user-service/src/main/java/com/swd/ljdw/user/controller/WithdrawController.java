package com.swd.ljdw.user.controller;


import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.schedule.WithdrawJob;
import com.swd.ljdw.user.entity.pojo.CallbackDTO;
import com.swd.ljdw.user.entity.pojo.profit.WithdrawalsDetail;
import com.swd.ljdw.user.entity.pojo.profit.WithdrawalsDetailDTO;
import com.swd.ljdw.user.entity.pojo.withdraw.ApiUserSignContractResponse;
import com.swd.ljdw.user.entity.pojo.withdraw.GetOrderResponse;
import com.swd.ljdw.user.service.withdraw.WithdrawContext;
import com.swd.ljdw.user.service.withdraw.YunZhangHuWithdrawImpl;
import com.swd.ljdw.base.core.util.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

/**
 * @author ch
 * @since 2023年7月31日
 * 提现模块
 */
@Api(tags = "提现模块")
@RestController
@RequestMapping("/account")
public class WithdrawController extends AbstractController {

    @Autowired
    private WithdrawContext withdrawContext;

    @Autowired
    private YunZhangHuWithdrawImpl yhangHuWithdrawImpl;

    @Autowired
    private WithdrawJob withdrawJob;

    @ApiOperation("账户提现")
    @ApiParam(name = "withdrawalsDetailDTO", value = "实体VO")
    @PostMapping("/withdraw")
    public JsonResult<String> withdraw(@RequestBody WithdrawalsDetailDTO withdrawalsDetailDTO) {
        //非空校验
        Assert.notNull(withdrawalsDetailDTO.getReceivingAccount(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(withdrawalsDetailDTO.getReceiver(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(withdrawalsDetailDTO.getWithdrawalsAmount(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(withdrawalsDetailDTO.getReceivedAmount(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(withdrawalsDetailDTO.getDeductionAmount(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(withdrawalsDetailDTO.getServiceCharge(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(withdrawalsDetailDTO.getType(), DetailedErrorType.PARAM_IS_NULL);
        JsonResult withdraw = withdrawContext.withdraw(withdrawalsDetailDTO);
        return withdraw;
    }

    @ApiOperation("支付中心回调接口")
    @ApiImplicitParam(name = "callbackDTO", value = "支付中心回调接口参数", required = true)
    @PostMapping(value = "/callback")
    public String callback(@RequestBody CallbackDTO callbackDTO) {
        return withdrawContext.callbackNotification(callbackDTO);
    }

    @ApiOperation("获取签约链接")
    @PostMapping(value = "/getUserSignContract")
    public JsonResult<ApiUserSignContractResponse> getUserSignContract() {
        ApiUserSignContractResponse userSignContract = yhangHuWithdrawImpl.getUserSignContract();
        if (!Objects.isNull(userSignContract)) {
            return JsonResponseUtil.succ(userSignContract);
        } else {
            return JsonResponseUtil.fail(SourceErrorType.SERVICE);
        }
    }

    @ApiOperation("查询并更新订单状态")
    @GetMapping(value = "/getAndUpdateOrderInfo")
    public JsonResult<WithdrawalsDetail> getAndUpdateOrderInfo(String busTradeNo) {
        Assert.hasLength(busTradeNo, DetailedErrorType.PARAM_IS_NULL);
        WithdrawalsDetail andUpdateOrderInfo = withdrawContext.getAndUpdateOrderInfo(busTradeNo);
        return JsonResponseUtil.succ(andUpdateOrderInfo);
    }

    @ApiOperation("查询云账户订单状态")
    @GetMapping(value = "/getOrderInfoByOrderId")
    public JsonResult<GetOrderResponse> getOrderInfoByOrderId(String busTradeNo) {
        Assert.hasLength(busTradeNo, DetailedErrorType.PARAM_IS_NULL);
        GetOrderResponse andUpdateOrderInfo = withdrawContext.getOrderInfoByOrderId(busTradeNo);
        return JsonResponseUtil.succ(andUpdateOrderInfo);
    }

    @ApiOperation("提现中订单更新定时任务")
    @GetMapping(value = "/updateWithdrawingTask")
    public JsonResult updateWithdrawingTask() {
        withdrawJob.withdrawalTask();
        return JsonResponseUtil.succ("操作成功");
    }

    @ApiOperation("成功订单更新定时任务")
    @GetMapping(value = "/updateSuccessfulOrderTask")
    public JsonResult updateSuccessfulOrderTask() {
        withdrawJob.successfulWithdrawalTask();
        return JsonResponseUtil.succ("操作成功");
    }
}
