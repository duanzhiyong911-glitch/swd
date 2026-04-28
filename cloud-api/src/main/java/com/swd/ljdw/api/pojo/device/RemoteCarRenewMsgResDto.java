package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 21:05
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarRenewMsgResDto {

    @ApiModelProperty("主键")
    private Long renewId;

    @ApiModelProperty("车辆编号")
    private Long carId;

    @ApiModelProperty("车辆名称")
    private String machineName;

    @ApiModelProperty("车辆所属人")
    private Long targetUserId;

    @ApiModelProperty("操作人编号")
    private Long opeartUserId;

    @ApiModelProperty("卡类型 3： 年卡， 4：终身卡")
    private Integer cardType;

    @ApiModelProperty("创建人账号")
    private String operatUserName;

    @ApiModelProperty("新过期时间")
    private String newExpireTime;

    @ApiModelProperty("续费前的过期时间")
    private String oldExpireTime;

    @ApiModelProperty("创建时间")
    private String createTime;

    @ApiModelProperty("0: 未读， 1：已读")
    private Boolean readFlag;

    @ApiModelProperty("消息所属人")
    private Long receiver;

    @ApiModelProperty("用户类型")
    private Integer userType;

    @ApiModelProperty("批次编号")
    private String detailId;

    @ApiModelProperty("业务字段， 服务时间")
    private String serviceTime;

    @ApiModelProperty("imei号")
    private String imei;

    @ApiModelProperty("平台服务时间")
    private String platformTime;

    @ApiModelProperty("目标用户类型")
    private Integer targetUserType;

}
