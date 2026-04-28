package com.swd.ljdw.user.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/7/2
 */
@Data
@ApiModel("用户基础信息响应实体")
public class UserBaseInfoResDto {
    @ApiModelProperty("展示名称")
    private String displayName;
    /** 登录用户类型：1.saas(经销商/服务商/政企/斯沃德管理员) 2.单设备 3.c端用户,实体常量UserConstant */
    @ApiModelProperty("登录用户类型：1.saas(经销商/服务商/政企/斯沃德管理员) 2.单设备 3.c端用户")
    private Integer userType;
    /** 用户id */
    @ApiModelProperty("用户id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    /** 登录名 */
    @ApiModelProperty("登录名")
    private String userName;
    /** 企业id */
    @ApiModelProperty("企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
    /** 企业类型 */
    @ApiModelProperty("企业类型：0.经销商 1.服务商 2.政企")
    private Integer entType;
    /** 昵称 */
    @ApiModelProperty("昵称")
    private String nickName;
    /** 头像链接 */
    @ApiModelProperty("头像链接")
    private String imageUrl;
    /** 时区 */
    @ApiModelProperty("时区")
    private Integer timeZone;
    /** 语言 */
    @ApiModelProperty("语言")
    private String lang;
    /** 角色id，目前是一对一 */
    @ApiModelProperty("角色id，目前是一对一")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long roleId;
    /** 部门id */
    @ApiModelProperty("部门id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long deptId;
    //2024/5/7新增字段 客户端类型  1-pc 2-安卓 3-ios 实体常量见ClientTypeConstant
    @ApiModelProperty("客户端类型  1-pc 2-安卓 3-ios")
    private Integer clientType;
    //2024/5/7新增字段 业务线  1.toB 2.toC
    @ApiModelProperty("业务线  1.toB 2.toC")
    private Integer buzType;
    /** 是否属于顶级组织 */
    @ApiModelProperty("是否属于顶级组织")
    private Boolean rootEntEmployee;
    @ApiModelProperty(value = "用户里程单位设置 0.公里km（默认） 1.英里mi")
    private String mileageUnit;
    @ApiModelProperty("时间格式设置 0:24小时制（默认） 1:12小时制")
    private String timeFormat;
    @ApiModelProperty("单设备登录时，返回设备型号类型")
    private Integer machineType;
}
