package com.swd.ljdw.user.entity.dto.req;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author LSY
 * @since 2024/4/1
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("分享记录列表接口请求实体")
public class GetHistoryShareListReqDto extends TimeRangePageDto {
    @ApiModelProperty("分享名称")
    private String name;
    @ApiModelProperty("归属id")
    private Long fkId;
    @ApiModelProperty(value = "开始时间",example = "2023-04-13 10:00:00")
    private String startTime;
    @ApiModelProperty(value = "结束时间",example = "2023-04-14 10:00:00")
    private String endTime;
}
