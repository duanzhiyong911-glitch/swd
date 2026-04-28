package com.swd.ljdw.user.entity.pojo.profit;

import com.swd.ljdw.user.entity.pojo.user.ToClientSmsDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 实名认证表修改手机号入参
 * @Author Zhangqin
 * @Since 2023/7/26
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "实名认证表修改手机号入参")
public class RealNameAuthPhoneDTO extends ToClientSmsDto {

    @ApiModelProperty(value = "实名认证表主键id",required = true)
    private Long id;

    @ApiModelProperty(value = "新手机号对应的uuid")
    private String newUuid;

    @ApiModelProperty(value = "新手机号")
    private String newPhone;

    @ApiModelProperty(value = "验证码")
    private String verificationCode;

    @ApiModelProperty(value = "新手机号验证码")
    private String newVerificationCode;

}
