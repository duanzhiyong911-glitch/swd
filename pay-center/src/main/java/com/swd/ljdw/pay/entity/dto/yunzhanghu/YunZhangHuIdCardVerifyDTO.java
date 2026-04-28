package com.swd.ljdw.pay.entity.dto.yunzhanghu;

import lombok.Data;

@Data
public class YunZhangHuIdCardVerifyDTO {
    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 姓名
     */
    private String realName;
}
