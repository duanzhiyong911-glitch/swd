package com.swd.ljdw.user.entity.dto.req.enterprise;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Data
@ApiModel("创建企业请求实体")
public class CreateReqDto {
    @ApiModelProperty(value = "上级企业id", required = true)
    private Long parentId;
    @ApiModelProperty(value = "企业名称", required = true)
    private String entName;
    @ApiModelProperty(value = "企业类型 0.经销商 1.服务商 2.政企 3:普通用户", required = true)
    private Integer entType;
    @ApiModelProperty(value = "企业负责人账号名", required = true)
    private String userName;
    @ApiModelProperty(value = "企业负责人密码, MD5编码后的", required = true)
    private String password;
    @ApiModelProperty("企业状态：0.可用 1.停用")
    private Integer status;
    @ApiModelProperty("客户经理employeeId")
    @Deprecated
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
