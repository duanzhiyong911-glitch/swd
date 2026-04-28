package com.swd.ljdw.user.entity.dto.req.employee;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/12/1
 */
@Data
@ApiModel("创建成员实体")
public class CreateReqDto {
    @ApiModelProperty("姓名")
    private String nickName;
    @ApiModelProperty("部门id")
    private Long deptId;
    @ApiModelProperty("角色id")
    private Long roleId;
    @ApiModelProperty("账号")
    private String userName;
    @ApiModelProperty("密码, MD5编码后的")
    private String password;
}
