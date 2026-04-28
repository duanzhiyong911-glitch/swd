package com.swd.ljdw.general.entity.api.hagao;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 哈高入参
 * @Author ZCone
 * @Since 2022/5/20 17:28
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class HaGaoCarAreaDto {

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "车型宽度（单位：mm）")
    private Integer width;

    @ApiModelProperty(value = "清洁面积换算系数")
    private Double scale;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "创建时间")
    private String createTime;

    @ApiModelProperty(value = "更新时间")
    private String updateTime;

}
