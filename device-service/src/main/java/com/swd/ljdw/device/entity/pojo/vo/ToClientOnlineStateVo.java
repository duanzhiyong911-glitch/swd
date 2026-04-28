package com.swd.ljdw.device.entity.pojo.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/18 21:52
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientOnlineStateVo {

    @ApiModelProperty(value = "在线状态：1.在线 0.离线")
    private Integer onlineState;
}
