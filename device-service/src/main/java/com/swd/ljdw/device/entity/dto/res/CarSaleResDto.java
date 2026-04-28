package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/5/7
 */
@Data
@ApiModel("销售记录响应实体")
public class CarSaleResDto {
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("批次id")
    private Long saleId;

    @ApiModelProperty("销售数量")
    private Integer saleCount;
    /**
     * 操作者编号
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("操作客户id")
    private Long operateEntId;
    /**
     * 操作者账号
     */
    @ApiModelProperty("操作客户名称")
    private String operateEntName;
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("操作成员id")
    private Long operateEmployeeId;
    /**
     * 操作者名
     */
    @ApiModelProperty("操作成员名称")
    private String operateEmployeeName;
    /**
     * 目标用户
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("目标客户id")
    private Long targetEntId;
    /**
     * 买家名
     */
    @ApiModelProperty("目标客户名称")
    private String targetEntName;
    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private String createTime;

    @ApiModelProperty("备注")
    private String remark;
}
