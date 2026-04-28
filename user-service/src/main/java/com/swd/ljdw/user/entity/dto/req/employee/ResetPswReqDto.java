package com.swd.ljdw.user.entity.dto.req.employee;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/2/22
 */
@Data
@ApiModel("重置成员密码请求实体")
public class ResetPswReqDto {
    @ApiModelProperty("成员id")
    private Long employeeId;
}
