package com.swd.ljdw.function.pack.entity.vo.version;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本设备类型")
public class VersionMachineTypeVO {

    @ApiModelProperty(value = "设备类型id")
    private Integer machineTypeId;

    @ApiModelProperty(value = "版本id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long versionId;

    @ApiModelProperty(value = "设备类型名称")
    private String machineTypeName;


}