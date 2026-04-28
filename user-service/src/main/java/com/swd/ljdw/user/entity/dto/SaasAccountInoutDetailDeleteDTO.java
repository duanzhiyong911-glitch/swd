package com.swd.ljdw.user.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "账户收入明细表删除入参")
public class SaasAccountInoutDetailDeleteDTO {

    @ApiModelProperty(value = "主键，收支明细id")
    private Long id;

}