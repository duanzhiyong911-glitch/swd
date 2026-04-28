package com.swd.ljdw.user.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.Range;
import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author LSY
 * @since 2024/11/26
 */
@Data
@ApiModel("获取点卡日志请求实体")
@EqualsAndHashCode(callSuper = true)
public class QueryPointCardLogReqDto extends TimeRangePageDto {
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
