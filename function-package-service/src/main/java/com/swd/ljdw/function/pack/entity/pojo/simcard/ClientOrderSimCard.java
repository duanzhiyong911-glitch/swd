package com.swd.ljdw.function.pack.entity.pojo.simcard;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description C端订单sim卡
 * @Author ZCone
 * @Since 2023/7/24 16:56
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_order_sim_card")
public class ClientOrderSimCard {

    @ApiModelProperty("主键id")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty("订单id")
    @TableField("orderId")
    private Long orderId;

    @ApiModelProperty("支付id")
    @TableField("payId")
    private Long payId;

    @ApiModelProperty("iccid")
    @TableField("iccid")
    private String iccid;

    @ApiModelProperty("订购时长")
    @TableField("subscribeTime")
    private Integer subscribeTime;

    @ApiModelProperty("是否已订购：0.否 1.是")
    @TableField("subscribed")
    private Integer subscribed;

    @ApiModelProperty("流水号")
    @TableField("tradeNo")
    private String tradeNo;

    @ApiModelProperty("创建时间")
    @TableField(value = "createTime", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty("更新时间")
    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}
