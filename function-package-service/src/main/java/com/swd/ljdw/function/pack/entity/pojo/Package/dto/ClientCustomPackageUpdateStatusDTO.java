package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ClientCustomPackageUpdateStatusDTO {

    @ApiModelProperty("套餐代理主键")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentConfigId;


    @ApiModelProperty("销售状态;1.上架 0.下架")
    private Integer onSale;
}
