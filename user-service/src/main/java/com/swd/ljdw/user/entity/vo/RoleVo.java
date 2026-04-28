package com.swd.ljdw.user.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zcone
 */
@ApiModel(description = "角色返参")
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RoleVo {

    @ApiModelProperty(value = "角色id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long roleId;

    @ApiModelProperty(value = "角色名称")
    private String roleName;

    @ApiModelProperty(value = "数据权限：1.组织内 2.仅部门数据 3.部门以下 4.仅本人操作数据")
    private Integer dataPerm;

    @ApiModelProperty(value = "状态：1.启用 2.禁用")
    private Integer status;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createTime;

    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String updateTime;

    @ApiModelProperty("角色类型(1:超管 2:普通管理员 3业务员 4成员)")
    private Integer type;

    @ApiModelProperty("角色分组")
    private Long groupId;

    @ApiModelProperty("角色名称翻译码")
    private Integer roleNameTranscode;
    @ApiModelProperty("描述翻译码")
    private Integer remarkTranscode;

}
