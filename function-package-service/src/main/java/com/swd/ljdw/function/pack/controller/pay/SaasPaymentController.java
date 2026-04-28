package com.swd.ljdw.function.pack.controller.pay;

import com.swd.ljdw.api.feign.function.pack.RemoteSaasPaymentService;
import com.swd.ljdw.api.pojo.function.pack.RemoteCallbackDTO;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.dto.payment.BasePaymentDTO;
import com.swd.ljdw.function.pack.entity.dto.payment.SaasCheckPayDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.CallbackDTO;
import com.swd.ljdw.function.pack.entity.vo.payment.BasePaymentVO;
import com.swd.ljdw.function.pack.entity.vo.payment.SaasCheckPayVO;
import com.swd.ljdw.function.pack.service.SaasPaymentService;
import io.seata.spring.annotation.GlobalTransactional;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zcone
 */
@Api(tags = "saas-支付")
@RestController
@RequestMapping("/saas/charge")
public class SaasPaymentController extends AbstractController implements RemoteSaasPaymentService {

    @Autowired
    private SaasPaymentService saasPaymentService;

    @GlobalTransactional(rollbackFor = Exception.class)
    @ApiOperation("saas-扫码支付入口")
    @OperationLog(module = BusinessType.ORDER_MANAGEMENT, action = OperationType.PAY)
    @PostMapping(value = "/pay", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<BasePaymentVO> pay(@RequestBody BasePaymentDTO basePaymentDTO) {
        TokenUser tokenUser = getTokenUser();
        Assert.notNull(basePaymentDTO.getBusTradeNo(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(basePaymentDTO.getPayType(), DetailedErrorType.PARAM_IS_NULL);
        return saasPaymentService.pay(basePaymentDTO, tokenUser);
    }

    @Override
    @ApiOperation("pay-Center支付中心回调接口")
    @ApiImplicitParam(name = "callbackDTO", value = "支付中心回调接口参数", dataType = "CallbackDTO", dataTypeClass = CallbackDTO.class, required = true)
//    @PostMapping(value = "/callback")
    public JsonResult<String> callback(@RequestBody RemoteCallbackDTO callbackDTO) {
        return saasPaymentService.callback(callbackDTO);
    }

    @ApiOperation("检查支付状态")
    @PostMapping(value = "/checkPay", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<SaasCheckPayVO> checkPay(@RequestBody SaasCheckPayDTO checkPayDTO) {
        Boolean isPay = saasPaymentService.checkPayStatus(checkPayDTO.getBusTradeNo());
        SaasCheckPayVO checkPayVO = SaasCheckPayVO.builder()
                .isPay(isPay ? YesOrNoConstant.YES : YesOrNoConstant.NO)
                .build();

        return JsonResponseUtil.succ(checkPayVO);
    }

}