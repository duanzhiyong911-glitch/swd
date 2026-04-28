package com.swd.ljdw.device.entity.pojo.monitor;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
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
public class MonitorCarGroupVo {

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
    @ApiModelProperty("车辆总数")
    private Integer allCount;
    @ApiModelProperty("在线数量")
    private Integer onlineCount;
    @ApiModelProperty("离线数量")
    private Integer offlineCount;
    @ApiModelProperty("未激活数量")
    private Integer notActiveCount;

    public MonitorCarGroupVo(Long carGroupId, Long entId, String name) {
        this.carGroupId = carGroupId;
        this.entId = entId;
        this.name = name;
    }

    public MonitorCarGroupVo(Long carGroupId, Long entId, String name, Integer allCount) {
        this.carGroupId = carGroupId;
        this.entId = entId;
        this.name = name;
        this.allCount = allCount;
    }
}
