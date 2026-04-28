package com.swd.ljdw.general.entity.pojo.media;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@ApiModel(value = "事件中心列表请求入参")
@Data
public class EventCenterReqDTO {

    @ApiModelProperty(value = "密钥", required = true)
    private String key;

    @ApiModelProperty(value = "事件类型")
    private String alarmType;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "页数，默认为1")
    private Integer pageNo = 1;

    @ApiModelProperty(value = "页数大小，默认为20")
    private Integer pageSize = 20;

}
