package com.swd.ljdw.api.pojo.location.statistics;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zcone
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RemoteStopDetailVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "开始停车时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String startTime;

    @ApiModelProperty(value = "结束停车时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String endTime;

    @ApiModelProperty(value = "停车时长")
    private Integer stopTime;

    @ApiModelProperty(value = "经度")
    private Double lon;

    @ApiModelProperty(value = "纬度")
    private Double lat;

    @ApiModelProperty(value = "校验的经度")
    private Double lonc;

    @ApiModelProperty(value = "校验的纬度")
    private Double latc;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty(value = "车牌号码")
    private String carNO;

    @ApiModelProperty(value = "拓展字段")
    private String exData;
}
