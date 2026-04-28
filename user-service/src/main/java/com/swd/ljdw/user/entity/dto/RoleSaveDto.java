package com.swd.ljdw.user.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zcone
 */
@ApiModel(description = "新增角色入参")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleSaveDto {

    @ApiModelProperty(value = "角色名称", required = true)
    private String roleName;

    @ApiModelProperty(value = "数据权限：1.组织内 2.仅部门数据 3.部门以下 4.仅本人操作数据", required = true)
    private Integer dataPerm;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "pc端菜单id列表")
    private List<Long> pcMenuIds;

    @ApiModelProperty(value = "app端菜单id列表")
    private List<Long> appMenuIds;

}
