package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/17 18:14
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemotePlatformUpdateReqDto {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "用户服务时间")
    private String customExpireTime;

    @ApiModelProperty(value = "平台服务时间")
    private String serviceTime;

    @ApiModelProperty(value = "更新时间")
    private String updateTime;

    @ApiModelProperty(value = "版本类型 1：标准版 2：基础版")
    private Integer packVersion;

    @ApiModelProperty(value = "版本ID")
    private Long versionId;

    @ApiModelProperty(value = "续费时是否同步用户到期时间")
    private Integer isSyncCustomerExpire;

}
