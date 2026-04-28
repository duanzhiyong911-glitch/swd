package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("定位监控-车辆分组返参")
public class FicMonitorCarGroupVo {
    @ApiModelProperty("用户id")
    private Long entId;
    @ApiModelProperty("车辆总数")
    private Integer allCount;
    @ApiModelProperty("在线数量")
    private Integer onlineCount;
    @ApiModelProperty("离线数量")
    private Integer offlineCount;
    @ApiModelProperty("未激活数量")
    private Integer notActiveCount;

    public FicMonitorCarGroupVo(Long entId) {
        this.entId = entId;
    }
}
