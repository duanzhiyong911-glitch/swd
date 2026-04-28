package com.swd.ljdw.general.entity.pojo.ocr;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ch
 * @since 2023年7月21日
 * 增值发票识别识别VO
 */
@Data
public class BaiduVatInvoiceVO {

    /**
     * 发票名称
     */
    @ApiModelProperty(value = "发票名称")
    private String invoiceName;
    /**
     * 购买方名称
     */
    @ApiModelProperty(value = "购买方名称")
    private String purchaserName;
    /**
     * 购买方税号
     */
    @ApiModelProperty(value = "购买方税号")
    private String purchaserTaxNumber;
    /**
     * 销售方名称
     */
    @ApiModelProperty(value = "销售方名称")
    private String sellerName;
    /**
     * 销售方税号
     */
    @ApiModelProperty(value = "销售方税号")
    private String sellerTaxNumber;
    /**
     * 税率
     */
    @ApiModelProperty(value = "税率")
    private String taxRate;

    @ApiModelProperty(value = "金额")
    private String amountInFiguers;

}
