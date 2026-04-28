package com.swd.ljdw.function.pack.entity.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author yanzu
 * @description 增加型功能
 * @create 2023-08-09 20:43
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "client_function_add")
public class ClientFunctionAdd {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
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
