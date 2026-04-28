package com.swd.ljdw.user.entity.pojo.withdraw;

import lombok.Data;

/**
 * @author ch
 * @since 2023年7月31日
 * 云账户银行卡三要素校验DTO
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
