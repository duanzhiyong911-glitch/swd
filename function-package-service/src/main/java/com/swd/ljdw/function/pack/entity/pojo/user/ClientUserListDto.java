package com.swd.ljdw.function.pack.entity.pojo.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class ClientUserListDto {
    @ApiModelProperty("手机号")
    private String phoneNumber;

    @ApiModelProperty("服务商id")
    private Long serviceProviderId;

    @ApiModelProperty("imei")
    private String imei;

    @ApiModelProperty("创建开始时间")
    private Date startTime;

    @ApiModelProperty("创建结束时间")
    private Date endTime;

    @ApiModelProperty(value = "数量")
    private Integer pageSize = 20;


    @ApiModelProperty(value = "页码")
    private Integer pageIndex = 1;

}
