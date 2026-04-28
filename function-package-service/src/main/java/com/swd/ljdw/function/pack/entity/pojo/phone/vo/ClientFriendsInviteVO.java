package com.swd.ljdw.function.pack.entity.pojo.phone.vo;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * <p>
 * 好友消息VO
 * </p>
 *
 * @author ch
 * @since 2023-06-16
 */
@Getter
@Setter
@ApiModel(value = "好友邀请")
public class ClientFriendsInviteVO {
    @ApiModelProperty(value = "id",notes = "")
    private Long id ;
    /** 发起人id */
    @ApiModelProperty(value = "发起人id",notes = "")
    private Long initiatorId ;
    /** 接收人id */
    @ApiModelProperty(value = "接收人id",notes = "")
    private Long sendeeId ;
    /** 邀请状态（0.待接受 1.同意 2.拒绝3.忽略） */
    @ApiModelProperty(value = "邀请状态（0.待接受 1.同意 2.拒绝3.忽略）",notes = "")
    private Integer inviteStatus ;
    /** 消息类型（1.好友邀请 2.好友解绑） */
    @ApiModelProperty(value = "消息类型(1.好友申请 2好友提醒-确认好友关系 3.好友提醒-解除好友关系）",notes = "")
    private Integer msgType ;
    /** 被邀请人手机号码 */
    @ApiModelProperty(value = "被邀请人手机号码",notes = "")
    private String sendeePhone ;
    /** 邀请方式（1.app 2.手机号 3.微信） */
    @ApiModelProperty(value = "邀请方式（1.app 2.手机号 3.微信）",notes = "")
    private Integer inviteType ;
    /** 创建时间 */
    @ApiModelProperty(value = "创建时间",notes = "")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime ;
    /** 更新时间 */
    @ApiModelProperty(value = "更新时间",notes = "")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime ;
    /** 邀请人名称*/
    @ApiModelProperty(value = "好友名称",notes = "")
    private String inviterName;

    @ApiModelProperty(value = "内容",notes = "")
    private String content;

    @ApiModelProperty(value = "头像地址")
    private String imageURL;

    @ApiModelProperty(value = "邀请人手机号",notes = "")
    private String initiatorPhone ;

    @ApiModelProperty(value = "是否已读（1.是 0.否）",notes = "")
    @TableField("readed")
    private Integer readed;

}
