package com.swd.ljdw.device.entity.pojo.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Jaffer
 */
@Data
public class CarStatusCountVo {
    @ApiModelProperty("设备总数")
    private Integer allCount;
    @ApiModelProperty("在线")
    private Integer onlineCount;
    @ApiModelProperty("离线")
    private Integer offlineCount;
    @ApiModelProperty("未激活")
    private Integer notActiveCount;

}
