package com.swd.ljdw.device.entity.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 录音状态返参
 * @Author ZCone
 * @Since 2023/2/14 14:20
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "录音状态返参")
public class VoiceStatusVo {

    @ApiModelProperty("录音状态：0.关闭 1.智能录音开启 2.自动录音开启 3.手动录音中 4.录音请求中")
    private Integer voiceStatus;

}
