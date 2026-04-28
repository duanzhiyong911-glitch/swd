package com.swd.ljdw.multimedia.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 录音删除dto
 * @Author ZCone
 * @Since 2023/6/14 16:35
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoiceDeletedDto {

    @ApiModelProperty(value = "车辆编号")
    private Long carId;

    @ApiModelProperty(value = "IMEI号")
    private String imei;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "页数，默认为1")
    private Integer pageIndex = 1;

    @ApiModelProperty(value = "页数大小，默认为20")
    private Integer pageSize = 20;

    @ApiModelProperty(value = "偏移量")
    private Integer offset;

    public Integer getOffset() {
        return (pageIndex - 1) * pageSize;
    }

}
