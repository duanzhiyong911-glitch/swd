package com.swd.ljdw.user.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/9/27
 */
@Data
@ApiModel("添加轨迹分享（指定有效时长）请求实体")
public class AddForTrackShareReqDto {
    /**
     * 车辆id
     */
    @ApiModelProperty(required = true, value = "车辆id")
    @NotNull(message = "carId must not be null")
    private Long carId;

    /**
     * 有效期（小时）
     */
    @ApiModelProperty(required = true, value = "有效期（小时）")
    @NotNull(message = "hours must not be null")
    private Integer hours;

    /**
     * 分享名称
     */
    @ApiModelProperty(required = true, value = "分享名称")
    @NotNull(message = "name must not be null")
    private String name;

    /**
     * 时区
     */
    @ApiModelProperty(required = true, value = "时区")
    @NotNull(message = "timeZone must not be null")
    private Integer timeZone;

    /**
     * 地图类型 <br/>
     * 1 百度<br/>
     * 2 谷歌<br/>
     * 3 必应<br/>
     * 6 高德/苹果<br/>
     */
    @ApiModelProperty(required = true, value = "地图类型")
    @NotNull(message = "mapType must not be null")
    private Integer mapType;

    /**
     * 定位方式 <br/>
     * 0: 卫星定位 <br/>
     * 1：卫星定位 + LBS <br/>
     * 2：卫星定位 + LBS + WIFI <br/>
     * 3：卫星定位 + WIFI
     */
    @ApiModelProperty(required = true, value = "定位方式 0: 卫星定位 1：卫星定位 + LBS 2：卫星定位 + LBS + WIFI 3：卫星定位 + WIFI")
    @NotNull(message = "pointType must not be null")
    @Range(min = 0, max = 3, message = "pointType must be between {min} and {max}")
    private Integer pointType;

    /**
     * 停留标识 单位(分钟)
     */
    @ApiModelProperty(required = true, value = "停留标识 单位(分钟)")
    @NotNull(message = "interval must not be null")
    private Integer interval;

    /**
     * 时间格式 24小时制:0 12小时制:1
     */
    @ApiModelProperty(required = true, value = "时间格式 24小时制:0 12小时制:1")
    @NotNull(message = "timeFormat must not be null")
    @Range(min = 0, max = 1, message = "timeFormat must be between {min} and {max}")
    private Integer timeFormat;

    /**
     * 开始时间(UTC)
     */
    @ApiModelProperty(required = true, value = "开始时间(UTC)")
    @NotBlank(message = "startTime must not be blank")
    private String startTime;

    /**
     * 结束时间(UTC)
     */
    @ApiModelProperty(required = true, value = "结束时间(UTC)")
    @NotBlank(message = "endTime must not be blank")
    private String endTime;

    /**
     * 语言，默认为Header参数Accept-Language取值
     */
    @ApiModelProperty(value = "语言，默认为Header参数Accept-Language取值")
    private String lang;

    /**
     * appId
     */
    private String appId;

}
