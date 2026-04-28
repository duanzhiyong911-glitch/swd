package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ClientCustomPackageListDTO {
    @ApiModelProperty("主键")
    private String packId;

    @ApiModelProperty("套餐名称")
    private String packName;

    @ApiModelProperty("套餐类型：1.基础服务类，2.免费赠送类，3.平台服务类，4.设备激活类，5.防盗录音服务，6.高清录音服务，7.轨迹服务，8.其他类，9.手机定位服务类，10.数据恢复类")
    private Integer packType;

    @ApiModelProperty("适用类型;0.有线 1.无线 2.all")
    private Integer wirelessType;

    @ApiModelProperty("是否为标配套餐;1.是 0.否")
    private Integer standard;

    @ApiModelProperty("套餐状态：1.生效 0.失效")
    private Integer packStatus;

    @ApiModelProperty("是否为通用套餐：1.是 0.否")
    private Integer universal;

    private Integer pageIndex;

    private Integer pageSize;
}
