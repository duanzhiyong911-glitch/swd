package com.swd.ljdw.pay.entity.dto.yunzhanghu;

import lombok.Data;

/**
 * @author ch
 * @since 2023年7月25日
 * 用户签约VO
 */
@Data
public class YunZhangHuUserSignVO {
    /**
     * 平台企业ID
     */
    private String code;

    /**
     * 平台企业ID
     */
    private String requestId;

    /**
     * 描述
     */
    private String msg;
}
