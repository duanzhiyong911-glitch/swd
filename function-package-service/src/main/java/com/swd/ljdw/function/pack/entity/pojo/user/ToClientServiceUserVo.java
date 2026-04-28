package com.swd.ljdw.function.pack.entity.pojo.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端手机用户返参
 * @Author ZCone
 * @Since 2023/1/13 11:33
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientServiceUserVo {

    @ApiModelProperty(value = "用户id,雪花id")
    private Long userId;

    @ApiModelProperty(value = "原立即定位用户id")
    private Long serviceUserId;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "用户姓名")
    private String userName;

    @ApiModelProperty(value = "用户显示名称")
    private String name;

    @ApiModelProperty(value = "联系人")
    private String linkMan;

    @ApiModelProperty(value = "联系电话")
    private String linkPhone;

    @ApiModelProperty(value = "邮箱")
    private String email;

    @ApiModelProperty(value = "地址")
    private String address;

    @ApiModelProperty(value = "头像地址")
    private String imageURL;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "token")
    private String token;

    @ApiModelProperty(value = "相对UTC时间秒数")
    private Integer timeZoneSecond;

    @ApiModelProperty(value = "客户端语言")
    private String lang;

    @ApiModelProperty(value = "是否可用：1.是 0.否")
    private Boolean available;

    @ApiModelProperty(value = "添加时间", example = "yyyy-MM-dd HH:mm:ss UTC+8")
    private String createTime;

    @ApiModelProperty(value = "更新时间", example = "yyyy-MM-dd HH:mm:ss UTC+8")
    private String updateTime;

    @ApiModelProperty(value = "设备imei号")
    private String imei;
}
