package com.swd.ljdw.user.entity.pojo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

/**
 * GeoKey用户绑定
 * @author Leon 
 * 2018年12月13日 下午9:01:00
 */
@Data
@ToString
public class GeoKeyUser {
	/** 用户类型 */
//	private Integer userType;
//	/** 用户id */
//	private Long userId;

	@ApiModelProperty("1.企业id 2.部门id 3.成员id 4.设备id 5.C端用户id")
	private Integer fkIdType;
	@ApiModelProperty("组织ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long fkId;
	@ApiModelProperty("组织名称")
	private String entName;
	@ApiModelProperty("geoKeyId")
	private Integer geoKeyId;
	@ApiModelProperty("绑定时间")
	private String boundTime;
	@ApiModelProperty("备注")
	private String remark;
	@ApiModelProperty("子集（1: 子集共享该key, 0 :反之）")
	private Boolean subordinate;

	/** 更新时间 */
	private String updateTime;

}
