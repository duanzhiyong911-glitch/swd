package com.swd.ljdw.function.pack.entity.pojo.function;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName ClientFunctionLevel
 * @Author wuyz
 * @Date 2023/4/3 10:37
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "client_function_level")
public class ClientFunctionLevel {

    @ApiModelProperty("主键")
    @TableId(value = "id")
    private Long id;
    /**
     *车辆id
     */
    @TableField(value = "car_id")
    private Long carId;
    /**
     *功能id
     */
    @TableField(value = "func_id")
    private Long funcId;
    /**
     *参数
     */
    @TableField(value = "param")
    private Integer param;
    /**
     * 生效时间
     */
    @TableField(value = "valid_time")
    private Date validTime;
    /**
     *过期时间
     */
    @TableField(value = "expire_time")
    private Date expireTime;
    /**
     *创建时间
     */
    @TableField(value = "create_time",fill = FieldFill.INSERT)
    private Date createTime;
    /**
     *更新时间
     */
    @TableField(value = "update_time",fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
