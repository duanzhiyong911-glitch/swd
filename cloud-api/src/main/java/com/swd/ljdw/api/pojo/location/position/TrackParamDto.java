package com.swd.ljdw.api.pojo.location.position;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 回放轨迹入参实体
 *
 * @author icxx
 * @version 1.0
 * @since 2023 -06-30 21:01:52
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TrackParamDto {

    @ApiModelProperty(value = "设备id")
    private Long deviceId;

    @ApiModelProperty(value = "应用场景类型，1：手机、2：人员/宠物、3：牛羊、4：车载有线、5：车载无线")
    private Integer sceneType;

    /**
     * The Start time.
     */
    @ApiModelProperty(value = "开始时间")
    private String startTime;

    /**
     * The End time.
     */
    @ApiModelProperty(value = "结束时间")
    private String endTime;

    /**
     * The Map type.
     */
    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

    /**
     * The Filter.
     */
    @ApiModelProperty(value = "是否过滤")
    private Boolean filter;

    /**
     * The Interval.
     */
    @ApiModelProperty(value = "时间间隔")
    private Long interval;

    /**
     * The Point type.
     */
    @ApiModelProperty(value = "0: 卫星定位 (默认)1：卫星定位 + LBS2：卫星定位 + LBS + WIFI")
    private Integer pointType;

    /**
     * The Point types.
     */
    @ApiModelProperty(value = "定位类型（多选）：1.GPS定位 2.北斗定位 3.基站定位 4.WIFI定位")
    private List<Integer> pointTypes;

    /**
     * The Threshold.
     */
    @ApiModelProperty(value = "油量变化阈值")
    private String threshold;
    @ApiModelProperty(value = "imei号")
    private String imei;
    @ApiModelProperty(value = "设备类型")
    private Integer machineType;

    /**
     * 是否保留停留点
     */
    private Boolean containStopPoint;
}
