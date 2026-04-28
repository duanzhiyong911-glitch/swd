package com.swd.ljdw.device.entity.pojo.vo;

import com.swd.ljdw.device.entity.pojo.query.OldBaseReqVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * 电子围栏
 *
 * @author icxx
 * @version 1.0
 * @since 2022 -11-15 14:58:21
 */
@ApiModel(value="CarFenceVo", description="电子围栏VO")
public class CarFenceVo extends OldBaseReqVO {

	/**
	 * 车辆电子围栏id
	 */
	@ApiModelProperty(value = "车辆id")
	private Long carFenceId;

	/**
	 * 创建用户id
	 */
	@ApiModelProperty(value = "创建用户id")
	private Long userId;

	/**
	 * The User type.
	 */
	@ApiModelProperty(value = "用户类型")
	private Integer userType;

	/**
	 * 围栏类型 0 : 圆形； 1: 多边形； 2： 行政区域
	 */
	@ApiModelProperty(value = "围栏类型 0 : 圆形； 1: 多边形； 2： 行政区域")
	private List<Integer> types;

	/**
	 * 版本控制， 2.3版本可获取所有类型的围栏，之前的 Android/IOS 2.2.0以及之后需携带version 2.2.0
	 */
	@ApiModelProperty(value = "版本控制， 2.3版本可获取所有类型的围栏",required = true)
	private String version;
	/**
	 * The Map type.
	 */
	@ApiModelProperty(value = "地图类型",required = true)
	private Integer mapType;
	/**
	 * The Car id.
	 */
	@ApiModelProperty(value = "车辆id")
	private Long carId;
	/**
	 * 围栏类型0仅用于车辆绑定；1对账号下管理的所有设备(包括子账号设备)有效
	 */
	@ApiModelProperty(value = "围栏类型0仅用于车辆绑定；1对账号下管理的所有设备(包括子账号设备)有效")
	private Integer fenceType;
	/**
	 * The Name.
	 */
	@ApiModelProperty(value = "围栏名称")
	private String name;

	/**
	 * Gets car fence id.
	 *
	 * @return the car fence id
	 */
	public Long getCarFenceId() {
		return carFenceId;
	}

	/**
	 * Sets car fence id.
	 *
	 * @param carFenceId the car fence id
	 */
	public void setCarFenceId(Long carFenceId) {
		this.carFenceId = carFenceId;
	}

	/**
	 * Gets user id.
	 *
	 * @return the user id
	 */
	public Long getUserId() {
		return userId;
	}

	/**
	 * Sets user id.
	 *
	 * @param userId the user id
	 */
	public void setUserId(Long userId) {
		this.userId = userId;
	}

	/**
	 * Gets user type.
	 *
	 * @return the user type
	 */
	public Integer getUserType() {
		return userType;
	}

	/**
	 * Sets user type.
	 *
	 * @param userType the user type
	 */
	public void setUserType(Integer userType) {
		this.userType = userType;
	}

	/**
	 * Gets types.
	 *
	 * @return the types
	 */
	public List<Integer> getTypes() {
		return types;
	}

	/**
	 * Sets types.
	 *
	 * @param types the types
	 */
	public void setTypes(List<Integer> types) {
		this.types = types;
	}

	/**
	 * Gets version.
	 *
	 * @return the version
	 */
	public String getVersion() {
		return version;
	}

	/**
	 * Sets version.
	 *
	 * @param version the version
	 */
	public void setVersion(String version) {
		this.version = version;
	}

	/**
	 * Gets map type.
	 *
	 * @return the map type
	 */
	public Integer getMapType() {
		return mapType;
	}

	/**
	 * Sets map type.
	 *
	 * @param mapType the map type
	 */
	public void setMapType(Integer mapType) {
		this.mapType = mapType;
	}

	/**
	 * Gets car id.
	 *
	 * @return the car id
	 */
	public Long getCarId() {
		return carId;
	}

	/**
	 * Sets car id.
	 *
	 * @param carId the car id
	 */
	public void setCarId(Long carId) {
		this.carId = carId;
	}

	/**
	 * Gets fence type.
	 *
	 * @return the fence type
	 */
	public Integer getFenceType() {
		return fenceType;
	}

	/**
	 * Sets fence type.
	 *
	 * @param fenceType the fence type
	 */
	public void setFenceType(Integer fenceType) {
		this.fenceType = fenceType;
	}

	/**
	 * Gets name.
	 *
	 * @return the name
	 */
	public String getName() {
		return name;
	}

	/**
	 * Sets name.
	 *
	 * @param name the name
	 */
	public void setName(String name) {
		this.name = name;
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("CarFenceVo{");
		sb.append("carFenceId=").append(carFenceId);
		sb.append(", userId=").append(userId);
		sb.append(", userType=").append(userType);
		sb.append(", types=").append(types);
		sb.append(", version='").append(version).append('\'');
		sb.append(", mapType=").append(mapType);
		sb.append(", carId=").append(carId);
		sb.append(", fenceType=").append(fenceType);
		sb.append('}');
		return sb.toString();
	}
}
