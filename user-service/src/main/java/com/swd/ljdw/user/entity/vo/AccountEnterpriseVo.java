package com.swd.ljdw.user.entity.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
public class AccountEnterpriseVo {

    @ApiModelProperty("企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
    @ApiModelProperty("企业id")
    private String entName;
    @ApiModelProperty("企业类型：0.经销商 1.服务商 2.政企")
    private Integer entType;
    @ApiModelProperty("企业父级id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;
    @ApiModelProperty("企业状态：0.可用 1.停用")
    private Integer status;
    @ApiModelProperty("客户经理id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long accountManagerId;
    @ApiModelProperty("联系人")
    private String linkMan;
    @ApiModelProperty("联系电话")
    private String phone;
    @ApiModelProperty("地址")
    private String address;
    @ApiModelProperty("邮箱")
    private String email;


}
