package com.swd.ljdw.commons.pojo.function;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 车辆
 * @author Leon 
 * 2017年8月18日 下午5:48:32
 */
@Data
@ApiModel("设备信息")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FunctionCarDto {

	@ApiModelProperty(value = "车辆id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long carId;

	@ApiModelProperty(value = "imei")
	private String imei;

	@ApiModelProperty(value = "serviceTimeOrigin")
	private String serviceTimeOrigin;

	@ApiModelProperty(value = "用户到期时间")
	private String customExpireTime;

	@ApiModelProperty("版本ID")
	private Long versionId;

}
