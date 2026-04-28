package com.swd.ljdw.user.entity.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 地点分组
 * @author Leon 
 * 2019年2月18日 上午9:41:00
 */
@ApiModel(value = "地点分组对象", description = "地点分组信息")
@Data
public class PlaceGroup {
	/** 分组id */
    @ApiModelProperty(value = "分组id", example = "1")
    private Long placeGroupId;
    /** 用户id */
    @ApiModelProperty(value = "对象id", example = "1001")
    private Long objectId;
    /** 对象类型 */
    @ApiModelProperty(value = "对象类型 1.组织 2.部门 3.个人", example = "1001", allowableValues = "1,3")
    private Integer objectType;
    /** 分组名称 */
    @ApiModelProperty(value = "分组名称", example = "公司")
    private String name;
    /** 排序 */
    @ApiModelProperty(value = "排序", example = "1")
    private Integer sequence;
    /** 备注 */
    @ApiModelProperty(value = "备注", example = "这是公司分组")
    private String remark;
    /** 地点 */
	@ApiModelProperty(value = "地点列表")
	private List<Place> places = new ArrayList<>();

}
