package com.swd.ljdw.function.pack.entity.pojo.message;

import com.swd.ljdw.commons.constant.MapConstant;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description C端APP-获取车辆未读告警 入参
 * @Author ldy
 * @Since 2022/11/24 19:01
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientCarAlarmReqDto {


    /** 可按设备号， IMEI, 查询 shit*/
    @ApiModelProperty(value = "可按设备号， IMEI, 查询 shit")
    private String search;

    /** 车辆编号*/
    @ApiModelProperty(value = "车辆编号")
    private Long carId;

    /**告警类型， 以逗号隔开*/
    @ApiModelProperty(value = "告警类型， 以逗号隔开")
    private String alarmTypes;

    /**地图类型  >> 默认百度*/
    @ApiModelProperty(value = "地图类型  >> 默认百度")
    private Integer mapType;

    /** 目标用户 */
    @ApiModelProperty(value = "目标用户")
    private Long targetUserId;


    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "语言")
    private String lang;


    public Integer getMapType() {
        if (mapType == null) {
            this.mapType = MapConstant.MAP_BAIDU;
        }
        return mapType;
    }
}
