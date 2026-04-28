package com.swd.ljdw.function.pack.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zcone
 */
@ApiModel(description = "角色")
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_role")
public class Role {

    @ApiModelProperty(value = "角色id")
    @TableId(value = "role_id", type = IdType.ASSIGN_ID)
    private Long roleId;

    @ApiModelProperty(value = "角色名称")
    @TableField(value = "role_name")
    private String roleName;

    @ApiModelProperty(value = "角色标识符：agent表示经销商，serviceProvider表示服务商")
    @TableField(value = "role_perm")
    private String rolePerm;

    @ApiModelProperty(value = "数据权限：1.组织内 2.仅部门数据 3.部门以下 4.仅本人操作数据")
    @TableField(value = "data_perm")
    private Integer dataPerm;

    @ApiModelProperty(value = "状态：1.启用 2.禁用")
    @TableField(value = "status")
    private Integer status;

    @ApiModelProperty(value = "备注")
    @TableField(value = "remark")
    private String remark;

    @ApiModelProperty(value = "逻辑删除：1.是 0.否")
    @TableField(value = "deleted")
    private Integer deleted;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "create_time")
    private Date createTime;

    @ApiModelProperty(value = "创建人id")
    @TableField(value = "create_user")
    private Long createUser;

    @ApiModelProperty(value = "更新时间")
    @TableField(value = "update_time")
    private Date updateTime;

    @ApiModelProperty(value = "更新人id")
    @TableField(value = "update_user")
    private Long updateUser;

}
