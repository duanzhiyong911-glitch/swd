package com.swd.ljdw.pay.entity.dto.yunzhanghu;

import lombok.Data;

/**
 * @author ch
 * @since 2023年7月25日
 * 用户签约dto
 */
@Data
public class YunZhangHuUserSignDTO {
    /**
     * 姓名
     */
    private String realName;

    /**
     * 证件号码
     */
    private String idCard;
}
