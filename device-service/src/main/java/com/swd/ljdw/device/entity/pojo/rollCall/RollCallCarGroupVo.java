package com.swd.ljdw.device.entity.pojo.rollCall;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("定位监控-车辆分组返参")
public class RollCallCarGroupVo {

    @ApiModelProperty("车辆分组id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carGroupId;
    @ApiModelProperty("部门id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
    @ApiModelProperty("分组名称")
    private String name;
    @ApiModelProperty("分组排序号")
    private Integer sort;
    @ApiModelProperty("分组下设备数量")
    private Integer allCount;

}
