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
@ApiModel("转移记录")
public class CarTransferResDto {
    /**
     * 批次号
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("转移id")
    private Long transferId;
    /**
     * 转移数量
     */
    @ApiModelProperty("转移数量")
    private Integer transferCount;
    /**
     * 操作者编号
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("操作客户id")
    private Long operateEntId;
    /**
     * 操作者名
     */
    @ApiModelProperty("操作客户名称")
    private String operateEntName;
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("操作账号id")
    private Long operateEmployeeId;

    @ApiModelProperty("操作账号名称")
    private String operateEmployeeName;

    /**
     * 目标用户
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("目标客户id")
    private Long targetEntId;
    /**
     * 目标用户名
     */
    @ApiModelProperty("目标客户名称")
    private String targetEntName;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private String createTime;
}
