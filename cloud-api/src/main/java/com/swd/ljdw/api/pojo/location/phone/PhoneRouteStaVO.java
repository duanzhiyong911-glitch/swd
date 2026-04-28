package com.swd.ljdw.api.pojo.location.phone;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 行程统计
 *
 * @author icxx
 * @version 1.4.0
 * @since 2023 -06-16 14:03:05
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PhoneRouteStaVO {

    @ApiModelProperty(value = "设备id")
    private Long deviceId;

    @ApiModelProperty(value = "应用场景类型，1：手机、2：人员/宠物、3：牛羊、4：车载有线、5：车载无线")
    private Integer sceneType;

    @ApiModelProperty(value = "开始时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String startTime;

    @ApiModelProperty(value = "结束时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String endTime;

    @ApiModelProperty(value = "里程(米)")
    private Integer mileage;

    @ApiModelProperty(value = "步数")
    private Integer stepNumber;

    @ApiModelProperty(value = "星期")
    private Integer week;

    @ApiModelProperty(value = "路线")
    private List<PhoneRouteVO> routes;

}
