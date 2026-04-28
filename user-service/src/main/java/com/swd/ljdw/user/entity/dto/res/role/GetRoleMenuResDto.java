package com.swd.ljdw.user.entity.dto.res.role;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/2/27
 */
@Data
@ApiModel("角色功能权限响应实体")
public class GetRoleMenuResDto{
    @ApiModelProperty("实体id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long menuId;
    @ApiModelProperty("父级id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;
    @ApiModelProperty("名称")
    private String name;
    @ApiModelProperty("类型")
    private Integer type;
    @ApiModelProperty("排序")
    private Integer sort;
    @ApiModelProperty("翻译码")
    private Integer trans;
}
