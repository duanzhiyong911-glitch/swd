package com.swd.ljdw.function.pack.entity.pojo.pay;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName ClientOrder
 * @Author wuyz
 * @Date 2022/11/17 13:45
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "client_order")
public class ClientOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单id
     */
    @TableId(value = "order_id", type = IdType.ASSIGN_ID)
    private Long orderId;
    /**
     * 支付id
     */
    @TableField(value = "pay_id")
    private Long payId;
    /**
     * 车辆id
     */
    @TableField(value = "car_id")
    private Long carId;
    /**
     * 支付者id
     */
    @TableField(value = "pay_user_id")
    private Long payUserId;
    /**
     * 支付者名称
     */
    @TableField(value = "pay_user_name")
    private String payUserName;
    /**
     * 支付者所属服务商id
     */
    @TableField(value = "pay_parent_id")
    private Long payParentId;
    /**
     * 支付者所属服务商名称
     */
    @TableField(value = "pay_parent_name")
    private String payParentName;
    /**
     * 支付对象
     */
    @TableField(value = "pay_object")
    private Integer payObject;
    /**
     * 订单关联套餐日志id
     */
    @TableField(value = "order_pack_log_id")
    private Long orderPackLogId;
    /**
     * 套餐id
     */
    @TableField(value = "pack_id")
    private Long packId;
    /**
     * 套餐名称
     */
    @TableField(value = "pack_name")
    private String packName;
    /**
     * 业务订单号
     */
    @TableField(value = "bus_trade_no")
    private String busTradeNo;
    /**
     * 订单金额
     */
    @TableField(value = "amount")
    private BigDecimal amount;
    /**
     * 订单状态：1.已完成 2.待支付 3.已取消
     */
    @TableField(value = "status")
    private Integer status;
    /**
     * 是否发货：0.未发货 1.已发货
     */
    @TableField(value = "is_ship")
    private Integer isShip;

    /**
     * 是否需要补发货;0.否 1.是
     */
    @TableField(value = "is_reship")
    private Integer isReship;
    /**
     * imei
     */
    @TableField(value = "imei")
    private String imei;
    /**
     * charge
     */
    @TableField(value = "charge")
    private BigDecimal charge;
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
