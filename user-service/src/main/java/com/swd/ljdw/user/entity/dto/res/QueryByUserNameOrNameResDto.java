package com.swd.ljdw.user.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/5/15
 */
@Data
@ApiModel("根据组织部门名或者登录名查询响应实体")
public class QueryByUserNameOrNameResDto {
    @ApiModelProperty("id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @ApiModelProperty("名称")
    private String name;
    @ApiModelProperty("管理员账号")
    private String userName;
}
