package com.swd.ljdw.user.entity.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Jaffer
 */
@Data
public class EnterpriseVo {
    @ApiModelProperty(value = "企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
    @ApiModelProperty(value = "企业名称")
    private String entName;
    @ApiModelProperty(value = "企业类型")
    private Integer entType;
    @ApiModelProperty(value = "头像地址")
    private String imageUrl;
    @ApiModelProperty("邮箱")
    private String email;
    @ApiModelProperty(value = "父级企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;
    @ApiModelProperty(value = "企业状态：0.可用 1.停用")
    private Integer status;
    @ApiModelProperty(value = "客户经理id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long accountManagerId;
}
