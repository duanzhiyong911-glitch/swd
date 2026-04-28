package com.swd.ljdw.user.entity.pojo.withdraw;

import lombok.Data;

/**
 * @author ch
 * @since 2023年7月27日
 * 查询电子回单
 */
@Data
public class YunZhangHuEleReceiptFileDTO {
    /**
     * 平台企业订单号
     */
    private String orderId;
    /**
     * 综合服务平台流水号
     */
    private String ref;

    /**
     * 业务订单号
     */
    private String busTradeNo;
}
