package com.swd.ljdw.function.pack.entity.pojo.pay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName PayCenterResult
 * @Author wuyz
 * @Date 2022/11/19 16:48
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PayCenterResult {

    private Integer code;

    private DataBean data;

    private String html;

    @Data
    public static class DataBean {

        private String qrUrl;
        private String outTradeNo;
        private String amount;
        private String appId;
        private Date createTime;
        private String describe;
        private String income;
        private String payType;
        private String platformId;

        /**
         * 状态: 1下单中，2下单成功，3下单失败，4等待支付，5支付成功，6支付失败
         */
        private String status;
        private String prepayId;
        /**
         * 商户单号
         */
        private String tradeNo;

        /**
         * 随机字符串
         */
        private String nonceStr;

        /**
         * 时间戳
         */
        private String timeStamp;

        /**
         * 签名
         */
        private String sign;

        /**
         * 商户号
         */
        private String partnerId;

        private String packageStr;
    }
}
