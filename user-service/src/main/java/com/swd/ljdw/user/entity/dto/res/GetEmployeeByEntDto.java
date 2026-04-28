package com.swd.ljdw.user.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/5/16
 */
@Data
@ApiModel("企业成员响应实体")
public class GetEmployeeByEntDto {
    @ApiModelProperty("成员id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long employeeId;
    @ApiModelProperty("姓名")
    private String nickName;
    @ApiModelProperty("账号")
    private String userName;
}
