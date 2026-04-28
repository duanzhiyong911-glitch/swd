package com.swd.ljdw.function.pack.entity.pojo.phone;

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
@ApiModel(value = "服务过期后的位置", description = "服务过期后的位置")
@TableName("client_expire_position")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ClientExpirePosition {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty(name = "主键id")
    private Long id;

    @ApiModelProperty(name = "绑定id")
    @TableField("userRelateId")
    private Long userRelateId;

    @ApiModelProperty(name = "服务过期后最后经度")
    @TableField("expireLastLon")
    private Double expireLastLon;

    @ApiModelProperty(name = "服务过期后最后纬度")
    @TableField("expireLastLat")
    private Double expireLastLat;

    @ApiModelProperty(name = "是否删除（0.否 1.是）")
    @TableField("deleted")
    @TableLogic
    private Integer deleted;

    @ApiModelProperty(name = "创建时间")
    @TableField(value = "createTime", fill = FieldFill.INSERT)
    private String createTime;

    @ApiModelProperty(name = "修改时间")
    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    private String updateTime;

}
