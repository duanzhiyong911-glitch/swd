/**
 * 
 */
package com.swd.ljdw.user.entity.pojo;

/**
 *  @author gsb
 *
 * @date 2020年7月30日  
 */
public class RoleOperationLog {

	/**角色名称*/ 
	private String name;
	/**角色账号名称*/
	private String account;
	/**权限类型*/
	private Integer permissionType;
	/**ip*/
	private String ip;
	/**操作类型*/
	private String address;
	/**操作时间*/
	private String operationTime;
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getAccount() {
		return account;
	}
	public void setAccount(String account) {
		this.account = account;
	}
	public Integer getPermissionType() {
		return permissionType;
	}
	public void setPermissionType(Integer permissionType) {
		this.permissionType = permissionType;
	}
	public String getIp() {
		return ip;
	}
	public void setIp(String ip) {
		this.ip = ip;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getOperationTime() {
		return operationTime;
	}
	public void setOperationTime(String operationTime) {
		this.operationTime = operationTime;
	}
	@Override
	public String toString() {
		return "RoleOperationLog [name=" + name + ", account=" + account + ", permissionType=" + permissionType
				+ ", ip=" + ip + ", address=" + address + ", operationTime=" + operationTime + "]";
	}
	

}

