package com.swd.ljdw.user.entity.dto.req.enterprise;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Data
@ApiModel("启用-禁用企业组织")
public class EntSwitchDto {
    @ApiModelProperty(value = "企业id", required = true)
    private Long entId;
    @ApiModelProperty(value = "0 启用 1 禁用 ", required = true)
    private Integer entSwitch;
}
