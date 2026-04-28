package com.swd.ljdw.function.pack.entity.pojo.phone.vo;

import com.swd.ljdw.function.pack.entity.pojo.car.ToClientTreeCar;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class DeviceTreeVo {
    /**
     * 好友设备列表
     */
    @ApiModelProperty(value = "好友设备列表")
    private List<ToClientTreeDeviceVo> friendList;
    /**
     * 设备列表
     */
    @ApiModelProperty(value = "设备列表")
    private List<ToClientTreeCar> deviceList;
    /**
     * 过期状态 true：生效; false：失效
     */
    @ApiModelProperty(value = "过期状态 0：生效; 1：失效")
    private Boolean expiredStatus;
}
