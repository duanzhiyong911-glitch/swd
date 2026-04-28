package com.swd.ljdw.api.pojo.alarm;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "RemoteCarRouteAlarmVo", description = "车辆路径信息DTO")
public class RemoteCarRouteAlarmVo {

    /** 设备名称 */
    @Schema(description = "设备名称", example = "123456",type = "String")
    private String machineName;

    /** 设备所属用户 */
    @Schema(description = "设备所属用户", example = "123456",type = "String")
    private String userName;

    /** 线路名称 */
    @Schema(description = "线路名称", example = "123456",type = "String")
    private String pathPlanName;

    @Schema(description = "报警类型", example = "0",type = "Integer")
    private Integer alarmType;

    @Schema(description = "速度", example = "0",type = "Integer")
    private Integer speed;

    @Schema(description = "方向", example = "0",type = "Integer")
    private Integer dir;

    @Schema(description = "定位方式", example = "0",type = "Integer")
    private Integer pointType;

    @Schema(description = "定位时间", example = "0",type = "String")
    private String pointTime;

    @Schema(description = "经度", example = "0",type = "Double")
    private Double lon;

    @Schema(description = "纬度", example = "0",type = "Double")
    private Double lat;

    @Schema(description = "校准经度", example = "0",type = "Double")
    private Double lonc;

    @Schema(description = "校准纬度", example = "0",type = "Double")
    private Double latc;
}
