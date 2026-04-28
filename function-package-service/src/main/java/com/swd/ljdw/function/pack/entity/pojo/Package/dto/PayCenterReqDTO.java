package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import lombok.Data;

@Data
public class PayCenterReqDTO {
    /**
     * 平台id
     */
    private String platformId;

    /**
     * 支付金额(支付中心以分为单位)
     */
    private String totalAmount;

    /**
     * 描述
     */
    private String describe;

    /**
     * 支付类型
     */
    private String payType;

    /**
     * 来源类型
     */
    private Integer originType;

    /**
     * 平台类型 (1.SIMCARD 2.LJDW 3.CLIENT)
     */
    private Integer platformType;
}
