package com.swd.ljdw.function.pack.entity.pojo.Package;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.io.Serializable;
import java.util.Date;

/**
 * 实体对象
 *
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_order_relate")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRelate implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 服务商订单id
     */
    @TableField("provider_order_id")
    private Long providerOrderId;

    /**
     * 子订单id
     */
    @TableField("son_order_id")
    private Long sonOrderId;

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
