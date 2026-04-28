package com.swd.ljdw.function.pack.controller.order;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.feign.function.pack.RemoteSaasOrderService;
import com.swd.ljdw.api.pojo.device.RemoteValidInfoResVo;
import com.swd.ljdw.api.pojo.function.pack.RemoteGetSaasOrderReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteRenewalCountForSaleArchive;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderDetailResDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderResDto;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.constant.translate.VersionNameTranslate;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.convertor.ValidImeiConvertor;
import com.swd.ljdw.function.pack.entity.dto.order.*;
import com.swd.ljdw.function.pack.entity.po.VersionPeriod;
import com.swd.ljdw.function.pack.entity.pojo.activity.Activity;
import com.swd.ljdw.function.pack.entity.vo.order.*;
import com.swd.ljdw.function.pack.entity.vo.version.VersionPeriodVO;
import com.swd.ljdw.function.pack.entity.vo.version.VersionVO;
import com.swd.ljdw.function.pack.mapper.core.ActivityMapper;
import com.swd.ljdw.function.pack.service.LanguageTransService;
import com.swd.ljdw.function.pack.service.RedisService;
import com.swd.ljdw.function.pack.service.SaasOrderService;
import com.swd.ljdw.function.pack.service.VersionPeriodService;
import com.swd.ljdw.function.pack.service.VersionService;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.util.StringUtil;
import io.seata.spring.annotation.GlobalTransactional;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Api(tags = "SaaS-订单")
@RestController
@RequestMapping(RemoteSaasOrderService.PATH)
public class SaasOrderController extends AbstractController implements RemoteSaasOrderService {

    @Autowired
    private SaasOrderService saasOrderService;
    
    @Autowired
    private CarService carService;
    
    @Autowired
    private RedisService redisService;
    
    @Autowired
    private VersionService versionService;
    @Autowired
    private LanguageTransService languageTransService;

    @Autowired
    private VersionPeriodService versionPeriodService;

    @ApiOperation("生成支付订单-此接口不对外提供，createOrders是对外提供的接口")
    @PostMapping(value = "/generatePayOrders", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<BasePayOrderVO> generatePayOrders(@RequestBody BasePayOrderDTO payOrderDTO) {
        TokenUser tokenUser = getTokenUser();
        Assert.notNull(payOrderDTO.getCarBatchId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(payOrderDTO.getOperateType(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(payOrderDTO.getVersionId(), DetailedErrorType.PARAM_IS_NULL);
        BasePayOrderVO basePayOrderVO = saasOrderService.generatePayOrders(payOrderDTO, tokenUser);
        // 生成待支付订单的redis缓存
        redisService.add(RedisConstant.SAAS_ORDER_DETAIL_KEY + basePayOrderVO.getBusTradeNo(), JSONObject.toJSONString(basePayOrderVO), SaasOrderConstant.DEFAULT_ORDER_DELAY);
        return JsonResponseUtil.succ(basePayOrderVO);
    }


    @ApiOperation("生成支付订单")
    // @GlobalTransactional(timeoutMills = 100000, name = "createOrdersTransactional", rollbackFor = Exception.class)
    @PostMapping(value = "/createOrders", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<BasePayOrderVO> createOrders(@RequestBody BasePayOrderDTO payOrderDTO) {
        Assert.notNull(payOrderDTO.getOperateType(), DetailedErrorType.PARAM_IS_NULL);
        if (CollectionUtils.isEmpty(payOrderDTO.getImeiList())&&CollectionUtils.isEmpty(payOrderDTO.getCardOrders())){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        Assert.notNull(payOrderDTO.getPeriodId(), DetailedErrorType.PARAM_IS_NULL);
        if ((CollectionUtils.isNotEmpty(payOrderDTO.getImeiList()) &&
                        payOrderDTO.getImeiList().size() > BatchLimitConstant.MAX_COUNT_5000)||
                (CollectionUtils.isNotEmpty(payOrderDTO.getCardOrders()) &&
                        payOrderDTO.getCardOrders().size() > BatchLimitConstant.MAX_COUNT_5000)){
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }
        payOrderDTO.setEntId(payOrderDTO.getEntId() == null ? getTokenUser().getEntId() : payOrderDTO.getEntId());
        VersionPeriod versionPeriod = versionPeriodService.getOne(new LambdaQueryWrapper<VersionPeriod>().eq(VersionPeriod::getPeriodId, payOrderDTO.getPeriodId()));
        Integer lifetime = versionPeriod.getLifetime();
        payOrderDTO.setLifetime(lifetime);
        // 导入需要校验版本id是否填写
        if (payOrderDTO.getOperateType().equals(SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType()) ||
                payOrderDTO.getOperateType().equals(SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType())) {

            Assert.notNull(payOrderDTO.getVersionId(), DetailedErrorType.PARAM_IS_NULL);
            Assert.notNull(payOrderDTO.getAgentConfigId(), DetailedErrorType.PARAM_IS_NULL);
        } else if (payOrderDTO.getOperateType().equals(SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType())){
            VersionVO version = versionService.getVersionByImeis(payOrderDTO.getImeiList(), getTokenUser());
            Long periodId = Objects.isNull(version)?payOrderDTO.getPeriodId():version.getPeriodVOList().stream().filter(period -> period.getLifetime().equals(payOrderDTO.getLifetime())).map(VersionPeriodVO::getPeriodId).findFirst().orElse(payOrderDTO.getPeriodId());
            payOrderDTO.setVersionId(Objects.isNull(version)?payOrderDTO.getVersionId():version.getVersionId());
            payOrderDTO.setPeriodId(periodId);
        } else if (payOrderDTO.getVersionId() == null || payOrderDTO.getAgentConfigId() == null){
            // todo 后续需要优化多版本情况下的续订问题
            VersionVO version = versionService.getVersionByImei(payOrderDTO.getImeiList().get(0), getTokenUser());
            payOrderDTO.setVersionId(version.getVersionId());
            payOrderDTO.setAgentConfigId(version.getAgentConfigVO().getId());
        }
        // todo 校验IMEI集合的信息（续费和升级的校验不清晰，逻辑有问题）
        TokenUser tokenUser = getTokenUser();
        JsonResult<BasePayOrderVO> basePayOrderVOJsonResult = generatePayOrders(tokenUser, payOrderDTO);
        String versionName = basePayOrderVOJsonResult.getData().getVersionName();
        Map<Integer, String> VersionNameTranslateMap = languageTransService.translate(TranslationTypeEnum.OTHER.getType(), VersionNameTranslate.TRANS_CODE_LIST, tokenUser.getLang());
        Integer code = VersionNameTranslate.TRANS_CODE_MAP.get(versionName);
        String versionNameTran = VersionNameTranslateMap.get(code);
        if(StringUtil.isNotBlank(versionNameTran)){
            basePayOrderVOJsonResult.getData().setVersionName(versionNameTran);
        }
        return basePayOrderVOJsonResult;
    }


    @GlobalTransactional(rollbackFor = Exception.class, timeoutMills = 10000) // 设置为 10秒
    public JsonResult<BasePayOrderVO> generatePayOrders(TokenUser tokenUser, BasePayOrderDTO payOrderDTO) {
        JsonResult<RemoteValidInfoResVo> validImeiRes = carService.validImei(ValidImeiConvertor.INSTANCE.basePayReq2Remote(payOrderDTO),tokenUser);
        if (JsonResponseUtil.isFail(validImeiRes.getRet())) {
            return JsonResponseUtil.fail(validImeiRes.getMsg());
        }
        if (validImeiRes.getData().getBatchId() == null) {
            BasePayOrderVO basePayOrderVO = new BasePayOrderVO();
            basePayOrderVO.setInvalidList(validImeiRes.getData().getInvalidList());
            return JsonResponseUtil.succ(basePayOrderVO);
        }
        payOrderDTO.setCarBatchId(validImeiRes.getData().getBatchId());
        // 插入失败imei信息
        JsonResult<BasePayOrderVO> basePayOrderVOJsonResult = this.generatePayOrders(payOrderDTO);
        basePayOrderVOJsonResult.getData().setInvalidList(validImeiRes.getData().getInvalidList());

        return basePayOrderVOJsonResult;
    }

    @ApiOperation("订单预览")
    @PostMapping(value = "/orderPreview", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<SaasOrderPreviewVO> orderPreview(@RequestBody SaasOrderPreviewDTO reqDto) {
        Assert.notNull(reqDto.getCarBatchId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getAgentPrice(), DetailedErrorType.PARAM_IS_NULL);
        SaasOrderPreviewVO orderPreviewVO = saasOrderService.orderPreview(reqDto);
        int total = orderPreviewVO.getPreviewCarList().size();
        orderPreviewVO.setPreviewCarList(orderPreviewVO.getPreviewCarList().stream()
                .skip((reqDto.getPageIndex() - 1) * reqDto.getPageSize()) // 跳过前面的元素
                .limit(reqDto.getPageSize()) // 限制取得的元素数量
                .collect(Collectors.toList()));
        return JsonResponseUtil.succ(orderPreviewVO, total, reqDto.getPageIndex(), reqDto.getPageSize());
    }

    @ApiOperation("计算订单总金额")
    @PostMapping(value = "/calcOrderTotalAmount", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<SaasOrderCalcAmountVO> calcOrderTotalAmount(@RequestBody SaasOrderCalcAmountDTO orderCalcAmountDTO) {
        Assert.notNull(orderCalcAmountDTO.getCarBatchId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(orderCalcAmountDTO.getAgentPrice(), DetailedErrorType.PARAM_IS_NULL);
        SaasOrderCalcAmountVO orderCalcAmountVO = saasOrderService.calcOrderTotalAmount(orderCalcAmountDTO);
        return JsonResponseUtil.succ(orderCalcAmountVO);
    }

    @ApiOperation("计算SIM卡费用")
    @GetMapping(value = "/calcSimCardAmount")
    public JsonResult<SaasSimCardCalcAmountVO> calcSimCardAmount(@RequestParam("carBatchId") Long carBatchId,
                                                                 @RequestParam("operateType") Integer operateType) {
        Assert.notNull(carBatchId, DetailedErrorType.PARAM_IS_NULL);
        SaasSimCardCalcAmountVO calcAmountVO = saasOrderService.calcSimCardAmount(carBatchId, operateType);
        return JsonResponseUtil.succ(calcAmountVO);
    }

    @ApiOperation("订单列表查询")
    @PostMapping(value = "/getList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<SaasOrderListVO>> getList(@RequestBody SaasOrderListQueryDTO queryDTO) {
        TokenUser user = getTokenUser();
        Assert.notNull(queryDTO, DetailedErrorType.PARAM_IS_NULL);
        queryDTO.setEntId(Optional.ofNullable(queryDTO.getEntId()).orElse(user.getEntId()));
        IPage<SaasOrderListVO> pageResult = saasOrderService.getList(queryDTO);
        return JsonResponseUtil.succ(pageResult.getRecords(), (int) pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @ApiOperation("订单列表导出")
    @PostMapping(value = "/exportList", produces = MediaType.APPLICATION_JSON_VALUE)
    @CommonRepeatRequestChecker
    public void exportList(@RequestBody SaasOrderListQueryDTO queryDTO, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        Assert.notNull(queryDTO, DetailedErrorType.PARAM_IS_NULL);
        queryDTO.setEntId(Optional.ofNullable(queryDTO.getEntId()).orElse(user.getEntId()));
        saasOrderService.exportList(queryDTO, user.getTimeZone(), user.getLang(), response);
    }

    @ApiOperation("订单详情（根据orderId或者busTradeNo查询）")
    @GetMapping(value = "/getOrderDetail")
    public JsonResult<SaasOrderDetailVO> getOrderDetail(@RequestParam(value = "orderId",required = false) Long orderId,
                                                        @RequestParam(value = "busTradeNo",required = false) String busTradeNo) {
        TokenUser tokenUser = getTokenUser();
        SaasOrderDetailVO detailVO = saasOrderService.getOrderDetail(orderId,busTradeNo);

        Map<Integer, String> translateMap = languageTransService.translate(TranslationTypeEnum.OTHER.getType(),
                VersionNameTranslate.TRANS_CODE_LIST,
                tokenUser.getLang());
        Integer code = VersionNameTranslate.TRANS_CODE_MAP.get(detailVO.getVersionName());
        String versionNameTranslate = translateMap.get(code);
        if (StringUtil.isNotBlank(versionNameTranslate)){
            detailVO.setVersionName(versionNameTranslate);
        }
        return JsonResponseUtil.succ(detailVO);
    }
    
    @ApiOperation("未支付订单详情(根据orderId)")
    @GetMapping(value = "/getUnPaidOrderDetail")
    public JsonResult<BasePayOrderVO> getUnPaidOrderDetail(@RequestParam(value = "busTradeNo",required = true) String busTradeNo) {
        Assert.notNull(busTradeNo, DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(saasOrderService.getUnPaidOrderDetail(busTradeNo));
    }
    

    @Override
    @GetMapping("/getRenewalImeiList")
    public JsonResult<List<String>> getRenewalImeiList(String startTime, String endTime){
        List<String> imeiList = saasOrderService.getRenewalImeiList(startTime, endTime);
        return JsonResponseUtil.succ(imeiList);
    }

    @ApiOperation("取消订单")
    @OperationLog(module = BusinessType.ORDER_MANAGEMENT, action = OperationType.CANCEL)
    @PostMapping("/cancelOrder")
    public JsonResult<Void> cancelOrder(@RequestBody CancelOrderReqDTO reqDTO){
        Assert.notNull(reqDTO.getOrderId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDTO.getBusTradeNo(), DetailedErrorType.PARAM_IS_NULL);
        saasOrderService.cancelOrder(reqDTO.getOrderId(), reqDTO.getBusTradeNo());
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<RemoteSaasOrderResDto> getOrder(RemoteGetSaasOrderReqDto reqDto) {
        return JsonResponseUtil.succ(saasOrderService.getOrder(reqDto.getBatchId(), reqDto.getOperateTypeList()));
    }

    /**
     * 这里业务订单号（bus_trade_no）作为模糊查询的条件，非必填
     *
     * @param orderIdList 订单id列表
     * @return 订单信息列表 {@link RemoteSaasOrderResDto}
     */
    @Override
    @ApiOperation("根据订单Id列表、业务订单号(非必填)批量查询订单信息")
    @PostMapping("/getOrderListByOrderIds")
    public JsonResult<List<RemoteSaasOrderResDto>> getOrderListByOrderIds(@RequestParam("orderIdList") List<Long> orderIdList) {
        return JsonResponseUtil.succ(saasOrderService.getOrderListByOrderIds(orderIdList));
    }

    @Override
    public JsonResult<RemoteSaasOrderResDto> getOrderByBusTradeNo(String busTradeNo) {
        return JsonResponseUtil.succ(saasOrderService.getOrderByBusTradeNo(busTradeNo));
    }

    @Override
    public JsonResult<Long> getCarBatchDeviceCount(Long carBatchId) {
        return JsonResponseUtil.succ(saasOrderService.getCarBatchDeviceCount(carBatchId));
    }

    @Override
    public JsonResult<List<RemoteSaasOrderDetailResDto>> getListByBusTradeNoList(List<String> busTradeNoList) {
        return JsonResponseUtil.succ(saasOrderService.getListByBusTradeNoList(busTradeNoList));
    }

    @Override
    public JsonResult<List<RemoteRenewalCountForSaleArchive>> getRenewalSaleArchiveList(String beginOfMonth, String endOfDate) {
        return JsonResponseUtil.succ(saasOrderService.getRenewalSaleArchiveList(beginOfMonth, endOfDate));
    }


}
