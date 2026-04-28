package com.swd.ljdw.user.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "账户信息表修改入参")
public class SaasAccountInfoUpdateDTO {

    @ApiModelProperty(value = "账户id")
    private Long id;

    @ApiModelProperty(value = "账户名称")
    private String accountName;

    @ApiModelProperty(value = "是否可用状态：1.可用 0.不可用")
    private Integer status;

}