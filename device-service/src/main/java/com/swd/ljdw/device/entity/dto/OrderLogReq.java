package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 指令查询
 * @author: saiuna
 * @Date: 2020/10/15  11:50
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("指令日志列表请求实体")
public class OrderLogReq extends BaseReq {

    /** 发送类型（0在线指令；1离线指令） */
    @ApiModelProperty(value = "发送类型，0表示在线指令，1表示离线指令")
    private Integer sendType;

    /** 指令状态列表，0表示发送失败，1表示已失效，2表示已下发，3表示执行成功，4表示执行失败，5表示已发送无应答 */
    @ApiModelProperty(value = "指令状态列表，0表示发送失败，1表示已失效，2表示已下发，3表示执行成功，4表示执行失败，5表示已发送无应答")
    private List<Integer> stateList;

    /** 指令类型列表，0表示查询指令，1表示设置指令，2表示控制指令 */
    @ApiModelProperty(value = "指令类型列表，0表示查询指令，1表示设置指令，2表示控制指令")
    private List<Integer> orderTypeList;

    /** 车辆ID */
    @ApiModelProperty(value = "车辆ID")
    private Long carId;

    /** 查询关键字 */
    @ApiModelProperty(value = "查询关键字")
    private String search;

    /**
     地图类型：默认百度
     */
    @ApiModelProperty(value = "地图类型，默认为百度地图")
    private Integer mapType;

    @ApiModelProperty(value = "语言")
    private String lang;
}
