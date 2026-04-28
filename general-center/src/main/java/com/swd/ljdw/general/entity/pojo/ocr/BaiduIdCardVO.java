package com.swd.ljdw.general.entity.pojo.ocr;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ch
 * @since 2023年7月21日
 * 身份证识别DTO
 */
@Data
public class BaiduIdCardVO {
    /**
     * 身份证号
     */
    @ApiModelProperty(value = "身份证号")
    private String idCardNumber;

    /**
     * normal-识别正常
     * reversed_side-身份证正反面颠倒
     * non_idcard-上传的图片中不包含身份证
     * blurred-身份证模糊
     * other_type_card-其他类型证照
     * over_exposure-身份证关键字段反光或过曝
     * over_dark-身份证欠曝（亮度过低）
     * unknown-未知状态
     */
    @ApiModelProperty(value = "识别状态：normal-识别正常,reversed_side-身份证正反面颠倒,non_idcard-上传的图片中不包含身份证," +
            "blurred-身份证模糊,other_type_card-其他类型证照,over_exposure-身份证关键字段反光或过曝," +
            "over_dark-身份证欠曝（亮度过低),unknown-未知状态")
    private String imageStatus;

    @ApiModelProperty(value = "姓名")
    private String name;

    @ApiModelProperty(value = "性别")
    private String sex;

    @ApiModelProperty(value = "住址")
    private String address;

    @ApiModelProperty(value = "签发机关")
    private String issuingAuthority;

    @ApiModelProperty(value = "签发日期（yyMMdd）")
    private String dateOfIssue;

    @ApiModelProperty(value = "失效日期（yyMMdd）")
    private String expiryDate;

}
