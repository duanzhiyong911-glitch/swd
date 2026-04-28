package com.swd.ljdw.function.pack.entity.pojo.car;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName ClientImeiPackageUpdateRecord
 * @Author wuyz
 * @Date 2023/2/20 16:57
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClientImeiPackageUpdateRecord {

    @ApiModelProperty("修改记录id")
    private Long id;

    @ApiModelProperty("设备号")
    private String imei;

    @ApiModelProperty("批次号")
    private Long batchNum;

    @ApiModelProperty("设备数量")
    private Integer equipmentCount;

    @ApiModelProperty("订单id")
    private Long orderId;

    @ApiModelProperty("赠送订单id")
    private Long giveOrderId;

    @ApiModelProperty("关联订单号(充值单号)")
    private String busTradeNo;

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("设备类型")
    private String machineType;

    @ApiModelProperty("套餐类型 (1.基础服务类，2.免费赠送类，3.平台服务类，4.设备激活类，5.防盗录音服务,6.高清录音服务，7.轨迹服务 8.其他)")
    private Integer packType;

    @ApiModelProperty("套餐名称")
    private String packName;

    @ApiModelProperty("操作用户id")
    private Long operateUserId;

    @ApiModelProperty("操作用户")
    private String operateUser;

    @ApiModelProperty("操作账号")
    private String operateAccount;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
