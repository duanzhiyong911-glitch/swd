package com.swd.ljdw.location.entity.dto.position;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 对账记录
 *
 * @author xqc
 * @date 2019/06/25 09:47:47
 */

@Data
@ApiModel(value="CacheGpsSitVO", description="保存传参")
public class CacheGpsSitVO implements Serializable {

    /**
     * @desc 经度
     */
    @ApiModelProperty(value = "经度")
    private String lon;

    /**
     * @desc 维度
     */
    @ApiModelProperty(value = "纬度")
    private String lat;

    /**
     * @desc 地图类型 百度 M1 ,谷歌 M2, PickPonit M3, OSM M4,腾讯 M5, MAPBOX M6,第三方缓存 M7",required=true,notes = "百度 M1 ,谷歌 M2, PickPonit M3, OSM M4,腾讯 M5, MAPBOX M6
     */
    @ApiModelProperty(value = "地图类型 地图类型 百度 M1 ,谷歌 M2, PickPonit M3, OSM M4,腾讯 M5, MAPBOX M6,第三方缓存 M7")
    private String mapType;

    /**
     * @desc 详细地址
     */
    @ApiModelProperty(value = "地址")
    private String address;

    /**
     * 来源，0为pc(默认)，1：安卓，2：ios
     */
    @ApiModelProperty(value = "来源，0：未知(默认)，1：pc，2：安卓，3：ios")
    private Integer clientType;


}
