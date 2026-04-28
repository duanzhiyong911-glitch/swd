package com.swd.ljdw.function.pack.entity.pojo.car;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName ToClientCarService
 * @Author wuyz
 * @Date 2023/4/11 10:25
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("client_car_service")
public class ToClientCarServiceEntity {

    @ApiModelProperty("服务id")
    @TableId(value = "serviceId",type = IdType.AUTO)
    private Long serviceId;

    @ApiModelProperty("车辆id")
    @TableField(value = "carId")
    private Long carId;

    @ApiModelProperty("服务状态;1.服务激活 2.服务未激活")
    @TableField(value = "serviceStatus")
    private Integer serviceStatus;

    @ApiModelProperty("服务类型;1.基础类型 2.付费类型")
    @TableField(value = "serviceType")
    private Integer serviceType;

    @ApiModelProperty("体验期到期时间")
    @TableField(value = "expTime")
    private Date expTime;

    @ApiModelProperty("创建时间")
    @TableField(value = "createTime",fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty("更新时间")
    @TableField(value = "updateTime",fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}
