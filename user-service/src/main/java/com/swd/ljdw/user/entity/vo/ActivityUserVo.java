package com.swd.ljdw.user.entity.vo;

import com.alibaba.fastjson.annotation.JSONField;
import com.swd.ljdw.user.entity.pojo.UserFic;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;


/**
 * 用户表
 * @author Leon
 * 2017年8月18日 上午9:59:23
 */
@Data
@ToString
public class ActivityUserVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/** 用户id */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/** 用户类型 */
	@ApiModelProperty(value = "用户类型")
	private Integer userType;
	/** 用户姓名 */
	@ApiModelProperty(value = "用户姓名")
	private String userName;

	/** 更新时间 */
	@ApiModelProperty(value = "更新时间", example = "yyyy-MM-dd HH:mm:ss UTC+8")
	private String updateTime;
	/** 用户显示名称 */
	@ApiModelProperty(value = "用户显示名称")
	private String name;

	@ApiModelProperty(value = "企业")
	private Long entId;

	@ApiModelProperty(value = "企业类型")
	private Integer entType;

	@ApiModelProperty(value = "创建时间")
	private String createTime;


	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((userId == null) ? 0 : userId.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ActivityUserVo other = (ActivityUserVo) obj;
		if (userId == null) {
			if (other.userId != null)
				return false;
		} else if (!userId.equals(other.userId))
			return false;
		return true;
	}


}
