package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author Jaffer
 * 获取设备分组状态请求实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteGetCarGroupReqDto {
    @ApiModelProperty(value = "目标用户编号（默认自身）")
    private Long targetEntId;
    @ApiModelProperty(value = "分组id")
    private Long groupId;
    @ApiModelProperty(value = "分组id集合")
    private List<Long> groupIds;
    @ApiModelProperty(value = "源类型0：原始经纬度； 1：百度经纬度（默认）； 2：谷歌经纬度（高德、腾讯、搜搜）")
    private Integer mapType;
    @ApiModelProperty(value = "1按设备名排序，默认按速度排序")
    private Integer orderType;
    @ApiModelProperty(value = "false不需要车辆及状态信息，默认true")
    private Boolean statusFlag;
    @ApiModelProperty(value = "查询指定的车辆, 会在原基础上额外补充该车辆")
    private Long carId;
    @ApiModelProperty(value = "对象ID")
    private Long objectId;
    @ApiModelProperty(value = "对象类型 1：组织 2：部门 3：个人")
    private Integer objectType;
    @ApiModelProperty(value = "是否展示含下级的所有车辆信息")
    private Boolean subFlag;
}
