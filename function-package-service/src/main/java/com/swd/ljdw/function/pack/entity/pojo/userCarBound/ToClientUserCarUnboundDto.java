package com.swd.ljdw.function.pack.entity.pojo.userCarBound;

import com.swd.ljdw.function.pack.entity.pojo.user.ToClientSmsDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端用户解绑设备
 * @Author ZCone
 * @Since 2023/1/18 11:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientUserCarUnboundDto extends ToClientSmsDto {

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "验证码")
    private String verificationCode;

    @ApiModelProperty(value = "邮箱")
    private String email;

}
