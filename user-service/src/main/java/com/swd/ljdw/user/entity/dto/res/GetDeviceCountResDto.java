package com.swd.ljdw.user.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/6/26
 */
@Data
@ApiModel("节点设备数量响应实体")
public class GetDeviceCountResDto {
    @ApiModelProperty("节点id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @ApiModelProperty("节点名称")
    private String name;
    @ApiModelProperty("父级id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;
    @ApiModelProperty("节点层级")
    private Integer level;
    @ApiModelProperty("直属设备数量")
    private Integer deviceCount;
    @ApiModelProperty("所有设备数量（包含下级）")
    private Integer allDeviceCount;
    @ApiModelProperty("是否有下级")
    private Boolean hasChild;
}
