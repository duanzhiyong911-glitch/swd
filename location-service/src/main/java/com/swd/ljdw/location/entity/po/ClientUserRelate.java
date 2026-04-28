package com.swd.ljdw.location.entity.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName clientUserRelate
 * @Description 好友关联
 * @Author wuyz
 * @Date 2023/6/15 13:51
 **/
@ApiModel(value = "好友关联表")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ClientUserRelate {

    @ApiModelProperty(name = "主键")
    private Long id;

    @ApiModelProperty(name = "C端用户id")
    private Long userId;

    @ApiModelProperty(name = "被绑定的C端用户id")
    private Long targetUserId;

    @ApiModelProperty(name = "被绑定的C端用户对应的设备id")
    private Long deviceId;

    @ApiModelProperty(name = "昵称")
    private String nickName;

    @ApiModelProperty(name = "是否绑定发起方（1.是 0.不是）")
    private Integer initiator;

    @ApiModelProperty(name = "是否删除（1.是 0.否）")
    private Integer deleted;

    @ApiModelProperty(name = "是否失效（1.是 0.否）")
    private Integer effectiveness;

    @ApiModelProperty(name = "好友状态是否失效（0.有效 1.失效）")
    private Integer status;

    @ApiModelProperty(name = "创建时间")
    private Date createTime;

    @ApiModelProperty(name = "更新时间")
    private Date updateTime;


}
