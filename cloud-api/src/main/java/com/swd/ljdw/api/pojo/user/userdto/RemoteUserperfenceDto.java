/**
 * 
 */
package com.swd.ljdw.api.pojo.user.userdto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**用户偏好设置
 *  @author gsb
 *
 * @date 2020年4月8日  
 */
@ApiModel(description = "用户偏好设置")
public class RemoteUserperfenceDto {

	@ApiModelProperty(value = "用户id", required = true)
	private Long userId;

	@ApiModelProperty(value = "用户名", required = true)
	private String userName;

	@ApiModelProperty(value = "偏好设置字符串", required = true)
	private String perfenceString;

	@ApiModelProperty(value = "偏好设置Id", required = true)
	private Long perfenceId;

	public Long getUserId() {
		return userId;
	}
	public void setUserId(Long userId) {
		this.userId = userId;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getPerfenceString() {
		return perfenceString;
	}
	public void setPerfenceString(String perfenceString) {
		this.perfenceString = perfenceString;
	}
	public Long getPerfenceId() {
		return perfenceId;
	}
	public void setPerfenceId(Long perfenceId) {
		this.perfenceId = perfenceId;
	}
	@Override
	public String toString() {
		return "Userperfence [userId=" + userId + ", userName=" + userName + ", perfenceString=" + perfenceString
				+ ", perfenceId=" + perfenceId + "]";
	}
	
}
