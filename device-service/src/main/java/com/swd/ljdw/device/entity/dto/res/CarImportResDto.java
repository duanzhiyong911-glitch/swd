package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/5/6
 */
@Data
@ApiModel("导入记录")
public class CarImportResDto {
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("导入id")
    private Long importId;
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("操作客户id")
    private Long operateEntId;
    @ApiModelProperty("操作客户名称")
    private String operateEntName;
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("操作成员id")
    private Long operateEmployeeId;
    @ApiModelProperty("操作成员名称")
    private String operateEmployeeName;
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("目标客户id")
    private Long targetEntId;
    @ApiModelProperty("目标客户名称")
    private String targetEntName;

    @ApiModelProperty("功能包类型")
    private Integer funcPackType;
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("功能包id")
    private Long funcPackId;
    @ApiModelProperty("功能包名称")
    private String funcPackName;
    @ApiModelProperty("功能包版本类型")
    private Integer packVersion;
    @ApiModelProperty("续费周期:1.终生 0.一年")
    private Integer lifetime;

    @ApiModelProperty("导入数量")
    private Integer importCount;

    @ApiModelProperty("导入时间")
    private String createTime;
}
