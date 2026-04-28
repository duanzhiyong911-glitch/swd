package com.swd.ljdw.api.pojo.location.phone;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 数据总览
 *
 * @author icxx
 * @version 1.4.0
 * @since 2023 -06-16 14:03:05
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PhoneDataOverviewVO {

    @ApiModelProperty(value = "设备id")
    private Long deviceId;

    @ApiModelProperty(value = "应用场景类型，1：手机、2：人员/宠物、3：牛羊、4：车载有线、5：车载无线")
    private Integer sceneType;

    @ApiModelProperty(value = "开始时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String startTime;

    @ApiModelProperty(value = "结束时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String endTime;

    @ApiModelProperty(value = "停留次数")
    private Integer stopCount;

    @ApiModelProperty(value = "停留持续时长(秒)")
    private Long stopDuration;

    @ApiModelProperty(value = "移动里程(米)")
    private Long mileage;

    @ApiModelProperty(value = "平均速度(km/h)")
    private Double averageSpeed;

}
