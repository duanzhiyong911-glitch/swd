package com.swd.ljdw.user.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author lrk
 * @date 2025/12/15
 */
@Data
@ApiModel (value = "默认自定义字段列表")
public class CustomFieldDictRes {

	@ApiModelProperty (value = "显示位置 app使用字段，pc端用不到")
	private Integer displayLocation;

	@ApiModelProperty (value = "模块类型，1：监控列表，2：监控地图,3:工具浮窗")
	private Integer moduleType;

	@ApiModelProperty (value = "默认自定义字段列表")
	private List<CustomFieldDictInnerRes> dictList;

	@Data
	@ApiModel (value = "默认自定义字段列表-字段")
	public static class CustomFieldDictInnerRes {

		@ApiModelProperty (value = "字段id（字典id）")
		private Integer id;

		@ApiModelProperty (value = "字段名称")
		private String fieldName;

		@ApiModelProperty (value = "字段描述")
		private String fieldDesc;

		@ApiModelProperty (value = "值示例")
		private String valueExample;

		@ApiModelProperty (value = "图标url")
		private String iconUrl;

	}

}
