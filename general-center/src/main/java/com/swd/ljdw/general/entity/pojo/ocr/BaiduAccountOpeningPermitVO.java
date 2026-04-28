package com.swd.ljdw.general.entity.pojo.ocr;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ch
 * @since 2023年7月21日
 * 开户许可识别VO
 */
@Data
public class BaiduAccountOpeningPermitVO {
    /**
     * 提现账户名
     */
    @ApiModelProperty(value = "提现账户名")
    private String withdrawalAccountName;
    /**
     * 开户行
     */
    @ApiModelProperty(value = "开户行")
    private String bankName;
    /**
     * 收款账号
     */
    @ApiModelProperty(value = "收款账号")
    private String receivingAccount;

    /**
     * 开户名
     */
    @ApiModelProperty(value = "开户名")
    private String accountName;
}
