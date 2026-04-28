package com.swd.ljdw.device.entity.pojo.monitor;

import com.swd.ljdw.api.pojo.device.MachineChannelVo;
import com.swd.ljdw.commons.pojo.CustomFieldInfo;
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
@ApiModel("定位监控-车辆信息-车辆")
public class MonitorCarsVo implements Comparable<MonitorCarsVo> {

    @ApiModelProperty("车辆id")
    private Long carId;
    @ApiModelProperty("组织id")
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
    private MonitorStatusVo carStatus;
    @ApiModelProperty("激活状态：1.已激活 0.未激活")
    private Integer active;
    @ApiModelProperty("设备类型：1.普通设备，2.视频设备")
    private Integer deviceType;
    @ApiModelProperty("设备类型归属")
    private Integer machineTypeAscription;
    @ApiModelProperty("车牌号")
    private String carNO;
    @ApiModelProperty("通道信息")
    private List<MachineChannelVo> channels;
    @ApiModelProperty("流量使用情况")
    private Integer dataStatus;
    @ApiModelProperty("已使用流量大小")
    private String usedDataSize;
    @ApiModelProperty("总流量大小")
    private String totalDataSize;
    @ApiModelProperty("设备版本")
    private Integer packVersion;
    @ApiModelProperty("自定义配置字段信息")
    private List<CustomFieldInfo> customInfoList;
    @ApiModelProperty("sim卡号")
    private String simNO;
    @ApiModelProperty("iccid")
    private String iccid;

    @ApiModelProperty("激活时间")
    private String activeTime;

    @ApiModelProperty(value = "用户到期时间")
    private String customExpireTime;

    @ApiModelProperty("设备详情的车辆信息图片")
    private String url;


    @Override
    public int compareTo(MonitorCarsVo carsVo) {
        MonitorStatusVo object = this.getCarStatus();
        MonitorStatusVo param = carsVo.getCarStatus();
        if (object != null && param != null) {
            if (object.getOnline() == 1 && param.getOnline() == 1) {
                return object.getSpeed().compareTo(param.getSpeed());
            } else {
                return object.getOnline().compareTo(param.getOnline());
            }
        } else if (object != null) {
            return 1;
        } else if (param == null) {
            return 0;
        }
        return -1;
    }
}
