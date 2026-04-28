package com.swd.ljdw.api.pojo.user.enterprise;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("企业组织信息实体")
public class EnterpriseInfoVo {
    @ApiModelProperty("直属上级")
    private String immediateSuperior;
    @ApiModelProperty("企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
    @ApiModelProperty("企业名称")
    private String entName;
    @ApiModelProperty("企业类型0.经销商 1.服务商 2.政企")
    private Integer entType;
    @ApiModelProperty("设备量")
    private Integer deviceCount = 0;
    @ApiModelProperty("联系人")
    private String linkMan;
    @ApiModelProperty("电话")
    private String phone;
    @ApiModelProperty("超管账号")
    private String userName;
    @ApiModelProperty("创建时间")
    private String createTime;
    @ApiModelProperty("状态")
    private Integer status;
}
