package com.swd.ljdw.function.pack.controller.order;

import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.constant.PackTypeConstant;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.CalculatedAmountDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PaymentRecordDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PlatformPaymentDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ProviderOrderCreateDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.CalculatedAmountVO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.ServiceProviderPackageVO;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.ServiceOrdeStatusVO;
import com.swd.ljdw.function.pack.service.ClientPackageService;
import com.swd.ljdw.function.pack.service.IClientServiceProviderOrderService;
import com.swd.ljdw.function.pack.strategy.pay.context.PaymentContext;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 服务商订单表 前端控制器
 * </p>
 *
 * @author ch
 * @since 2023-09-04
 */
@Api(tags = "服务商订单")
@RestController
@RequestMapping("/providerOrder")
@Validated
public class ClientServiceProviderOrderController {

    @Autowired
    private PaymentContext paymentContext;
    @Autowired
    private IClientServiceProviderOrderService serviceProviderOrderService;
    @Autowired
    private ClientPackageService clientPackageServiceImpl;

    @ApiOperation("测试校验")
    @PostMapping(value = "/testPostValidator", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Void> testPostValidator(@Validated @RequestBody ProviderOrderCreateDTO createDTO) {
        int result = 1/0;
        return JsonResponseUtil.succ();
    }

    @ApiOperation("测试校验")
    @GetMapping(value = "/testGetValidator", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Void> testGetValidator(@RequestParam Long id) {
        int result = 1/0;
        return JsonResponseUtil.succ();
    }

    @ApiOperation("生成订单")
    @PostMapping(value = "/createOrder", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Map<String, String>> getScanCode(@RequestBody ProviderOrderCreateDTO createDTO) {
        Assert.notNull(createDTO.getAmount(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(createDTO.getDeviceIdList(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(createDTO.getPackId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(createDTO.getResidueDegree(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(createDTO.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(createDTO.getPayType(), DetailedErrorType.PARAM_IS_NULL);
        return paymentContext.createOrder(createDTO);
    }


    @ApiOperation("生成支付记录、二维码")
    @PostMapping(value = "/generatePaymentRecord", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult paymentByOrderId(@RequestBody PaymentRecordDTO paymentDTO) {
        Assert.notNull(paymentDTO.getOrderId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(paymentDTO.getPayType(), DetailedErrorType.PARAM_IS_NULL);
        return paymentContext.createPaymentRecord(paymentDTO);
    }

    @ApiOperation("支付")
    @PostMapping(value = "/payment", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult payment(@RequestBody PlatformPaymentDTO paymentDTO) {
        Assert.notNull(paymentDTO.getOrderId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(paymentDTO.getPayType(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(paymentDTO.getVerificationCode(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(paymentDTO.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(paymentDTO.getUuid(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(paymentDTO.getCurrency(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(paymentDTO.getPhone(), DetailedErrorType.PARAM_IS_NULL);
        return paymentContext.payment(paymentDTO);
    }


    @ApiOperation("查询订单状态")
    @ApiImplicitParam(name = "outTradeNo", value = "平台支付订单号", dataType = "String", dataTypeClass = String.class, required = true)
    @GetMapping(value = "/getProviderOrderStatus", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ServiceOrdeStatusVO> getProviderOrderStatus(@RequestParam String outTradeNo) {
        Assert.notNull(outTradeNo, DetailedErrorType.PARAM_IS_NULL);
        ServiceOrdeStatusVO providerOrderStatus = serviceProviderOrderService.getProviderOrderStatus(outTradeNo);
        return JsonResponseUtil.succ(providerOrderStatus);
    }

    @ApiOperation("服务商订单套餐下拉列表")
    @GetMapping(value = "/getServiceProviderPackageList", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "packName", value = "套餐名称", dataType = "string", dataTypeClass = String.class, required = false),
            @ApiImplicitParam(name = "serviceProviderId", value = "服务商id", dataType = "string", dataTypeClass = String.class, required = true),
            @ApiImplicitParam(name = "onSale", value = "销售状态;1.上架 0.下架", dataType = "string", dataTypeClass = String.class, required = false)})
    public JsonResult<List<ServiceProviderPackageVO>> getServiceProviderPackageList(@RequestParam(required = false) String packName,
                                                                                    @RequestParam(required = false) Long serviceProviderId,
                                                                                    @RequestParam(required = false) Integer onSale) {
        Assert.notNull(serviceProviderId, DetailedErrorType.PARAM_IS_NULL);
        List<ClientPackage> list = clientPackageServiceImpl.selectCustomPackageByConditions(packName, serviceProviderId, onSale, PackTypeConstant.TRACE);
        ArrayList<ServiceProviderPackageVO> serviceProviderPackageVOS = new ArrayList<>();
        list.stream().filter(item ->
                item.getPrimePrice().compareTo(new BigDecimal("0")) > 0
        ).forEach(item -> {
            ServiceProviderPackageVO serviceProviderPackageVO = new ServiceProviderPackageVO();
            BeanUtils.copyProperties(item, serviceProviderPackageVO);
            String price = "0";
            if (!Objects.isNull(item.getPrimePrice())) {
                price = item.getPrimePrice().toString();
            }
            serviceProviderPackageVO.setPackName(item.getPackName() + "-" + price + "元/次");
            serviceProviderPackageVOS.add(serviceProviderPackageVO);
        });
        return JsonResponseUtil.succ(serviceProviderPackageVOS);
    }


    @ApiOperation("计算支付金额")
    @PostMapping(value = "/calculatePayment", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<CalculatedAmountVO> calculatePayment(@RequestBody CalculatedAmountDTO amountDTO) {
        Assert.notNull(amountDTO.getDeviceIds(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(amountDTO.getPackId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(amountDTO.getUserId(), DetailedErrorType.PARAM_IS_NULL);
        return serviceProviderOrderService.calculatePayment(amountDTO);
    }

}
