package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/4/8
 */
@Data
@ApiModel("删除升级批次接口请求实体")
public class DeleteCarUpgradeBatchReqDto {
    @ApiModelProperty("批次id")
    private Long batchId;
}
