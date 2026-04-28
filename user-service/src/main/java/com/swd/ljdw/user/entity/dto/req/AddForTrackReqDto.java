package com.swd.ljdw.user.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotNull;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/9/27
 */
@Data
@ApiModel("添加实时轨迹分享（指定有效时长）请求实体")
public class AddForTrackReqDto {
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
     * 语言，默认为Header参数Accept-Language取值
     */
    @ApiModelProperty(value = "语言，默认为Header参数Accept-Language取值")
    private String lang;

    @ApiModelProperty(value = "appId")
    private String appId;
}
