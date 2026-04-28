package com.swd.ljdw.user.entity.dto.req.enterprise;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Data
@ApiModel("更新企业请求实体")
public class UpdateReqDto {
    @ApiModelProperty(value = "企业id", required = true)
    private Long entId;
    @ApiModelProperty(value = "客户名称")
    private String entName;
    @ApiModelProperty("企业状态：0.可用 1.停用")
    private Integer status;
    @ApiModelProperty(value = "客户类型")
    private Integer entType;
    @ApiModelProperty(value = "客户经理employeeId")
    private Long accountManagerId;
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
}

