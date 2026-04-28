package com.swd.ljdw.function.pack.entity.pojo.function;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName ClientFunctionServerTime
 * @Author wuyz
 * @Date 2023/6/15 14:27
 **/
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "功能服务时长", description = "功能服务时长")
@TableName("client_function_server_time")
public class ClientFunctionServerTime {

    @ApiModelProperty(name = "id")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(name = "车辆id")
    @TableField("car_id")
    private Long carId;

    @ApiModelProperty(name = "功能id")
    @TableField("func_id")
    private Long funcId;

    @ApiModelProperty(name = "生效时间")
    @TableField("valid_time")
    private Date validTime;

    @ApiModelProperty(name = "过期时间")
    @TableField("expire_time")
    private Date expireTime;

    @ApiModelProperty(name = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty(name = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
