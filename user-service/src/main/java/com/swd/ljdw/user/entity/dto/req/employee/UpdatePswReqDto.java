package com.swd.ljdw.user.entity.dto.req.employee;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/2/22
 */
@Data
@ApiModel("更新成员密码请求实体")
public class UpdatePswReqDto {
    @ApiModelProperty("成员id")
    private Long employeeId;
    @ApiModelProperty(value = "新密码, MD5编码后的", required = true)
    private String password;
}
