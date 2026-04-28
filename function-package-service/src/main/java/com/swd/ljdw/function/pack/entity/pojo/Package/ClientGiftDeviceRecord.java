package com.swd.ljdw.function.pack.entity.pojo.Package;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import lombok.*;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @author yanzu
 * @description 套餐赠送设备信息记录
 * @create 2023-09-19 15:36
 **/
@Getter
@Setter
@Accessors(chain = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("client_gift_device_record")
@ApiModel(value = "ClientGiftDeviceRecord对象", description = "C端-套餐赠送设备信息记录")
public class ClientGiftDeviceRecord {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("service_provider_order_id")
    private Long serviceProviderOrderId;

    @TableField("imei")
    private String imei;

    @TableField("machine_name")
    private String machineName;

    @TableField("machine_type")
    private String machineType;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
