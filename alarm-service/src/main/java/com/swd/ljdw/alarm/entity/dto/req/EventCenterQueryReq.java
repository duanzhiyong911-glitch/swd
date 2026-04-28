package com.swd.ljdw.alarm.entity.dto.req;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author lrk
 * @date 2025/03/14
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EventCenterQueryReq extends CommonBaseReq {

    @ApiModelProperty(value = "车辆ID")
    private Long carId;

    @ApiModelProperty(value = "事件类型")
    private List<Integer> alarmTypes;

    @ApiModelProperty(value = "风险等级")
    private List<Integer> riskLevels;

    @ApiModelProperty(value = "事件状态")
    private List<Integer> handleStatusList;

    @ApiModelProperty(value = "事件ID")
    private String alarmId;

    @ApiModelProperty(value = "包含下级")
    private Boolean includeSub;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

    @ApiModelProperty(value = "归属客户")
    private Long targetUserId;

}
