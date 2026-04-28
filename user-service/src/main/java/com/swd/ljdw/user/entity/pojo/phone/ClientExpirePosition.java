package com.swd.ljdw.user.entity.pojo.phone;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName ClientExpirePosition
 * @Author wuyz
 * @Date 2023/6/15 14:14
 **/
@ApiModel(value = "服务过期后的位置",description = "服务过期后的位置")
@TableName("client_expire_position")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ClientExpirePosition {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty(name = "",notes = "")
    private Long id ;
    /** 绑定id */
    @ApiModelProperty(name = "绑定id",notes = "")
    @TableField("userRelateId")
    private Long userRelateId ;
    /** 服务过期后最后经度 */
    @ApiModelProperty(name = "服务过期后最后经度",notes = "")
    @TableField("expireLastLon")
    private Double expireLastLon ;
    /** 服务过期后最后纬度 */
    @ApiModelProperty(name = "服务过期后最后纬度",notes = "")
    @TableField("expireLastLat")
    private Double expireLastLat ;
    /** 是否删除（0.否 1.是） */
    @ApiModelProperty(name = "是否删除（0.否 1.是）",notes = "")
    @TableField("deleted")
    @TableLogic
    private Integer deleted ;
    /** 创建时间 */
    @ApiModelProperty(name = "创建时间",notes = "")
    @TableField(value = "createTime",fill = FieldFill.INSERT)
    private String createTime ;
    /** 修改时间 */
    @ApiModelProperty(name = "修改时间",notes = "")
    @TableField(value = "updateTime",fill = FieldFill.INSERT_UPDATE)
    private String updateTime ;

}
