package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@ApiModel("过期消息")
@NoArgsConstructor
public class ExpireMsgResDto {
    @ApiModelProperty(value = "设备id", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;
    @ApiModelProperty("过期天数")
    private Integer expireDay;
    @ApiModelProperty("到期时间")
    private String serviceTime;
    @ApiModelProperty("用户到期时间")
    private String customExpireTime;
    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("imei")
    private String imei;
    @ApiModelProperty("创建时间")
    private String createTime;
    @ApiModelProperty("详情id")
    private String detailId;
    @ApiModelProperty("到期类型，2：用户过期，3：平台过期")
    private Integer expireType;
    @ApiModelProperty("所属客户名称")
    private String userName;
    @ApiModelProperty("车牌号")
    private String carNO;

    public ExpireMsgResDto(Long carId, Integer expireDay, String customExpireTime, String serviceTime, String createTime, String detailId) {
        this.carId = carId;
        this.expireDay = expireDay;
        this.customExpireTime = customExpireTime;
        this.serviceTime = serviceTime;
        this.createTime = createTime;
        this.detailId = detailId;
    }
}
