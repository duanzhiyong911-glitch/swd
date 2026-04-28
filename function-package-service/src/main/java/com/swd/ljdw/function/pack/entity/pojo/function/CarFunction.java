package com.swd.ljdw.function.pack.entity.pojo.function;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName ToClientCarFunction
 * @Author wuyz
 * @Date 2022/11/24 11:58
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "t_car_function")
public class CarFunction {

    /**
     * 车辆功能关联id
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 车辆id
     */
    @TableField(value = "car_id")
    private Long carId;
    /**
     * 功能编码集合
     */
    @TableField(value = "func_code_list")
    private String funcCodeList;
    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;
    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}
