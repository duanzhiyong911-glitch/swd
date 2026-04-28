package com.swd.ljdw.function.pack.entity.pojo.maintenance;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;


/**
 * 运维-设备详情
 *
 * @author : icxx
 * @version 1.0
 * @since 2023 -10-13
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class MaintainDeviceDetailReqDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;


    /**
     * imei号
     */
    @ApiModelProperty(value = "imei号")
    private String imei;

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "服务商id列表,前端传一个，后端查下级")
    private List<Long> serviceProviderIdList;

    /**
     * 手机号
     */
    @ApiModelProperty(value = "手机号")
    private String phone;

    /**
     * 手机号
     */
    @ApiModelProperty(value = "类型，0：导入时间，1：绑定时间")
    private Integer type;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间")
    private String startTime;

    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间")
    private String endTime;

    /**
     * 服务是否激活，1.服务激活 2.服务未激活
     */
    @ApiModelProperty(value = "服务是否激活，1.服务激活 2.服务未激活")
    private Integer serviceStatus;

    @ApiModelProperty(value = "页码")
    private Integer pageNo;
    @ApiModelProperty(value = "行数")
    private Integer pageSize;
    @ApiModelProperty(value = "偏移量", hidden = true)
    private Integer offset;



}
