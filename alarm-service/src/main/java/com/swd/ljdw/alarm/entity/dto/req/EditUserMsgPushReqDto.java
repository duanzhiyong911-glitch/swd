package com.swd.ljdw.alarm.entity.dto.req;

import com.swd.ljdw.alarm.entity.po.UserCarAlarmSwitch;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/5/14
 */
@Data
@ApiModel("修改用户消息推送配置请求实体")
public class EditUserMsgPushReqDto {
    @ApiModelProperty("规则id")
    private Long ruleId;
    @ApiModelProperty("归属id")
    private Long fkId;
    @ApiModelProperty("归属类型")
    private Integer fkIdType;
    @ApiModelProperty("移动电话")
    private String mobileNumber;
    /** 分号隔开 */
    @ApiModelProperty("邮箱，多个邮箱由分号分隔")
    private String emailAddress;
    /** 逗号竖线隔开如 8,12|14,17 */
    @ApiModelProperty(value = "推送时间端", example = "8,12|14,17")
    private String pushUTCTimePeriod;
    /** 语言 */
    @ApiModelProperty("语言")
    private String lang;
    /** 是否在网页端显示 */
    @ApiModelProperty("是否在网页端显示")
    private Boolean clientPushFlag;
    @ApiModelProperty("用户告警开关")
    private List<UserCarAlarmSwitch> pushSwitch;
    @ApiModelProperty("是否接收下级告警")
    private Boolean subAlarm;
    @ApiModelProperty("是否接收下级到期提醒")
    private Boolean subExpirePushFlag;
    @ApiModelProperty("是否邮件推送")
    private Boolean emailPushFlag;
}
