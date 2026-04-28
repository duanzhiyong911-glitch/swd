package com.swd.ljdw.user.entity.dto.res;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class MachineFunctionResDto {

    @ApiModelProperty(value = "功能id")
    private Long functionId;

    @ApiModelProperty(value = "功能父id")
    private Long functionParentId;

    @ApiModelProperty(value = "功能名称")
    private String functionName;

}
