package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2024/3/12
 */
@Data
@Builder
@ApiModel("无效导入设备信息")
@NoArgsConstructor
@AllArgsConstructor
public class InvalidImportInfoResDto {
    @ApiModelProperty("imei")
    private String imei;
    @ApiModelProperty("错误码")
    private Integer code;
    @ApiModelProperty("错误原因")
    private String msg;
}
