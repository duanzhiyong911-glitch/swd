package com.swd.ljdw.api.pojo.general;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author xJh
 * @date 2025/11/18
 * 跨服务，里程统计点位实体
 **/
@Data
public class PositionDistance {

    @ApiModelProperty(value = "定位时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String pointDt;
    /** 定位方式 */
    @ApiModelProperty(value = "定位方式")
    private Integer pointType;

    /** 经度 */
    @ApiModelProperty(value = "经度")
    private Double lon;

    /** 纬度 */
    @ApiModelProperty(value = "纬度")
    private Double lat;

    /** 速度 */
    @ApiModelProperty(value = "速度")
    private Integer speed;

    /** 停止时间 */
    @ApiModelProperty(value = "停止时间")
    private Integer stopTime;
    /** 里程 */
    @ApiModelProperty(value = "里程")
    private Integer signalMile;

    private Boolean attachFlag;
}
