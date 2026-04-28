package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
public class RemoteCarAddBatchDetailDto {

    @ApiModelProperty(value = "carId")
    private Long carId;

    @ApiModelProperty(value = "entId")
    private Long entId;

    @ApiModelProperty(value = "imei")
    private String imei;

    @ApiModelProperty(value = "deptId")
    private Long deptId;

    @ApiModelProperty(value = "用户到期时间")
    private String customExpireTime;

    @ApiModelProperty("版本类型 1：标准版 2：免费版")
    private Integer packVersion;

}
