package com.swd.ljdw.function.pack.entity.pojo.userCarBound;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @Description C端用户设备绑定
 * @Author ZCone
 * @Since 2023/1/16 10:01
 */
@Data
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("client_user_car_bound")
public class ToClientUserCarBound {

    @ApiModelProperty(value = "C端用户id")
    @TableField("userId")
    private Long userId;

    @ApiModelProperty(value = "车辆id")
    @TableField("carId")
    private Long carId;

    @ApiModelProperty(value = "昵称")
    @TableField("nickName")
    private String nickName;

    @ApiModelProperty(value = "是否绑定：1.是 0.否")
    @TableField("isBound")
    private Integer isBound;

    @ApiModelProperty(value = "创建时间，UTC")
    @TableField("createTime")
    private String createTime;

    @ApiModelProperty(value = "更新时间，UTC")
    @TableField("updateTime")
    private String updateTime;

}
