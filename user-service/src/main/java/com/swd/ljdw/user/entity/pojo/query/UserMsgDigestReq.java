package com.swd.ljdw.user.entity.pojo.query;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 消息摘要表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString
public class UserMsgDigestReq extends TimeRangePageDto {
	/**
	 * 标题
	 */
	@ApiModelProperty(value = "标题")
	private String title;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private String createUTCTime;

	/**
	 * 主要种类，1 告警类型 2到期提醒 3:里程保养
	 */
	@ApiModelProperty(value = "主要种类，1 告警类型 2到期提醒 3:里程保养 6:反馈 9:设备流量信息")
	private Integer primaryKind;

	/**
	 * 次要种类，消息摘要  3-1 前100km ，3-2
	 */
	@ApiModelProperty(value = "次要种类，消息摘要  3-1 前100km ，3-2")
	private Integer minorKind;

	/**
	 * 是否已读标志
	 */
	@ApiModelProperty(value = "是否已读标志")
	private Boolean readFlag;

	/**
	 * 用户编号
	 */
	@ApiModelProperty(value = "用户编号")
	private Long fkId;

	/**
	 * 用户类型
	 */
	@ApiModelProperty(value = "用户类型")
	private Integer fkIdType;

	/**
	 * 临时类型，兼容APP和pc 的差异 ， （默认）app = 1,  pc 为2
	 */
	@ApiModelProperty(value = "临时类型，兼容APP和pc 的差异 ， （默认）app = 1,  pc 为2")
	private Integer tempType;

	public Integer getTempType() {
		if (tempType == null) {
			return 1;
		}
		return tempType == null ? 1 : tempType;
	}

}
