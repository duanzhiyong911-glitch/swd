package com.swd.ljdw.device.entity.pojo;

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
 * @ClassName ClientFunctionLevel
 * @Description TODO
 * @Author wuyz
 * @Date 2023/4/3 10:37
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "client_function_level")
public class ClientFunctionLevel {

    /**
     *主键
     */
    @TableId
    private Long id;
    /**
     *车辆功能关联id
     */
    @TableField(value = "carFuncId")
    private Long carFuncId;
    /**
     *参数
     */
    @TableField(value = "param")
    private Integer param;
    /**
     * 生效时间
     */
    @TableField(value = "validTime")
    private Date validTime;
    /**
     *过期时间
     */
    @TableField(value = "expireTime")
    private Date expireTime;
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
