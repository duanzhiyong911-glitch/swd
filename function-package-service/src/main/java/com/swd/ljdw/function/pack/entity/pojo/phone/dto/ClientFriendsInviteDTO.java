package com.swd.ljdw.function.pack.entity.pojo.phone.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author ch
 * @since 2023-06-16
 */
@Data
public class ClientFriendsInviteDTO {

    @ApiModelProperty(name = "id",notes = "")
    private Long id ;
    /** 发起人id */
    @ApiModelProperty(name = "发起人id",notes = "")
    private Long initiatorId ;

    /** 邀请状态（0.待接受 1.同意 2.拒绝3.忽略） */
    @ApiModelProperty(name = "邀请状态（0.待接受 1.同意 2.拒绝3.忽略）",notes = "")
    private Integer inviteStatus ;
    /** 是否有效（0.是 1.否） */
    @ApiModelProperty(name = "是否有效（0.是 1.否）",notes = "")
    private Integer effective ;
    /** 消息类型（1.好友邀请 2.好友解绑） */
    @ApiModelProperty(name = "消息类型（1.好友邀请 2.好友解绑）",notes = "")
    private Integer msgType ;

}
