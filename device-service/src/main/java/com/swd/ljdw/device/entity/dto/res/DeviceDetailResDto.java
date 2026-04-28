package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author LSY
 * @since 2024/3/19
 */
@Data
@ApiModel("设备详情响应实体")
public class DeviceDetailResDto {
    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("设备类型名称")
    private String machineTypeName;
    @ApiModelProperty("imei")
    private String imei;
    @ApiModelProperty("SIM卡号")
    private String simNo;
    @ApiModelProperty("导入时间")
    private String joinTime;
    @ApiModelProperty("激活时间")
    private String activeTime;
    @ApiModelProperty("服务到期时间")
    private String serviceTime;
    @ApiModelProperty("用户到期时间")
    private String customExpireTime;
    @ApiModelProperty("iccid")
    private String iccid;
    @ApiModelProperty("车牌号")
    private String carNo;
    @ApiModelProperty("联系人")
    private String driverName;
    @ApiModelProperty("电话")
    private String driverTel;
    @ApiModelProperty("设备类型")
    private Integer carType;
    @ApiModelProperty("设备备注")
    private String remark;
    @ApiModelProperty("油耗")
    private BigDecimal fuelConsumption;
    @ApiModelProperty("设备类型归属：1.宠物 2.车")
    private Integer machineTypeAscription;
    @ApiModelProperty(value = "是否视频设备类型：1.是 0.否")
    private Integer deviceType;
    @ApiModelProperty("所属企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
    @ApiModelProperty("经销商备注")
    private String agentRemark;
    @ApiModelProperty("卫星模组id")
    private String satelliteId;
}
