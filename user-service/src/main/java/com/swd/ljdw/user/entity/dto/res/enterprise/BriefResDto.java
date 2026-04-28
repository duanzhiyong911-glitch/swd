package com.swd.ljdw.user.entity.dto.res.enterprise;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Data
@ApiModel("企业简要信息")
public class BriefResDto {
    @ApiModelProperty("企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
    @ApiModelProperty("企业名称")
    private String entName;
    @ApiModelProperty("企业类型")
    private Integer entType;
    @ApiModelProperty("企业上级链路")
    private String parentLink;
    private Long parentId;
}
