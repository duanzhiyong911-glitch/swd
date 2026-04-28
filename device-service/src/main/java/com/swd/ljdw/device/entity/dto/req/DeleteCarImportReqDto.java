package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/4/9
 */
@Data
@ApiModel("删除导入批次中的某台设备请求实体")
public class DeleteCarImportReqDto {
    @ApiModelProperty("批次id")
    private Long batchId;
    @ApiModelProperty("设备imei")
    private String imei;
}
