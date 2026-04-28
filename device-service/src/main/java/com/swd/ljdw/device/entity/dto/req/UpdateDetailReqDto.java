package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author LSY
 * @since 2024/4/18
 */
@Data
@ApiModel("更新设备详情请求实体")
public class UpdateDetailReqDto {
    @ApiModelProperty(value = "设备id", required = true)
    private Long carId;
    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("SIM卡号")
    private String simNo;
    @ApiModelProperty("iccid")
    private String iccid;
    @ApiModelProperty("车牌号")
    private String carNo;
    @ApiModelProperty("联系人")
    private String driverName;
    @ApiModelProperty("电话")
    private String driverTel;
    @ApiModelProperty("油耗")
    private BigDecimal fuelConsumption;
    @ApiModelProperty("设备备注")
    private String remark;
    @ApiModelProperty("设备图标类型")
    private Integer carType;
    @ApiModelProperty("图片路径")
    private String imagePath;
    @ApiModelProperty("经销商备注")
    private String agentRemark;
}
