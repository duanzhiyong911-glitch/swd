package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author LSY
 * @since 2024/4/19
 */
@Data
@ApiModel("设备搜索响应实体")
public class SearchDevicePageResDto {
    @ApiModelProperty("设备id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;
    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("imei")
    private String imei;
    @ApiModelProperty("iccId")
    private String iccid;
    @ApiModelProperty("设备型号")
    private Integer machineType;
    @ApiModelProperty("设备型号名称")
    private String machineTypeName;
    @ApiModelProperty("车牌号，经销商、政企特有")
    private String carNo;
    @ApiModelProperty("里程，经销商、政企特有")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long mileage;
    @ApiModelProperty("油耗，经销商、政企特有")
    private BigDecimal fuelConsumption;
    @ApiModelProperty("sim卡号码，经销商、政企特有")
    private String simNo;
    @ApiModelProperty("服务版本，经销商、政企特有")
    private String serviceVer;
    @ApiModelProperty("套餐属性，服务商特有")
    private String packageState;
    @ApiModelProperty("绑定手机，服务商特有")
    private String boundPhone;
    @ApiModelProperty("状态")
    private String state;
    @ApiModelProperty("状态")
    private Integer stateValue;
    @ApiModelProperty("分组")
    private String groupName;
    @ApiModelProperty("激活时间")
    private String activeTime;
    @ApiModelProperty("平台到期")
    private String serviceTime;
    @ApiModelProperty("用户到期")
    private String customExpireTime;
    @ApiModelProperty(value = "版本类型 1.免费使用 2.付费购买，经销商、政企特有")
    private Integer versionType;
    @ApiModelProperty("设备类型归属：1.宠物 2.车")
    private Integer machineTypeAscription;

    @ApiModelProperty("外接电源电压(mv)")
    private Long voltage;
    @ApiModelProperty("超速阈值")
    private Double overSpeedingThreshold;
    @ApiModelProperty("销售时间")
    private String saleTime;
    @ApiModelProperty("导入时间")
    private String joinTime;
    @ApiModelProperty("一路温度(℃)")
    private Double temperatureOne;
    @ApiModelProperty("设备图标")
    private Integer carType;
    @ApiModelProperty("经度")
    public Double lon;
    @ApiModelProperty("纬度")
    public Double lat;
    @ApiModelProperty("经度(坐标系转换后)")
    public Double lonc;
    @ApiModelProperty("纬度(坐标系转换后)")
    public Double latc;
    @ApiModelProperty("备注")
    public String remark;

    private String agentRemark;
    @ApiModelProperty("车辆分组ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carGroupId;
    @ApiModelProperty("组织ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
}
