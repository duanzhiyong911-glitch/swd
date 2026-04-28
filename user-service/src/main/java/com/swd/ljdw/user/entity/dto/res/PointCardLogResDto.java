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
@ApiModel("点卡记录响应实体")
public class PointCardLogResDto {
    @ApiModelProperty(value = "id", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long pointCardLogId;
    @ApiModelProperty(value = "日志记录归属客户id", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long belongEntId;
    @ApiModelProperty("点卡类型")
    private Integer pointCardType;
    @ApiModelProperty("操作类型")
    private Integer operaType;
    @ApiModelProperty(value = "操作成员id", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long operaEmployeeId;
    @ApiModelProperty("操作成员名称")
    private String operaEmployeeName;
    @ApiModelProperty(value = "操作客户id", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long operaEntId;
    @ApiModelProperty("操作客户名称")
    private String operaEntName;
    @ApiModelProperty(value = "目标客户id", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long targetEntId;
    @ApiModelProperty("目标客户名称")
    private String targetEntName;
    @ApiModelProperty("订单号")
    private String busTradeNo;
    @ApiModelProperty("收支类型")
    private Integer type;
    @ApiModelProperty("原点卡数量")
    private Integer oldPointCardCount;
    @ApiModelProperty("变更点卡数量")
    private Integer changePointCardCount;
    @ApiModelProperty("新点卡数量")
    private Integer newPointCardCount;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("创建时间")
    private String createTime;
}
