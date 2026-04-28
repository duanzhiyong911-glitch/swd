package com.swd.ljdw.user.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@ApiModel(description = "删除角色入参")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleDelDto {

    @ApiModelProperty(value = "角色id", required = true)
    private Long roleId;

}
