package com.swd.ljdw.user.entity.pojo.vo;


import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ServiceProviderInfoVo {
    @ApiModelProperty("企业名称")
    private String entName;
    @ApiModelProperty("企业类型")
    private Integer entType;
    @ApiModelProperty("管理账号")
    private String userName;
    @ApiModelProperty("创建服务商-设备服务比例")
    private BigDecimal deviceServiceProportion;
    @ApiModelProperty("创建服务商-软件服务比例")
    private BigDecimal softwareServiceProportion;
    @ApiModelProperty("创建服务商-设备激活比例")
    private BigDecimal deviceActiveProportion;
    @ApiModelProperty("客户经理")
    private String accountManage;
    @ApiModelProperty("联系人")
    private String linkMan;
    @ApiModelProperty("电话")
    private String phone;
    @ApiModelProperty("地址")
    private String address;
    @ApiModelProperty("email")
    private String email;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
}
