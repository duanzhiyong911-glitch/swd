package com.swd.ljdw.location.entity.dto.appToClient.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-获取行程记录(行程统计)入参实体
 * @Author ldy
 * @Since 2022/11/16 15:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientDistanceStaDto {
    @ApiModelProperty(value = "车辆id", required = true)
    private Long carId;
    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

    @ApiModelProperty(value = "停留时长（单位：秒）")
    private Long intervalTime;

    @ApiModelProperty(value = "里程（单位：公里）")
    private Integer mileage;

    @ApiModelProperty(value = "行驶时长（单位：分钟）")
    private Integer driveTime;

    /**数量*/
    @ApiModelProperty(value = "数量")
    private Integer rowCount = 20;

    /**页码*/
    @ApiModelProperty(value = "页码")
    private Integer pageNO = 1;

    /**开始时间*/
    @ApiModelProperty(value = "开始时间")
    private String startTime;

    /**结束时间*/
    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "offset")
    private Integer offset;

    public ToClientDistanceStaDto(Integer rowCount, Integer pageNO) {
        this.rowCount = rowCount;
        this.pageNO = pageNO;
    }


    public Integer getOffset() {
        return (pageNO - 1) * rowCount;
    }

    public void setOffset(Integer offset) {
        this.offset = offset;
    }
}
