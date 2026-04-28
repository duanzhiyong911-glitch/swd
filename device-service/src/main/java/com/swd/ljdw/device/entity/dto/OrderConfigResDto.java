package com.swd.ljdw.device.entity.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/11/23
 */
@Data
@ApiModel("指令配置视图")
public class OrderConfigResDto {
    @ApiModelProperty("指令id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long orderId;
    @ApiModelProperty("设备类型")
    private String machineType;
    @ApiModelProperty("指令类型")
    private String orderType;
    @ApiModelProperty("控制类型")
    private Integer controlType;
    @ApiModelProperty("指令名称")
    private String orderName;
    @ApiModelProperty("指令模板")
    private String orderTemplate;
    @ApiModelProperty("适配范围")
    private String clientTypes;
    @ApiModelProperty("排序")
    private Integer sort;
}
