package com.swd.ljdw.user.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/11/26
 */
@Data
@ApiModel("点卡信息响应实体")
public class PointCardResDto {
    @ApiModelProperty(value = "客户id", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
    @ApiModelProperty("一年导入点数量")
    private Integer annualImportCount;
    @ApiModelProperty("终身导入点数量")
    private Integer lifeImportCount;
    @ApiModelProperty("一年续费卡数量")
    private Integer annualRenewCardCount;
    @ApiModelProperty("终身续费卡数量")
    private Integer lifeRenewCardCount;
    @ApiModelProperty("创建时间")
    private String createTime;
    @ApiModelProperty("更新时间")
    private String updateTime;
}
