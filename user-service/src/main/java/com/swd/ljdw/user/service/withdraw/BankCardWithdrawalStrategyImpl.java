package com.swd.ljdw.user.service.withdraw;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.base.core.util.ApplicationContextUtils;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.pojo.profit.WithdrawalsDetailDTO;
import com.swd.ljdw.user.entity.pojo.withdraw.YunZhangHuBankcardVerifyDTO;
import com.swd.ljdw.user.entity.pojo.withdraw.YunZhangHuOrderPayDTO;
import com.swd.ljdw.user.entity.pojo.withdraw.YunZhangHuWithdrawResponseVO;
import com.swd.ljdw.user.entity.pojo.withdraw.YzhResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Objects;


/**
 * @author ch
 * @since 2023年7月31日
 * 银行卡提现
 */
@Slf4j
@Service
public class BankCardWithdrawalStrategyImpl extends WithdrawalCommonServiceImpl implements WithdrawalStrategy {

    @Value("${yzh.enableBankCardThreeEleVerify}")
    private Boolean enableBankCardThreeEleVerify;
    @Autowired
    private YunZhangHuWithdrawImpl yunZhangHuWithdrawImpl;


//    private final String BUS_TRADE_NO_PREFIX = "YZH";

    @Override
    public JsonResult withdraw(WithdrawalsDetailDTO withDetDTO) {
        log.info("[银行卡]提现入参：{}", JSONObject.toJSONString(withDetDTO));
        preCheck(withDetDTO);

        try {
            getLock(withDetDTO.getServiceProviderId());
            // 条件校验
            conditionalCheck(withDetDTO);


            String busTradeNo = snowflakeId().toString();
            // 生成提现明细（client_withdrawals_detail），收支明细（client_account_inout_detail）
            WithdrawalCommonServiceImpl bean = ApplicationContextUtils.getBean("withdrawalCommonServiceImpl", WithdrawalCommonServiceImpl.class);
            bean.recordDataPersistence(withDetDTO, busTradeNo);

            // 调用支付 中心接口
            YunZhangHuOrderPayDTO yunZhangHuOrderPayDTO = new YunZhangHuOrderPayDTO();
            yunZhangHuOrderPayDTO.setBusTradeNo(busTradeNo);
            yunZhangHuOrderPayDTO.setPay(String.valueOf(withDetDTO.getReceivedAmount()));
            yunZhangHuOrderPayDTO.setIdCard(withDetDTO.getIdCardNumber());
            yunZhangHuOrderPayDTO.setCardNo(withDetDTO.getReceivingAccount());
            yunZhangHuOrderPayDTO.setRealName(withDetDTO.getReceiver());
            yunZhangHuOrderPayDTO.setPhoneNo(withDetDTO.getPhone());
            yunZhangHuOrderPayDTO.setPayRemark(withDetDTO.getRemark());
            YzhResponse<YunZhangHuWithdrawResponseVO> yzhResponse = yunZhangHuWithdrawImpl.bankCardWithdrawal(yunZhangHuOrderPayDTO);
            if (!Objects.isNull(yzhResponse)) {
                if (yzhResponse.isSuccess()) {
                    YunZhangHuWithdrawResponseVO withdrawResponseVO = yzhResponse.getData();
                    // 调用支付接口成功，支付订单数据
                    bean.updateWithdrawalDetailsInfo(busTradeNo, withdrawResponseVO);
                } else {
                    // 失败处理
                    yzhResponseFailHandle(withDetDTO, busTradeNo, yzhResponse.getMessage());
                }
            }
        } finally {
            unLock(withDetDTO.getServiceProviderId());
        }
        return JsonResponseUtil.succ("银行卡提现成功");
    }


    /**
     * 前置检查
     *
     * @param withDetDTO
     */
    public void preCheck(WithdrawalsDetailDTO withDetDTO) {
        // 校验验证码
        captchaCheck(withDetDTO.getUuid(), withDetDTO.getPhone(), withDetDTO.getVerificationCode());
        // 账户信息校验
        accountCheck(withDetDTO);
    }


    public void conditionalCheck(WithdrawalsDetailDTO withDetDTO) {
        // 银行卡三要素校验
        if (enableBankCardThreeEleVerify) {
            YunZhangHuBankcardVerifyDTO bankcardVerifyDTO = new YunZhangHuBankcardVerifyDTO();
            bankcardVerifyDTO.setCardNo(withDetDTO.getReceivingAccount());
            bankcardVerifyDTO.setRealName(withDetDTO.getReceiver());
            bankcardVerifyDTO.setIdCard(withDetDTO.getIdCardNumber());
            yunZhangHuWithdrawImpl.threeFactorCheck(bankcardVerifyDTO);
        }
        // 校验每笔最少提现100元，每日和每月提现限额9.8万元
        amountLimitCheck(withDetDTO);
        // 金额计算校验，金额超出可用余额等
        calculateTheWithdrawalAmount(withDetDTO);
    }


}
