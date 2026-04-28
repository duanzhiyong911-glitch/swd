package com.swd.ljdw.user.entity.dto.res.enterprise;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("企业信息")
public class ResDto extends BriefResDto {
    @ApiModelProperty("企业负责人成员id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long employeeId;
    @ApiModelProperty("企业负责人账号名")
    private String userName;
    @ApiModelProperty("客户经理employeeId")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long accountManagerId;
    @ApiModelProperty("客户经理名称")
    private String accountManager;
    @ApiModelProperty("头像地址")
    private String imageUrl;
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
    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @ApiModelProperty("状态, 0.可用 1.停用")
    private Integer status;
}
