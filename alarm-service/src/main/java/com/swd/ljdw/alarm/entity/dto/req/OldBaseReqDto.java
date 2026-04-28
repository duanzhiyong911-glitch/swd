package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 旧基础参数
 *
 * @author icxx
 * @version 1.0
 * @since 2022 -11-15 15:52:30
 */
@Data
@ApiModel(value="OldBaseReqDto", description="基础查询DTO")
public class OldBaseReqDto {

    /**
     * 数量
     */
    @ApiModelProperty(value = "行数",required = true)
    private Integer pageSize = 20;

    /**
     * 页码
     */
    @ApiModelProperty(value = "页码",required = true)
    private Integer pageIndex = 1;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间")
    private String startTime;

    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间")
    private String endTime;

    /**
     * 偏移量
     */
    @ApiModelProperty(value = "偏移量")
    private Integer offset;

    public Integer getOffset() {
        return (pageIndex - 1) * pageSize;
    }
}
