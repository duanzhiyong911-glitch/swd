package com.swd.ljdw.user.entity.dto.req.enterprise;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Data
@ApiModel("转移下级请求实体")
public class TransferReqDto {
    @ApiModelProperty("新的父级企业id")
    private Long newParentId;
    @ApiModelProperty("需要转移的企业id")
    private Long entId;
}
