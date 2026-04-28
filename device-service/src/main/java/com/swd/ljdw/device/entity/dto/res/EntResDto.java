package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * 组织返回实体
 * @author Leon
 * 2017年8月18日 上午9:59:23
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntResDto {

	@ApiModelProperty(value = "组织ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long entId;
	@ApiModelProperty(value = "组织名")
	private String entName;
	@ApiModelProperty(value = "组织类型 企业类型0.经销商 1.服务商 2.政企")
	private Integer entType;
	@ApiModelProperty(value = "登录账号名称")
	private String userName;

}
