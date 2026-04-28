package com.swd.ljdw.user.entity.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Data
@ApiModel("创建企业请求实体")
public class ServiceProviderCreateDto {
    @ApiModelProperty("创建者的企业组织id")
    private Long entId;
    @ApiModelProperty("登录账号")
    private String userName;
    @ApiModelProperty("密码")
    private String password;
    @ApiModelProperty("客户名称")
    private String entName;
    @ApiModelProperty("客户类型")
    private Integer entType;
    @ApiModelProperty("客户经理")
    private String accountManager;
    @ApiModelProperty("创建服务商-设备服务比例")
    private BigDecimal deviceServiceProportion;
    @ApiModelProperty("创建服务商-软件服务比例")
    private BigDecimal softwareServiceProportion;
    @ApiModelProperty("创建服务商-设备激活比例")
    private BigDecimal deviceActiveProportion;
    @ApiModelProperty("联系人")
    private String linkMan;
    @ApiModelProperty("电话")
    private String phone;
    @ApiModelProperty("地址")
    private String address;
    @ApiModelProperty("邮箱")
    private String email;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("币种")
    private String currency;
}
