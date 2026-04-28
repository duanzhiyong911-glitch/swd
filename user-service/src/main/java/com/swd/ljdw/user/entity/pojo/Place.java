package com.swd.ljdw.user.entity.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotNull;

/**
 * 地点
 *
 * @author Leon
 * 2019年2月18日 上午9:43:05
 */
@ApiModel(value = "地点")
@Data
@Validated
public class Place {
    /** 地点id */
    @ApiModelProperty(value = "地点id")
    @NotNull
    private Integer placeId;
    /** 对象id */
    @ApiModelProperty(value = "对象id")
    private Long objectId;
    @ApiModelProperty(value = "对象类型", allowableValues = "1,3")
    private Integer objectType;
    /** 分组id */
    @ApiModelProperty(value = "分组id")
    private Long placeGroupId;
    /** 排序 */
    @ApiModelProperty(value = "排序, 新增不能为空")
    @NotNull
    private Integer sequence;
    /** 名称 */
    @ApiModelProperty(value = "名称, 新增不能为空")
    @NotNull
    private String name;
    /** 经度 */
    @ApiModelProperty(value = "经度, 新增不能为空")
    @NotNull
    private Double lon;
    /** 纬度 */
    @ApiModelProperty(value = "纬度, 新增不能为空")
    @NotNull
    private Double lat;
    /** 备注 */
    @ApiModelProperty(value = "备注")
    private String remark;
    /** 图标类型 */
    @ApiModelProperty(value = "图标类型")
    private Integer iconType;

    @ApiModelProperty("地图类型")
    private Integer mapType;
}
