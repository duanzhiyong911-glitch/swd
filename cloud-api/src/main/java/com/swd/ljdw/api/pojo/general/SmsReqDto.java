package com.swd.ljdw.api.pojo.general;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SmsReqDto {

    @ApiModelProperty("uuid，雪花id")
    private String uuid;

    @ApiModelProperty("手机号码")
    private String phoneNumbers;

    @ApiModelProperty("短信签名")
    private String signName;

    @ApiModelProperty("短信模板")
    private String templateCode;

    @ApiModelProperty("模板参数")
    private String templateParams;

}
