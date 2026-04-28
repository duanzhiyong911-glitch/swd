package com.swd.ljdw.alarm.entity.dto.res;

import com.swd.ljdw.api.pojo.device.RemoteMonitorCarsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("定位监控-车辆信息-分组")
public class MonitorGroupVo {

    @ApiModelProperty("车辆分组id")
    private Long carGroupId;

    @ApiModelProperty("车辆信息列表")
    private List<RemoteMonitorCarsVo> cars;

    public MonitorGroupVo(Long carGroupId) {
        this.carGroupId = carGroupId;
    }

}
