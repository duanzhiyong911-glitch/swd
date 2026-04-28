package com.swd.ljdw.device.entity.dto.res;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.commons.constant.MachineTypeConstant;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * @author LSY
 * @since 2024/3/4
 */
@Data
@ApiModel("经销商设备搜索分页响应实体")
public class SearchDistributorDevicePageResDto {
    @ApiModelProperty("客户id")
    @JsonSerialize(using = ToStringSerializer.class)
    @ExcelIgnore
    private Long entId;
    @ApiModelProperty("所属客户")
    private String enterpriseName;
    @ApiModelProperty("设备id")
    @JsonSerialize(using = ToStringSerializer.class)
    @ExcelIgnore
    private Long carId;
    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("imei")
    private String imei;
    @ApiModelProperty("设备型号")
    @ExcelIgnore
    private Integer machineType;
    @ApiModelProperty("设备型号名称")
    private String machineTypeName;
    @ApiModelProperty("车牌号")
    private String carNo;
    @ApiModelProperty("里程")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long mileage;
    @ApiModelProperty("油耗")
    private BigDecimal fuelConsumption;
    @ApiModelProperty("sim卡号码")
    private String simNo;
    @ApiModelProperty("Iccid")
    private String iccid;
    @ApiModelProperty("服务版本")
    private String serviceVer;
    private String state;
    @ExcelIgnore
    private Integer stateValue;
    @ApiModelProperty("分组")
    private String groupName;
    @ApiModelProperty("激活时间")
    private String activeTime;
    @ApiModelProperty("平台到期")
    private String serviceTime;
    @ApiModelProperty("用户到期时间")
    private String customExpireTime;
    @ApiModelProperty(value = "版本类型 1.免费使用 2.付费购买")
    private Integer versionType;
    @ApiModelProperty("设备类型归属：1.宠物 2.车")
    @ExcelIgnore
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
    @ExcelIgnore
    public Double lon;
    @ApiModelProperty("纬度")
    @ExcelIgnore
    public Double lat;
    @ApiModelProperty("经度(坐标系转换后)")
    @ExcelIgnore
    public Double lonc;
    @ApiModelProperty("纬度(坐标系转换后)")
    @ExcelIgnore
    public Double latc;
    @ApiModelProperty("备注")
    @ExcelIgnore
    public String remark;
    @ApiModelProperty("备注")
    private String agentRemark;
    @ExcelIgnore
    private Long carGroupId;

    private String petName;

    private String lastPosition;

    public String getPetName() {
        return Objects.equals(MachineTypeConstant.CAR_TYPE_PET, machineTypeAscription) ? carNo : null;
    }

    public void setPetName(String petName) {
        // nothing to do
    }
}
