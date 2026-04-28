package com.swd.ljdw.user.entity.dto.req.role;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SaasRoleDTO {
    @ApiModelProperty("页号")
    private Integer pageNo;
    @ApiModelProperty("页大小")
    private Integer pageSize;
    private Integer rowIndex;
    private Integer rowCount;
}
