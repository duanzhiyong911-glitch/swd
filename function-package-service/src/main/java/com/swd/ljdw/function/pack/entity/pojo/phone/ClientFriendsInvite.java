package com.swd.ljdw.function.pack.entity.pojo.phone;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName ClientFriendsInvite
 * @Author wuyz
 * @Date 2023/6/15 14:21
 **/
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "好友邀请表",description = "好友邀请表")
@TableName("client_friends_invite")
public class ClientFriendsInvite {

    @ApiModelProperty(name = "id",notes = "")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id ;
    /** 发起人id */
    @ApiModelProperty(name = "发起人id",notes = "")
    @TableField("initiatorId")
    private Long initiatorId ;
    /** 接收人id */
    @ApiModelProperty(name = "接收人id",notes = "")
    @TableField("sendeeId")
    private Long sendeeId ;
    /** 邀请状态（0.待接受 1.同意 2.拒绝3.忽略） */
    @ApiModelProperty(name = "邀请状态（0.待接受 1.同意 2.拒绝3.忽略）",notes = "")
    @TableField("inviteStatus")
    private Integer inviteStatus ;
    /** 是否有效（0.是 1.否） */
    @ApiModelProperty(name = "是否有效（0.是 1.否）",notes = "")
    @TableField("effective")
    private Integer effective ;
    /** 消息类型（1.好友申请 2.好友提醒-确认好友关系 3.好友提醒-解除好友关系） */
    @ApiModelProperty(name = "消息类型（1.好友申请 2.好友提醒-确认好友关系 3.好友提醒-解除好友关系）",notes = "")
    @TableField("msgType")
    private Integer msgType ;
    /** 被邀请人手机号码 */
    @ApiModelProperty(name = "被邀请人手机号码",notes = "")
    @TableField("sendeePhone")
    private String sendeePhone ;
    /** 邀请码 */
    @ApiModelProperty(name = "邀请码",notes = "")
    @TableField("invitationCode")
    private String invitationCode ;
    /** 邀请方式（1.app 2.手机号 3.微信） */
    @ApiModelProperty(name = "邀请方式（1.app 2.手机号 3.微信）",notes = "")
    @TableField("inviteType")
    private Integer inviteType ;
    /** 是否已极光推送（0.否 1.是） */
    @ApiModelProperty(name = "是否已极光推送（0.否 1.是）",notes = "")
    @TableField("pushJiGuang")
    private Integer pushJiGuang ;
    /** 创建时间 */
    @ApiModelProperty(name = "创建时间",notes = "")
    @TableField(value = "createTime",fill = FieldFill.INSERT)
    private Date createTime ;
    /** 更新时间 */
    @ApiModelProperty(name = "更新时间",notes = "")
    @TableField(value = "updateTime",fill = FieldFill.INSERT_UPDATE)
    private Date updateTime ;

    /** 消息内容 */
    @ApiModelProperty(name = "消息内容",notes = "")
    @TableField("content")
    private String content ;

    @ApiModelProperty(name = "是否已读（1.是 0.否）",notes = "")
    @TableField("readed")
    private Integer readed;

    @ApiModelProperty(name = "逻辑删除(0.未删除，1.已删除)",notes = "")
    @TableField(value = "deleted")
    @TableLogic
    private Integer deleted;

}
