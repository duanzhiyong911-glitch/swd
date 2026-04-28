package com.swd.ljdw.user.entity.pojo.profit;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author yanzu
 * @description mq可靠投递记录
 * @create 2023-10-23 18:01
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("reliable_delivery_mq")
public class ReliableDeliveryMq {
    /**
     *id
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;
    /**
     *业务类型（1.分账冻结）
     */
    @TableField("business_type")
    private Integer businessType;
    /**
     *唯一标识（分账冻结：分账单号）
     */
    @TableField("unique_identification")
    private String uniqueIdentification;
    /**
     *发送状态（1.发送成功 2.发送失败）
     */
    @TableField("send_status")
    private Integer sendStatus;
    /**
     *创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;
    /**
     *更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
