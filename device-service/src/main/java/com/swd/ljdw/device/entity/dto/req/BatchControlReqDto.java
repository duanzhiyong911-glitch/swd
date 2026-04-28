package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

/**
 * @author LSY
 * @since 2024/3/11
 */
@Data
@ApiModel("批量指令请求实体")
public class BatchControlReqDto {
    @ApiModelProperty(value = "指令内容，例如：\"SOUND,30,2#\"，对应VoiceMessage中的msg字段", example = "SOUND,30,2#")
    private String paramName;
    @ApiModelProperty(value = "imei列表")
    private Set<String> imeiList;
    @ApiModelProperty(value = "密码")
    private String password;
}
