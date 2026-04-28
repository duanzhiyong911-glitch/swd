package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotNull;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/11/4
 */
@Data
@ApiModel("终端配置请求实体")
public class TerminalConfigReqDto {
    @ApiModelProperty(value = "车辆id", required = true)
    @NotNull(message = "carId must not be null")
    private Long carId;
    @ApiModelProperty(value = "自定义开关信号线类型, 不同线路:LINE1、LINE2、LINE3, 线路对应状态:DOOR为车门状态,AC为空调状态。", required = true, example = "LINE1:DOOR,LINE2:AC")
    private String consumeSwitchSignal;
}
