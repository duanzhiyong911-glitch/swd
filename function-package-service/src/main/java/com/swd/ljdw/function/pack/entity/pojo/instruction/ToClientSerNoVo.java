package com.swd.ljdw.function.pack.entity.pojo.instruction;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-指令
 * @Author ZCone
 * @Since 2022/11/19 17:28
 */
@ApiModel(description="指令返参")
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientSerNoVo {

    @ApiModelProperty(value = "序列号UUID")
    private String serNO;

    @ApiModelProperty(value = "设备是否在线：1.在线 0.离线")
    private Boolean online;
}
