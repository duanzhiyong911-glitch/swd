package com.swd.ljdw.function.pack.entity.pojo.maintenance;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 运维-设备详情
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("client_maintain_device_detail")
public class MaintainDeviceDetail implements Serializable {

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
     * 车辆id
     */
    @TableField("carId")
    private Long carId;

    /**
     * imei号
     */
    @TableField("imei")
    private String imei;

    /**
     * 用户id
     */
    @TableField("user_id")
    private Long userId;

    @TableField("service_provider_id")
    private Long serviceProviderId;

    /**
     * 显示名称
     */
    @TableField("name")
    private String name;

    /**
     * 手机号
     */
    @TableField("phone")
    private String phone;

    /**
     * 最近绑定时间
     */
    @TableField("bound_time")
    private Date boundTime;

    /**
     * 服务是否激活，1.服务激活 2.服务未激活
     */
    @TableField("service_status")
    private Integer serviceStatus;

    /**
     * 服务激活时间
     */
    @TableField("service_time")
    private Date serviceTime;

    /**
     * 设备导入时间
     */
    @TableField("import_time")
    private Date importTime;

    /**
     * 是否有取消订单，0，没有，1有
     */
    @TableField("order_status")
    private Integer orderStatus;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private Date updateTime;




}
