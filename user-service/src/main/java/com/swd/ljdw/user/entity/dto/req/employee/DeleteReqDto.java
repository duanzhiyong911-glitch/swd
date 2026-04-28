package com.swd.ljdw.user.entity.dto.req.employee;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/2/26
 */
@Data
@ApiModel("删除成员请求实体")
public class DeleteReqDto {
    @ApiModelProperty("成员id")
    private Long employeeId;
}
