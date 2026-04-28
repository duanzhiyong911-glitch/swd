package com.swd.ljdw.function.pack.entity.pojo.Package;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 实体对象
 *
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("client_service_provider_order")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClientServiceProviderOrder implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键
     */
    @TableId("id")
    private Long id;

    /**
     * 支付id
     */
    @TableField("pay_id")
    private Long payId;

    /**
     * 支付者id
     */
    @TableField("pay_user_id")
    private Long payUserId;

    /**
     * 支付者账号
     */
    @TableField("pay_user_account")
    private String payUserAccount;

    /**
     * 支付者名称
     */
    @TableField("pay_user_name")
    private String payUserName;

    /**
     * 设备列表
     */
    @TableField("device_id_list")
    private String deviceIdList;

    /**
     * 订单类型(1.套餐赠送)
     */
    @TableField("order_type")
    private Integer orderType;

    /**
     * 设备数量
     */
    @TableField("equipment_count")
    private Integer equipmentCount;

    /**
     * 套餐id
     */
    @TableField("pack_id")
    private Long packId;

    /**
     * 套餐日志id
     */
    @TableField("pack_log_id")
    private Long packLogId;

    /**
     * 套餐类型
     */
    @TableField("pack_type")
    private Integer packType;

    /**
     * 套餐名称
     */
    @TableField("pack_name")
    private String packName;

    /**
     * 业务订单号
     */
    @TableField("bus_trade_no")
    private String busTradeNo;

    /**
     * 订单金额
     */
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 订单状态;1.已完成 2.待支付 3.已取消
     */
    @TableField("status")
    private Integer status;

    /**
     * 是否发货;0.未发货 1.已发货 2.发货中
     */
    @TableField("is_ship")
    private Integer isShip;

    /**
     * 是否补发货 0.否 1.是
     */
    @TableField("is_reship")
    private Integer isReship;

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

    public List<String> getDeviceIdLists() {
        List<String> deviceIdLists = null;
        if (!CharSequenceUtil.isEmpty(deviceIdList)) {
            String[] devices = deviceIdList.split(",|，");
            deviceIdLists = Arrays.stream(devices).collect(Collectors.toList());
        }
        return deviceIdLists;
    }


}
