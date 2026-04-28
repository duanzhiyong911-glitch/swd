package com.swd.ljdw.user.entity.dto.res.enterprise;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/7
 */
@Data
@ApiModel("企业列表接口响应实体")
public class EnterpriseBriefInfoResDto {
    @ApiModelProperty("企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
    @ApiModelProperty("企业名称")
    private String entName;
}
