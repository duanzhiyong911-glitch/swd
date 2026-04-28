package com.swd.ljdw.user.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Jaffer
 */
@Data
public class ServiceProviderInfoVo {
    @ApiModelProperty("服务商名称")
    private String name;
    @ApiModelProperty("联系人")
    private String linkMan;
    @ApiModelProperty("联系地址")
    private String address;
    @ApiModelProperty("邮箱")
    private String email;
    @ApiModelProperty("联系电话")
    private String phone;
}
