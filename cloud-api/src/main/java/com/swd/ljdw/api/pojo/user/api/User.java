package com.swd.ljdw.api.pojo.user.api;

import com.alibaba.fastjson.annotation.JSONField;
import com.swd.ljdw.commons.pojo.UserFic;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;


/**
 * 用户表
 * @author Leon
 * 2017年8月18日 上午9:59:23
 */
public class User implements Serializable {

	private static final long serialVersionUID = 1L;

	/** 用户id */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/** 父id */
	@ApiModelProperty(value = "父id")
	private Long parentId;
	/** 用户类型 (0:管理员, 1:经销商, 2:用户, 3:物流用户, 4:租赁用户, 5:车辆用户, 6:风控用户, 7:汽车金融用户, 8:C端服务商, 9:C端手机用户, 999:虚拟用户,11车队用户) */
	// web-api/src/main/java/com/swd/ljdw/web/constant/UserConstant.java
	@ApiModelProperty(value = "用户类型 (0:管理员, 1:经销商, 2:用户, 3:物流用户, 4:租赁用户, 5:车辆用户, 6:风控用户, 7:汽车金融用户, 8:C端服务商, 9:C端手机用户, ,11车队用户，999:虚拟用户)")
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

	@ApiModelProperty(value = "时间制,0.24小时制  1.12小时制")
	private String timeScale;

	@ApiModelProperty("企业id")
	private Long entId;

	@ApiModelProperty(value = "组织类型")
	private Integer objectType;

	public String getMapStatus() {
		return mapStatus;
	}

	public void setMapStatus(String mapStatus) {
		this.mapStatus = mapStatus;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Long getParentId() {
		return parentId;
	}

	public void setParentId(Long parentId) {
		this.parentId = parentId;
	}

	public Integer getUserType() {
		return userType;
	}

	public void setUserType(Integer userType) {
		this.userType = userType;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getJoinTime() {
		return joinTime;
	}

	public void setJoinTime(String joinTime) {
		this.joinTime = joinTime;
	}

	public String getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(String updateTime) {
		this.updateTime = updateTime;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getLinkMan() {
		return linkMan;
	}

	public void setLinkMan(String linkMan) {
		this.linkMan = linkMan;
	}

	public String getLinkPhone() {
		return linkPhone;
	}

	public void setLinkPhone(String linkPhone) {
		this.linkPhone = linkPhone;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getImageURL() {
		return imageURL;
	}

	public void setImageURL(String imageURL) {
		this.imageURL = imageURL;
	}

	public String getRechargeURL() {
		return rechargeURL;
	}

	public void setRechargeURL(String rechargeURL) {
		this.rechargeURL = rechargeURL;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public Integer getTimeZoneSecond() {
		return timeZoneSecond;
	}

	public void setTimeZoneSecond(Integer timeZoneSecond) {
		this.timeZoneSecond = timeZoneSecond;
	}

	public String getLang() {
		return lang;
	}

	public void setLang(String lang) {
		this.lang = lang;
	}

	public Boolean getSubAlarm() {
		return subAlarm;
	}

	public void setSubAlarm(Boolean subAlarm) {
		this.subAlarm = subAlarm;
	}

	public Boolean getMajor() {
		return major;
	}

	public void setMajor(Boolean major) {
		this.major = major;
	}

	public UserFic getUserFic() {
		return userFic;
	}

	public void setUserFic(UserFic userFic) {
		this.userFic = userFic;
	}



	public Integer getUserFicId() {
		return userFicId;
	}

	public void setUserFicId(Integer userFicId) {
		this.userFicId = userFicId;
	}

	public List<Long> getRoleIds() {
		return roleIds;
	}

	public void setRoleIds(List<Long> roleIds) {
		this.roleIds = roleIds;
	}


	public String getMobileNumbers() {
		return mobileNumbers;
	}

	public void setMobileNumbers(String mobileNumbers) {
		this.mobileNumbers = mobileNumbers;
	}

	public String getPostcode() {
		return postcode;
	}

	public void setPostcode(String postcode) {
		this.postcode = postcode;
	}

	/***
	 * 默认为true
	 * @return
	 */
	public Boolean getAvailable() {
		return available == null ? Boolean.TRUE : available;
	}

	public void setAvailable(Boolean available) {
		this.available = available;
	}

	public Integer getAllCount() {
		return allCount;
	}

	public void setAllCount(Integer allCount) {
		this.allCount = allCount;
	}

	public Integer getUnderCount() {
		return underCount;
	}

	public void setUnderCount(Integer underCount) {
		this.underCount = underCount;
	}

	public String getParentName() {
		return parentName;
	}

	public void setParentName(String parentName) {
		this.parentName = parentName;
	}

	public String getParentLink() {
		return parentLink;
	}

	public void setParentLink(String parentLink) {
		this.parentLink = parentLink;
	}

	public String getClientType() {
		return clientType;
	}

	public void setClientType(String clientType) {
		this.clientType = clientType;
	}

	public String getIndexParentLink() {
		return indexParentLink;
	}

	public void setIndexParentLink(String indexParentLink) {
		this.indexParentLink = indexParentLink;
	}

	public Long getCarId() {
		return carId;
	}

	public void setCarId(Long carId) {
		this.carId = carId;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public Long getEntId() {
		return entId;
	}

	public void setEntId(Long entId) {
		this.entId = entId;
	}

	public Integer getObjectType() {
		return objectType;
	}

	public void setObjectType(Integer objectType) {
		this.objectType = objectType;
	}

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
				", entId='" + entId +
				", objectType='" + objectType +
				'}';
	}

	public Long getServiceUserId() {
		return serviceUserId;
	}

	public void setServiceUserId(Long serviceUserId) {
		this.serviceUserId = serviceUserId;
	}

	public void setTimeScale(String timeScale) {
		this.timeScale = timeScale;
	}

	public String getTimeScale() {
		return timeScale;
	}
}
