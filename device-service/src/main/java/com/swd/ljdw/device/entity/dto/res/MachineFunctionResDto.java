package com.swd.ljdw.device.entity.dto.res;


import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("型号功能信息响应实体")
public class MachineFunctionResDto {
    @ApiModelProperty(value = "功能id", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long functionId;

    @ApiModelProperty(value = "功能父id", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long functionParentId;

    @ApiModelProperty(value = "功能名称")
    private String functionName;

    @ApiModelProperty(value = "功能名称翻译编码")
    private Integer functionNameTranscode;
}
