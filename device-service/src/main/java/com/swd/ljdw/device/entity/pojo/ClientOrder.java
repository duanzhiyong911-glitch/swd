package com.swd.ljdw.device.entity.pojo;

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
 * @Description TODO
 * @Author wuyz
 * @Date 2022/11/17 13:45
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClientOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     *订单id
     */
    private Long orderId;
    /**
     *支付id
     */
    private Long payId;
    /**
     *车辆id
     */
    private Long carId;
    /**
     * 支付者id
     */
    private Long payUserId;
    /**
     * 支付者名称
     */
    private String payUserName;
    /**
     * 支付者所属服务商id
     */
    private Long payParentId;
    /**
     * 支付者所属服务商名称
     */
    private String payParentName;
    /**
     * 支付对象
     */
    private Integer payObject;
    /**
     *套餐id
     */
    private Long packId;

    /**
     * 套餐日志id
     */
    private Long packLogId;
    /**
     *套餐名称
     */
    private String packName;
    /**
     *业务订单号
     */
    private String busTradeNo;
    /**
     * 订单金额
     */
    private BigDecimal amount;
    /**
     *订单状态：1.已完成 2.待支付 3.已取消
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

    /**
     * 是否发货：0.未发货 1.已发货
     */
    private Integer isShip;

    /**
     * 是否需要补发货;0.否 1.是
     */
    private Integer isReShip;

    /**
     * imei
     */
    private String imei;

    /**
     * charge
     */
    private BigDecimal charge;
}
