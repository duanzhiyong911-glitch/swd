package com.swd.ljdw.function.pack.entity.pojo.Package.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PackageAgentConfigDTO {
    @ApiModelProperty("套餐名称")
    private String packName;

    @ApiModelProperty("套餐类型：1.基础服务类，2.免费赠送类，3.平台服务类，4.设备激活类，5.防盗录音服务，6.高清录音服务，7.轨迹服务，8.其他类，9.手机定位服务类，10.数据恢复类")
    private Integer packType;

    @ApiModelProperty(value = "服务商id",required = true)
    private Long serviceProviderId;

    private Integer pageSize;
    private Integer pageIndex;

}
