package com.swd.ljdw.function.pack.entity.pojo.function;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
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
@TableName(value = "ljdw_client.t_car_function")
public class ToClientCarFunctionUnionServerTimeDto {

    /**
     *车辆功能关联id
     */
    @TableId(value = "carFuncId")
    private Long carFuncId;
    /**
     *车辆id
     */
    @TableField(value = "carId")
    private Long carId;
    /**
     *功能id
     */
    @TableField(value = "funcId")
    private Long funcId;
    /**
     *是否开通：1.是 0.否
     */
    @TableField(value = "status")
    private Integer status;
    /**
     *创建时间
     */
    @TableField(value = "createTime",fill = FieldFill.INSERT)
    private Date createTime;
    /**
     *更新时间
     */
    @TableField(value = "updateTime",fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;



}
