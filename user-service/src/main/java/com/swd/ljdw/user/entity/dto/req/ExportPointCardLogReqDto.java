package com.swd.ljdw.user.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.Range;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/11/26
 */
@Data
@ApiModel("导出点卡记录请求实体")
public class ExportPointCardLogReqDto {
    /** 开始时间 */
    @ApiModelProperty(value = "开始时间")
    private String startTime;
    /** 结束时间 */
    @ApiModelProperty(value = "结束时间")
    private String endTime;
    /** 日志记录归属客户id */
    @ApiModelProperty("日志记录归属客户id")
    private Long belongEntId;
    /** 目标客户id */
    @ApiModelProperty("目标客户id")
    private Long targetEntId;
    /** 点卡类型 */
    @ApiModelProperty("点卡类型")
    @Range(min = 1L, max = 4L, message = "pointCardType must be between {min} and {max}")
    private Integer pointCardType;
    /** 操作类型 */
    @ApiModelProperty("操作类型")
    @Range(min = 1L, max = 4L, message = "operaType must be between {min} and {max}")
    private Integer operaType;
    /** 收支类型 */
    @ApiModelProperty("收支类型")
    @Range(min = 0L, max = 1L, message = "type must be between {min} and {max}")
    private Integer type;
}
