package com.swd.ljdw.user.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @description: 用户自定义字段配置以及默认字段数据
 * @author: yanliang
 * @create: 2026-01-15 10:18
 **/
@Data
@Accessors(chain = true)
@ApiModel(description = "用户自定义字段配置以及默认字段数据")
public class UserCustomAndDefaultConfig {

	@ApiModelProperty (value = "模块类型，1：监控列表，2：监控地图,3:工具浮窗")
	private Integer moduleType;

	@ApiModelProperty (value = "用户自定义字段配置")
	private UserCustomFieldConfigRes userConfig;

	@ApiModelProperty (value = "传感器默认字段列表")
	private List<CustomFieldDictRes.CustomFieldDictInnerRes> defaultConfig;

}
