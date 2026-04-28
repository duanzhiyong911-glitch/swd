package com.swd.ljdw.user.entity.pojo.vo;


import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BelongCustomersVo {
    @ApiModelProperty("企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
    @ApiModelProperty("企业名称")
    private String entName;
    @ApiModelProperty("企业类型")
    private Integer entType;
    @ApiModelProperty("管理账号")
    private String userName;
    @ApiModelProperty("联系人")
    private String linkMan;
    @ApiModelProperty("电话")
    private String phone;
}
