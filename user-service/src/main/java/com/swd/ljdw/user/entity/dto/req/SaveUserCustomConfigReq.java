package com.swd.ljdw.user.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 保存用户自定义列表配置
 * @author: yanliang
 * @create: 2026-01-15 18:31
 **/
@Data
@ApiModel(value = "SaveUserCustomConfigReq", description = "保存用户自定义列表配置")
public class SaveUserCustomConfigReq {

	@ApiModelProperty (value = "模块类型，1：监控列表，2：监控地图,3:工具浮窗")
	private Integer moduleType;

	@ApiModelProperty (value = "默认字段列表,用;拼接,字段拼接顺序代表展示顺序")
	private String sensor;

	@ApiModelProperty (value = "开启配置字段列表,用;拼接,字段拼接顺序代表展示顺序")
	private String openSensor;

}
