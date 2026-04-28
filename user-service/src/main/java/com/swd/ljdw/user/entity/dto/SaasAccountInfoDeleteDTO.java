package com.swd.ljdw.user.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "账户信息表删除入参")
public class SaasAccountInfoDeleteDTO {

    @ApiModelProperty(value = "账户id")
    private Long id;

}