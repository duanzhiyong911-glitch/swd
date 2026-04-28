package com.swd.ljdw.function.pack.entity.pojo.position;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description C端APP-回放轨迹入参实体
 * @Author ldy
 * @Since 2022/11/15 15:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientPositionHistoryDto {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

    @ApiModelProperty(value = "是否过滤")
    private Boolean filter;

    @ApiModelProperty(value = "时间间隔")
    private Long interval;

    @ApiModelProperty(value = "0: 卫星定位 (默认)1：卫星定位 + LBS2：卫星定位 + LBS + WIFI")
    private Integer pointType;

    @ApiModelProperty(value = "定位类型（多选）：1.GPS定位 2.北斗定位 3.基站定位 4.WIFI定位")
    private List<Integer> pointTypes;

    @ApiModelProperty(value = "油量变化阈值")
    private String threshold;
}
