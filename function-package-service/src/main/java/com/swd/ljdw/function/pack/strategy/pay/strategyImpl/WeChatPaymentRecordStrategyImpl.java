package com.swd.ljdw.function.pack.strategy.pay.strategyImpl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.constant.PayStatusConstant;
import com.swd.ljdw.function.pack.constant.PayTypeConstant;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientServiceProviderOrder;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PayCenterReqDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PaymentRecordDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ProviderOrderCreateDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.PayCenterRespVO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.ProviderOrderCreateVO;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientPayment;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.PayCenterResult;
import com.swd.ljdw.function.pack.mapper.core.ClientPaymentMapper;
import com.swd.ljdw.function.pack.service.ClientGiftDeviceRecordService;
import com.swd.ljdw.function.pack.service.impl.ClientPackageServiceImpl;
import com.swd.ljdw.function.pack.service.impl.RemotePayCenterServiceImpl;
import com.swd.ljdw.function.pack.strategy.pay.OrderStrategy;
import com.swd.ljdw.function.pack.strategy.pay.PaymentRecordStrategy;
import com.swd.ljdw.function.pack.strategy.pay.common.PaymentCommonServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Objects;

@Slf4j
@Service
public class WeChatPaymentRecordStrategyImpl implements PaymentRecordStrategy<PaymentRecordDTO>, OrderStrategy<ProviderOrderCreateDTO> {

    @Autowired
    private PaymentCommonServiceImpl wechatPaymentCommonServiceImpl;
    @Autowired
    private RemotePayCenterServiceImpl remotePayCenterServiceImpl;
    @Resource
    private ClientPaymentMapper clientPaymentMapper;
    @Autowired
    private ClientPackageServiceImpl packageServiceImpl;
    @Autowired
    private ClientGiftDeviceRecordService clientGiftDeviceRecordService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public JsonResult createOrder(ProviderOrderCreateDTO paymentDTO) {
        // 前置校验
        wechatPaymentCommonServiceImpl.preCheck(paymentDTO);
        // 保存订单
        Long orderId = wechatPaymentCommonServiceImpl.saveOrder(paymentDTO);
        //生成设备信息记录
        clientGiftDeviceRecordService.generateDeviceInfo(paymentDTO,orderId);
        HashMap<String, String> map = new HashMap<>();
        map.put("orderId", String.valueOf(orderId));
        return JsonResponseUtil.succ(map);
    }


    @Override
    @Transactional
    public JsonResult createPaymentRecord(PaymentRecordDTO paymentDTO) {
        Long orderId = paymentDTO.getOrderId();
        Integer payType = paymentDTO.getPayType();
        // 检查订单
        ClientServiceProviderOrder orderInfo = wechatPaymentCommonServiceImpl.checkServiceProviderOrder(orderId);

        if (!Objects.isNull(orderInfo.getPayId())) {
            LambdaQueryWrapper<ClientPayment> lambdaQueryWrapper = Wrappers.lambdaQuery(ClientPayment.class);
            lambdaQueryWrapper.eq(ClientPayment::getPayId, orderInfo.getPayId());
            ClientPayment clientPayment = clientPaymentMapper.selectOne(lambdaQueryWrapper);
            if (Objects.isNull(clientPayment)) {
                log.error("订单：{}，支付订单信息异常,payId:{}", orderId, orderInfo.getPayId());
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }

            if (PayStatusConstant.PAY_YES.compareTo(clientPayment.getStatus()) == 0) {
                throw new BaseException(DetailedErrorType.REPEAT_REQUEST);
            } else {
                String outTradeNo = clientPayment.getOutTradeNo();
                //去paycenter查最新的支付情况
                PayCenterResult payCenterResult = remotePayCenterServiceImpl.queryPayStatusToPaycenter(outTradeNo);
                if (null == payCenterResult || payCenterResult.getCode() == -1 || null == payCenterResult.getData()) {
                    log.info("订单号 {} 暂未支付成功", outTradeNo);
                } else {
                    String status = payCenterResult.getData().getStatus();
                    if ("5".equals(status)) {
                        throw new BaseException(DetailedErrorType.REPEAT_REQUEST);
                    }
                }
            }
        }

        LambdaQueryWrapper<ClientPackage> customPackageQueryWrapper = Wrappers.lambdaQuery(ClientPackage.class);
        customPackageQueryWrapper.eq(ClientPackage::getPackId, orderInfo.getPackId());
        ClientPackage aClientPackage = packageServiceImpl.getOne(customPackageQueryWrapper);
        if (Objects.isNull(aClientPackage)) {
            log.error("套餐id:{} 套餐不存在！",orderInfo.getPackId());
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 保存支付记录
        Long payId = wechatPaymentCommonServiceImpl.savePaymentRecord(orderId, payType, orderInfo.getAmount());
        // 请求微信接口
        PayCenterReqDTO payCenterReqDTO = new PayCenterReqDTO();
        payCenterReqDTO.setPlatformId("4");
        // 微信
        payCenterReqDTO.setPayType(this.payTypeConvertor(payType));
        payCenterReqDTO.setOriginType(3);
        // 单位元转成分
        BigDecimal totalAmount = orderInfo.getAmount().multiply(new BigDecimal("100"));
        int totalAmountInt = totalAmount.intValue();
        payCenterReqDTO.setTotalAmount(String.valueOf(totalAmountInt));
        payCenterReqDTO.setPlatformType(3);
        payCenterReqDTO.setDescribe(aClientPackage.getPackName());
        PayCenterRespVO payCenterRespVO = remotePayCenterServiceImpl.getWxGetScanCodeUrl(payCenterReqDTO);
        ProviderOrderCreateVO providerOrderCreateVO = null;
        if (!Objects.isNull(payCenterRespVO)) {
            providerOrderCreateVO = new ProviderOrderCreateVO();
            providerOrderCreateVO.setQrCodeUrl(payCenterRespVO.getQrUrl());
            providerOrderCreateVO.setOutTradeNo(payCenterRespVO.getOutTradeNo());
            providerOrderCreateVO.setPrepayId(payCenterRespVO.getPrepayId());

            // 更新订单信息
            LambdaUpdateWrapper<ClientPayment> updateWrapper = Wrappers.lambdaUpdate(ClientPayment.class);
            updateWrapper.set(ClientPayment::getOutTradeNo, payCenterRespVO.getOutTradeNo())
                    .eq(ClientPayment::getPayId, payId);
            int update = clientPaymentMapper.update(null, updateWrapper);
            if (update > 0) {
                log.info("更新支付信息成功");
            }
        } else {
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_INCONSISTENT);
        }
        return JsonResponseUtil.succ(providerOrderCreateVO);
    }


    @Override
    public Integer getPayType() {
        return PayTypeConstant.WX;
    }

    /**
     * C端的payType和支付中心的payType不一致，所以需要用以下方法做转换
     * C端payType：1.微信 2.支付宝 3.stripe支付 4.账户余额 5.paypal支付
     * 支付中心payType：0.支付宝 1.微信 2.余额（CMP业务，实际废弃） 3.stripe支付 4.银行卡
     * 目前C端都是微信，所以默认微信
     */
    private String payTypeConvertor(Integer payType) {
        String convertor = String.valueOf(PayTypeConstant.WX);
        if (Objects.equals(payType, PayTypeConstant.WX)) {
            convertor = String.valueOf(payType);
        } else if (Objects.equals(payType, PayTypeConstant.ALIPAY)) {
            convertor = "0";
        } else if (Objects.equals(payType, PayTypeConstant.STRIPE)) {
            convertor = String.valueOf(payType);
        }
        return convertor;
    }


}
