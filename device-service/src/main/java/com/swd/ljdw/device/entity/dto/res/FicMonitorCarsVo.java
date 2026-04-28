package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("监管员-定位监控-车辆信息-车辆")
public class FicMonitorCarsVo implements Comparable<FicMonitorCarsVo> {

    @ApiModelProperty("车辆id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;
    @ApiModelProperty("用户id")
    private Long entId;
    @ApiModelProperty("imei号")
    private String imei;
    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("设备类型")
    private Integer machineType;
    @ApiModelProperty("车辆图标")
    private Integer carType;
    @ApiModelProperty("车辆到期状态：0.正常 1.已过期 2.缓冲期 3.即将到期")
    private Integer serviceState;
    @ApiModelProperty("车辆到期天数")
    private Integer expireDay;
    @ApiModelProperty("车辆状态")
    private FicMonitorStatusVo carStatus;
    @ApiModelProperty("激活状态：1.已激活 0.未激活")
    private Integer active;
    @ApiModelProperty("设备类型：1.普通设备，2.视频设备")
    private Integer deviceType;

    @Override
    public int compareTo(FicMonitorCarsVo carsVo) {
        FicMonitorStatusVo object = this.getCarStatus();
        FicMonitorStatusVo param = carsVo.getCarStatus();
        // 如果 monitorStatusVo 都不为空
        if (object != null && param != null) {
            // 如果两者都在线，按速度降序排序
            if (object.getOnline() == 1 && param.getOnline() == 1) {
                return param.getSpeed().compareTo(object.getSpeed());
            }
            // 将在线的对象排在前面
            if (object.getOnline() == 1) return -1;
            if (param.getOnline() == 1) return 1;
            // 如果都不在线，按其它字段排序
            return 0;
        }
        // 如果当前对象的 monitorStatusVo 不为空，排在前面
        if (object != null) return -1;
        // 如果 param 的 monitorStatusVo 不为空，排在前面
        if (param != null) return 1;
        // 如果两者都为空，则视为相等
        return 0;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FicMonitorCarsVo that = (FicMonitorCarsVo) o;
        return Objects.equals(carId, that.carId) && Objects.equals(imei, that.imei);
    }

    @Override
    public int hashCode() {
        return Objects.hash(carId, imei);
    }
}
