package com.swd.ljdw.user.entity.pojo;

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
 * @Description TODO
 * @Author wuyz
 * @Date 2022/11/24 11:58
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ToClientCarFunction {

    /**
     *车辆功能关联id
     */
    private Long carFuncId;
    /**
     *车辆id
     */
    private Long carId;
    /**
     *功能id
     */
    private Long funcId;
    /**
     *是否开通：1.是 0.否
     */
    private Integer status;
    /**
     *创建时间
     */
    private Date createTime;
    /**
     *更新时间
     */
    private Date updateTime;

}
