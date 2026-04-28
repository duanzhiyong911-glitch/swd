package com.swd.ljdw.alarm.entity.dto.req;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("事件统计查询参数")
public class EventStatQueryDto extends CommonBaseReq {

    @ApiModelProperty("开始时间")
    private String startTime;

    @ApiModelProperty("结束时间")
    private String endTime;

    @ApiModelProperty(value = "事件类型")
    private List<Integer> alarmTypes;

    @ApiModelProperty(value = "是否包含下级")
    private Boolean includeSub;

} 