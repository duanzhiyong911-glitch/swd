package com.swd.ljdw.user.entity.pojo;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 * 用户表
 * @author Leon
 * 2017年8月18日 上午9:59:23
 */
@Data
public class User implements Serializable {

	private static final long serialVersionUID = 1L;

	/** 用户id */
	@ApiModelProperty(value = "用户id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;
	/** 父id */
	@ApiModelProperty(value = "父id")
	private Long parentId;
	/** 用户类型 */
	@ApiModelProperty(value = "用户类型")
	private Integer userType;
	/** 用户姓名 */
	@ApiModelProperty(value = "用户姓名")
	private String userName;
	/** 密码 */
	@ApiModelProperty(value = "密码")
	@JSONField(serialize=false)
	private String password;
	/** 加入时间 */
	@ApiModelProperty(value = "加入时间", example = "yyyy-MM-dd HH:mm:ss UTC+8")
	private String joinTime;
	/** 更新时间 */
	@ApiModelProperty(value = "更新时间", example = "yyyy-MM-dd HH:mm:ss UTC+8")
	private String updateTime;
	/** 用户显示名称 */
	@ApiModelProperty(value = "用户显示名称")
	private String name;
	/** 联系人 */
	@ApiModelProperty(value = "联系人")
	private String linkMan;
	/** 联系电话 */
	@ApiModelProperty(value = "联系电话")
	private String linkPhone;
	/** 邮箱 */
	@ApiModelProperty(value = "邮箱")
	private String email;
	/** 地址 */
	@ApiModelProperty(value = "地址")
	private String address;
	/** 头像地址 */
	@ApiModelProperty(value = "头像地址")
	private String imageURL;
	/** 代理商充值链接 */
	@ApiModelProperty(value = "代理商充值链接")
	private String rechargeURL;
	/** 备注 */
	@ApiModelProperty(value = "备注")
	private String remark;
	/** token */
	@ApiModelProperty(value = "token")
	private String token;
	/**相对UTC时间秒数*/
	@ApiModelProperty(value = "相对UTC时间秒数")
	private Integer timeZoneSecond;
	/**客户端语言*/
	@ApiModelProperty(value = "客户端语言")
	private String lang;
	/**设备总数*/
	@ApiModelProperty(value = "设备总数")
	private Integer allCount;
	/**库存数量*/
	@ApiModelProperty(value = "库存数量")
	private Integer underCount;
//	/**在线数量*/
//	private Integer onlineCount;
//	/**在线数量*/
//	private Integer offlineCount;
//	/**未激活数量*/
//	private Integer notActiveCount;
//	/**过期数量*/
//	private Integer expireCount;
	/**接收子代理商车辆告警 true: 接收， false ：不接收*/
	@ApiModelProperty(value = "接收子代理商车辆告警 true: 接收， false ：不接收")
	private Boolean subAlarm;
	/**是否专业用户*/
	@ApiModelProperty(value = "是否专业用户")
	private Boolean major;
	/**虚拟账号*/
	@ApiModelProperty(value = "虚拟账号")
	private UserFic userFic;

	@ApiModelProperty(value = "虚拟用户id")
	private Integer userFicId;

	@ApiModelProperty(value = "手机号码")
	private String mobileNumbers;

	@ApiModelProperty(value = "邮政编码")
	private String postcode;

	@ApiModelProperty(value = "是否可用：1.是 0.否")
	private Boolean available;

	@ApiModelProperty(value = "父级用户名称")
	private String parentName;

	@ApiModelProperty(value = "父级链路")
	private String parentLink;

	/**
	 * 谷歌 是否可用 0可用 1不可用
	 */
	@ApiModelProperty(value = "谷歌 是否可用 0可用 1不可用")
	private String mapStatus;

	/** 角色编号*/
	@ApiModelProperty(value = "角色编号")
	private List<Long> roleIds;
	/** 客户端类型 */
	@ApiModelProperty(value = "客户端类型")
	private String clientType;

	@ApiModelProperty(value = "新-父级链路（由上往下）")
	private String indexParentLink;

	@ApiModelProperty(value = "车辆id")
	private Long carId;

	@ApiModelProperty(value = "手机设备对应的imei")
	private String imei;

	@ApiModelProperty(value = "所属服务商Id")
	private Long serviceUserId;

	@ApiModelProperty(value = "权限码")
	private String perms;

	@ApiModelProperty(value = "企业")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long entId;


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
		User other = (User) obj;
		if (userId == null) {
			if (other.userId != null)
				return false;
		} else if (!userId.equals(other.userId))
			return false;
		return true;
	}


	@Override
	public String toString() {
		return "User{" +
				"userId=" + userId +
				", parentId=" + parentId +
				", userType=" + userType +
				", userName='" + userName + '\'' +
				", password='" + password + '\'' +
				", joinTime='" + joinTime + '\'' +
				", updateTime='" + updateTime + '\'' +
				", name='" + name + '\'' +
				", linkMan='" + linkMan + '\'' +
				", linkPhone='" + linkPhone + '\'' +
				", email='" + email + '\'' +
				", address='" + address + '\'' +
				", imageURL='" + imageURL + '\'' +
				", rechargeURL='" + rechargeURL + '\'' +
				", remark='" + remark + '\'' +
				", token='" + token + '\'' +
				", timeZoneSecond=" + timeZoneSecond +
				", lang='" + lang + '\'' +
				", subAlarm=" + subAlarm +
				", major=" + major +
				", userFic=" + userFic +
				", userFicId=" + userFicId +
				", mobileNumbers='" + mobileNumbers + '\'' +
				", postcode='" + postcode + '\'' +
				", available=" + available +
				", roleIds=" + roleIds +
				", parentName=" + parentName +
				", lang='" + lang +
				", clientType='" + clientType +
				'}';
	}

	public Long getServiceUserId() {
		return serviceUserId;
	}

	public void setServiceUserId(Long serviceUserId) {
		this.serviceUserId = serviceUserId;
	}
}
