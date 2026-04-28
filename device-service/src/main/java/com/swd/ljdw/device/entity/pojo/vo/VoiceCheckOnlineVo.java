package com.swd.ljdw.device.entity.pojo.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/5/11 16:57
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VoiceCheckOnlineVo {

    @ApiModelProperty("检查设备是否在线")
    private Boolean online;

}
