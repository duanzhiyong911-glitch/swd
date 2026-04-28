package com.swd.ljdw.api.pojo.device;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2024/2/29
 */
@Data
@ApiModel("获取企业直属设备数量接口响应实体")
@AllArgsConstructor
@NoArgsConstructor
public class EnterpriseDeviceCountResDto {
    @ApiModelProperty("企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
    @ApiModelProperty("设备数量")
    private Integer deviceCount;
    @ApiModelProperty("视频设备数量")
    private Integer videoDeviceCount;

    @ApiModelProperty("用户到期设备数量")
    private Integer customExpireDeviceCount;
    @ApiModelProperty("用户到期7天到期设备数量")
    private Integer custom7DayExpireDeviceCount;
    @ApiModelProperty("用户到期30天到期设备数量")
    private Integer custom30DayExpireDeviceCount;

    @ApiModelProperty("平台到期设备数量")
    private Integer serviceExpireDeviceCount;
    @ApiModelProperty("平台到期7天到期设备数量")
    private Integer service7DayExpireDeviceCount;
    @ApiModelProperty("平台到期30天到期设备数量")
    private Integer service30DayExpireDeviceCount;

    @ApiModelProperty("所有到期设备数量")
    private Integer allExpireDeviceCount;
    @ApiModelProperty("所有7天到期设备数量")
    private Integer all7DayExpireDeviceCount;
    @ApiModelProperty("所有30天到期设备数量")
    private Integer all30DayExpireDeviceCount;

}
