package com.swd.ljdw.user.service.withdraw;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.base.core.util.ApplicationContextUtils;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.pojo.profit.WithdrawalsDetailDTO;
import com.swd.ljdw.user.entity.pojo.withdraw.YunZhangHuOrderPayDTO;
import com.swd.ljdw.user.entity.pojo.withdraw.YunZhangHuWithdrawResponseVO;
import com.swd.ljdw.user.entity.pojo.withdraw.YzhResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;


/**
 * @author ch
 * @since 2023年7月31日
 * 支付宝提现策略实现
 */
@Slf4j
@Service
public class AlipayWithdrawalStrategyImpl extends WithdrawalCommonServiceImpl implements WithdrawalStrategy {
    @Autowired
    private YunZhangHuWithdrawImpl yunZhangHuWithdrawImpl;

//    private final String BUS_TRADE_NO_PREFIX = "YZH";

    @Override
    public JsonResult withdraw(WithdrawalsDetailDTO withDetDTO) {
        log.info("[支付宝]提现入参：{}", JSONObject.toJSONString(withDetDTO));
        // 前置校验
        preCheck(withDetDTO);

        try {
            getLock(withDetDTO.getServiceProviderId());
            // 条件校验
            conditionalCheck(withDetDTO);

            String busTradeNo = snowflakeId().toString();
            // 收支明细保存：一个是提现冻结，另外一个是手续费冻结（client_account_inout_detail）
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
            YzhResponse<YunZhangHuWithdrawResponseVO> yzhResponse = yunZhangHuWithdrawImpl.alipayCashWithdrawal(yunZhangHuOrderPayDTO);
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

        return JsonResponseUtil.succ("支付宝提现成功");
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
        // 校验每笔最少提现100元，每日和每月提现限额9.8万元
        amountLimitCheck(withDetDTO);
        // 金额计算校验，金额超出可用余额等
        calculateTheWithdrawalAmount(withDetDTO);
    }
}
