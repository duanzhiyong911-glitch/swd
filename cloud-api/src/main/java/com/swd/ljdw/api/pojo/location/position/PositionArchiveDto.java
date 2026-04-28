package com.swd.ljdw.api.pojo.location.position;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Objects;

/**
 *  轨迹计算-归档
 *
 * @author saiuna
 * @date 2021-01-11 11:08:09
 */
@Data
public class PositionArchiveDto implements Serializable {

    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "imei")
    private String imei;
    @ApiModelProperty(value = "carId")
    private Long carId;
    /**
     * 停止次数
     */
    @ApiModelProperty(value = "停止次数")
    private Integer stops;
    /**
     * 超速次数
     */
    @ApiModelProperty(value = "超速次数")
    private Integer speeds;
    /**
     * 日里程
     */
    @ApiModelProperty(value = "日里程")
    private Integer mileages;
    /**
     * 时区
     */
    @ApiModelProperty(value = "时区")
    private Integer timeZone;
    /**
     * 时间
     */
    @ApiModelProperty(value = "时间")
    private String createTime;


}
