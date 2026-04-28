package com.swd.ljdw.user.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/19
 */
@Data
@ApiModel("查询设备所属用户响应实体")
public class GetOwnerListResDto {
    @ApiModelProperty("企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
    @ApiModelProperty("企业名称")
    private String entName;
    @ApiModelProperty("超管成员id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long employeeId;
    @ApiModelProperty("登录名")
    private String userName;
    @ApiModelProperty("联系人")
    private String nickName;
    @ApiModelProperty("电话")
    private String phone;
}
