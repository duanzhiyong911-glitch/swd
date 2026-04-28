package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description app端-套餐列表dto
 * @Author ZCone
 * @Since 2023/4/19 13:55
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClientPackageListDto {

    @ApiModelProperty("车辆id")
    private Long carId;

    @ApiModelProperty("服务商id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long serviceProviderId;

    @ApiModelProperty("套餐类型：1.基础服务类，2.免费赠送类，3.平台服务类，4.设备激活类，5.防盗录音服务，6.高清录音服务，7.轨迹服务，8.其他类，9.手机定位服务类，10.数据恢复类,11.免费试用类,12.好友增加人数,13.录音查询类")
    private Integer packType;

}
