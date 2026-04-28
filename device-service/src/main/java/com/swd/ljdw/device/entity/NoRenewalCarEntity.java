package com.swd.ljdw.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 到期不续表实体
 * @author lrk
 * @date 2025/10/24
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_no_renewal_car")
public class NoRenewalCarEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField(value = "car_id")
    private Long carId;

    @TableField(value = "ent_id")
    private Long entId;

    @TableField(value = "create_time")
    private Date createTime;

}
