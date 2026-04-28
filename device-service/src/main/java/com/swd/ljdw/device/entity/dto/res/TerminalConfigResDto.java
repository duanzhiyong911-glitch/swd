package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2024/11/4
 */
@Data
@ApiModel("终端配置响应实体")
@NoArgsConstructor
@AllArgsConstructor
public class TerminalConfigResDto {
    @ApiModelProperty(value = "自定义开关信号线类型, 不同线路:LINE1、LINE2、LINE3, 线路对应状态:DOOR为车门状态,AC为空调状态。", required = true, example = "LINE1:DOOR,LINE2:AC")
    private String consumeSwitchSignal;
}
