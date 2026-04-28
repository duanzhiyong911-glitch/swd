package com.swd.ljdw.function.pack.entity.pojo.maintenance;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;


/**
 * 运维-设备详情
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="MaintainDeviceDetailVO", description="运维-设备详情VO")
public class MaintainDeviceDetailVO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "序号")
    private Integer no;

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 车辆id
     */
    @ApiModelProperty(value = "车辆id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;

    /**
     * imei号
     */
    @ApiModelProperty(value = "imei号")
    private String imei;

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    @ApiModelProperty(value = "服务商id列表")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long serviceProviderId;

    /**
     * 显示名称
     */
    @ApiModelProperty(value = "显示名称")
    private String name;

    /**
     * 手机号
     */
    @ApiModelProperty(value = "手机号")
    private String phone;

    /**
     * 最近绑定时间
     */
    @ApiModelProperty(value = "最近绑定时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date boundTime;

    /**
     * 服务是否激活，1.服务激活 2.服务未激活
     */
    @ApiModelProperty(value = "服务是否激活，1.服务激活 2.服务未激活")
    private Integer serviceStatus;

    /**
     * 服务是否激活，1.服务激活 2.服务未激活
     */
    @ApiModelProperty(value = "服务是否激活，1.服务激活 2.服务未激活")
    private String serviceStatusStr;

    /**
     * 服务激活时间
     */
    @ApiModelProperty(value = "服务激活时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date serviceTime;

    /**
     * 设备导入时间
     */
    @ApiModelProperty(value = "设备导入时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date importTime;

    /**
     * 是否有取消订单，0，没有，1有
     */
    @ApiModelProperty(value = "是否有取消订单，0，没有，1有")
    private Integer orderStatus;

    /**
     * 是否有取消订单，0，没有，1有
     */
    @ApiModelProperty(value = "是否有取消订单，0，没有，1有")
    private String orderStatusStr;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;




}
