package com.swd.ljdw.user.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@ApiModel(description = "删除菜单入参")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuDelDto {

    @ApiModelProperty(value = "菜单id", required = true)
    private Long menuId;

}
