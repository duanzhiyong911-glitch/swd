package com.swd.ljdw.api.pojo.location.phone;

import com.swd.ljdw.api.pojo.location.position.PositionDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 好友路线，含没有定位、移动、停留
 *
 * @author icxx
 * @version 1.4.0
 * @since 2023 -06-16 14:03:05
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PhoneRouteVO implements Serializable {

    @ApiModelProperty(value = "设备id")
    private Long deviceId;

    @ApiModelProperty(value = "应用场景类型，1：手机、2：人员/宠物、3：牛羊、4：车载有线、5：车载无线")
    private Integer sceneType;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "类型，1：没有定位，2：移动，3：停留")
    private Integer type;

    @ApiModelProperty(value = "开始经度")
    private Double startLon;

    @ApiModelProperty(value = "开始纬度")
    private Double startLat;

    @ApiModelProperty(value = "结束经度")
    private Double endLon;

    @ApiModelProperty(value = "结束纬度")
    private Double endLat;

    @ApiModelProperty(value = "开始经度(校正)")
    private Double startLonC;

    @ApiModelProperty(value = "开始纬度(校正)")
    private Double startLatC;

    @ApiModelProperty(value = "结束经度(校正)")
    private Double endLonC;

    @ApiModelProperty(value = "结束纬度(校正)")
    private Double endLatC;

    @ApiModelProperty(value = "持续时间(秒)")
    private Long duration;

    @ApiModelProperty(value = "里程")
    private Long mileage;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

    @ApiModelProperty(value = "位置信息",hidden = true)
    private List<PositionDto> positions;

}
