package com.swd.ljdw.api.pojo.alarm;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "RemoteCarPathPlanAlarmDTO", description = "车辆路径信息DTO")
public class RemoteCarPathPlanAlarmDTO {

    @Schema(description = "车辆id", example = "123456",type = "Long")
    private Long carId;

    @Schema(description = "路线id", example = "123456",type = "Long")
    private Long pathPlanId;

    @Schema(description = "告警类型 73.路径规划偏离报警 74.路径规划超速报警", example = "73",type = "Integer")
    private Integer alarmType;

    @Schema(description = "地图类型 0:高德 1:百度", example = "0",type = "Integer")
    private Integer mapType;

    @Schema(description = "导出方式 0：pdf 1:excel", example = "0",type = "Integer")
    private Integer exportType;

    @Schema(description = "数量", example = "20",type = "Integer")
    private Integer pageSize = 20;

    @Schema(description = "页码", example = "1",type = "Integer")
    private Integer pageIndex = 1;

    @Schema(description = "开始时间", example = "2024-01-01 00:00:00",type = "String")
    private String startTime;

    @Schema(description = "结束时间", example = "2024-01-01 00:00:00",type = "String")
    private String endTime;

    @Schema(description = "偏移量", example = "0",type = "Integer")
    private Integer offset;

    public Integer getOffset() {
        return (pageIndex - 1) * pageSize;
    }

    public void setOffset(Integer offset) {
        this.offset = offset;
    }

}
