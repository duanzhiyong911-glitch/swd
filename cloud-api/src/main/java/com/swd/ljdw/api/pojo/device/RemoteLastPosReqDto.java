package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteLastPosReqDto {

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "静止时长")
    private String stopDt;

    @ApiModelProperty(value = "速度")
    private Integer speed;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "imei列表")
    private List<String> imeiList;

}
