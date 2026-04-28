package com.swd.ljdw.general.entity.pojo.ocr;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ch
 * @since 2023年7月21日
 * 银行卡识别VO
 */
@Data
public class BaiduBusinessLicenseVO {

    /**
     * 企业名称
     */
    @ApiModelProperty(value = "企业名称")
    private String businessName;
    /**
     * 统一社会信用代码
     */
    @ApiModelProperty(value = "统一社会信用代码")
    private String creditCode;
    /**
     * 法定代表人姓名
     */
    @ApiModelProperty(value = "法定代表人姓名")
    private String legalRepresentative;
}
