package com.swd.ljdw.general.entity.pojo.ocr;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ch
 * @since 2023年7月21日
 * 银行卡识别VO
 */
@Data
public class BaiduBankcardVO {
    @ApiModelProperty(value = "收款账户")
    private String bankCardNumber;
    @ApiModelProperty(value = "银行名称")
    private String bankName;
    @ApiModelProperty(value = "银行卡类型，0：不能识别; 1：借记卡; 2：贷记卡（原信用卡大部分为贷记卡）; 3：准贷记卡; 4：预付费卡")
    private String bankCardType;
    @ApiModelProperty(value = "持卡人姓名")
    private String holderName;
    @ApiModelProperty(value = "有效期")
    private String validDate;
}
