package com.swd.ljdw.commons.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class BUser {

    /** 父id */
    @ApiModelProperty(value = "父id")
    private Long parentId;
    /** 加入时间 */
    @ApiModelProperty(value = "加入时间", example = "yyyy-MM-dd HH:mm:ss UTC+8")
    private String joinTime;
    /** 更新时间 */
    @ApiModelProperty(value = "更新时间", example = "yyyy-MM-dd HH:mm:ss UTC+8")
    private String updateTime;
    /** 用户显示名称 */
    @ApiModelProperty(value = "用户显示名称")
    private String name;
    /** 联系电话 */
    @ApiModelProperty(value = "联系电话")
    private String linkPhone;
    /** 代理商充值链接 */
    @ApiModelProperty(value = "代理商充值链接")
    private String rechargeURL;
    /**相对UTC时间秒数*/
    @ApiModelProperty(value = "相对UTC时间秒数")
    private Integer timeZoneSecond;
    /**设备总数*/
    @ApiModelProperty(value = "设备总数")
    private Integer allCount;
    /**库存数量*/
    @ApiModelProperty(value = "库存数量")
    private Integer underCount;
    /**接收子代理商车辆告警 true: 接收， false ：不接收*/
    @ApiModelProperty(value = "接收子代理商车辆告警 true: 接收， false ：不接收")
    private Boolean subAlarm;
    /**是否专业用户*/
    @ApiModelProperty(value = "是否专业用户")
    private Boolean major;
    /**虚拟账号*/
    @ApiModelProperty(value = "虚拟账号")
    private UserFic userFic;
    @ApiModelProperty(value = "虚拟用户id")
    private Integer userFicId;
    @ApiModelProperty(value = "手机号码")
    private String mobileNumbers;
    @ApiModelProperty(value = "是否可用：1.是 0.否")
    private Boolean available;
    @ApiModelProperty(value = "父级用户名称")
    private String parentName;
    @ApiModelProperty(value = "父级链路")
    private String parentLink;
    /** 角色编号*/
    @ApiModelProperty(value = "角色编号")
    private List<Long> roleIds;
    @ApiModelProperty(value = "新-父级链路（由上往下）")
    private String indexParentLink;
    @ApiModelProperty(value = "车辆id")
    private Long carId;
    @ApiModelProperty(value = "手机设备对应的imei")
    private String imei;
    @ApiModelProperty(value = "所属服务商Id")
    private Long serviceUserId;
}
