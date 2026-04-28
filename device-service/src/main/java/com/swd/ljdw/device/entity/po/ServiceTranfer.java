package com.swd.ljdw.device.entity.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


/**
 * @author admin
 */
@Data
@ApiModel("获取服务转移详情")
public class ServiceTranfer implements Serializable {

	private static final long serialVersionUID = -3460439784779563242L;

	@ApiModelProperty("转移ID")
	private Long transferId;

	@ApiModelProperty("操作者")
	private Long userId;

	@ApiModelProperty("操作人名称")
	private String name;

	@ApiModelProperty("源imei")
	private String sourceImei;

	@ApiModelProperty("旧imei用户到期时间")
	private String sourceCustomExpireTime;

	@ApiModelProperty("旧imei服务到期时间")
	private String sourceServiceTime;

	@ApiModelProperty("目标imei")
	private String targetImei;

	@ApiModelProperty("目标imei用户到期时间")
	private String targetCustomExpireTime;

	@ApiModelProperty("新imei服务到期时间")
	private String targetServiceTime;

	@ApiModelProperty("imei 链路,  源  + 目标， 以逗号隔开")
	private String fullImei;

	@ApiModelProperty("创建时间")
	private String createTime;

	@ApiModelProperty("备注")
	private String remark;

	public ServiceTranfer() {
	}

	public ServiceTranfer(Long userId, String name, String createTime, String remark) {
		this.userId = userId;
		this.name = name;
		this.createTime = createTime;
		this.remark = remark;
	}
}
