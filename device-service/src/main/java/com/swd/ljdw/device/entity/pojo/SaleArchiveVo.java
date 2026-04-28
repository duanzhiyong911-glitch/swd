package com.swd.ljdw.device.entity.pojo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author LSY
 * @since 2024/9/4
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SaleArchiveVo implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("对象id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long objectId;

    @ApiModelProperty("设备数量")
    private Integer underCount;

    @ApiModelProperty("名称")
    private String name;
}
