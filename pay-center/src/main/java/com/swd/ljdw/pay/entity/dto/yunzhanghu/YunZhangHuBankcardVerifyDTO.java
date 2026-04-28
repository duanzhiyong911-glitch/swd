package com.swd.ljdw.pay.entity.dto.yunzhanghu;

import lombok.Data;

/**
 * @author ch
 * @since 2023年7月25日
 *
 */
@Data
public class YunZhangHuBankcardVerifyDTO {
    /**
     * 银行卡号
     */
    private String cardNo;

    /**
     * 身份证号码
     */
    private String idCard;

    /**
     * 姓名
     */
    private String realName;
}
