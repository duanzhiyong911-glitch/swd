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
 * @ClassName clientUserRelate
 * @Description 好友关联
 * @Author wuyz
 * @Date 2023/6/15 13:51
 **/
@ApiModel(value = "好友关联表",description = "")
@TableName("client_user_relate")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ClientUserRelate {

    /** 主键 */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty(name = "主键",notes = "")
    private Long id ;
    /** C端用户id */
    @ApiModelProperty(name = "C端用户id",notes = "")
    @TableField("userId")
    private Long userId ;
    /** 被绑定的C端用户id */
    @ApiModelProperty(name = "被绑定的C端用户id",notes = "")
    @TableField("targetUserId")
    private Long targetUserId ;
    /** 被绑定的C端用户对应的设备id */
    @ApiModelProperty(name = "被绑定的C端用户对应的设备id",notes = "")
    @TableField("deviceId")
    private Long deviceId ;
    /** 昵称 */
    @ApiModelProperty(name = "昵称",notes = "")
    @TableField("nickName")
    private String nickName ;
    /** 是否绑定发起方（1.是 0.不是） */
    @ApiModelProperty(name = "是否绑定发起方（1.是 0.不是）",notes = "")
    @TableField("initiator")
    private Integer initiator ;
    /** 是否删除（1.是 0.否） */
    @ApiModelProperty(name = "是否删除（1.是 0.否）",notes = "")
    @TableField("deleted")
    private Integer deleted ;
    /** 是否失效（1.是 0.否） */
    @ApiModelProperty(name = "是否失效（1.是 0.否）",notes = "")
    @TableField("effectiveness")
    private Integer effectiveness;
    /** 是否失效（1.是 0.否） */
    @ApiModelProperty(name = "好友状态是否失效（0.有效 1.失效）",notes = "")
    @TableField("status")
    private Integer status;

    /** 创建时间 */
    @ApiModelProperty(name = "创建时间",notes = "")
    @TableField(value = "createTime",fill = FieldFill.INSERT)
    private Date createTime ;
    /** 更新时间 */
    @ApiModelProperty(name = "更新时间",notes = "")
    @TableField(value = "updateTime",fill = FieldFill.INSERT_UPDATE)
    private Date updateTime ;


}
