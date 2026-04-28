package com.swd.ljdw.api.pojo.device;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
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
public class RemoteMonitorGroupVo {

    @ApiModelProperty("车辆分组id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carGroupId;

    @ApiModelProperty("车辆分组名称")
    private String carGroupName;

    @ApiModelProperty("车辆信息列表")
    private List<RemoteMonitorCarsVo> monitorCarsVoList;

}
