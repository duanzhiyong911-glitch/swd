package com.swd.ljdw.user.entity.pojo.query;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;

/**
 * 轨迹分享
 */
public class HistoryShareReq extends CommonBaseReq {
	/** 分享序列号 */
	@ApiModelProperty(value = "分享序列号")
	private String shareNO;

	@ApiModelProperty(value = "目标用户ID")
	private Long targetUserId;

	/** 分享名称 */
	@ApiModelProperty(value = "分享名称")
	private String name;

	/** 车辆id */
	@ApiModelProperty(value = "车辆ID")
	private Long carId;

	/**分享状态*/
	@ApiModelProperty(value = "分享状态")
	private Integer shareState;

	@ApiModelProperty(value = "导出类型")
	private Integer exportType;



	public String getShareNO() {
		return shareNO;
	}

	public void setShareNO(String shareNO) {
		this.shareNO = shareNO;
	}

	public Long getTargetUserId() {
		return targetUserId;
	}

	public void setTargetUserId(Long targetUserId) {
		this.targetUserId = targetUserId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Long getCarId() {
		return carId;
	}

	public void setCarId(Long carId) {
		this.carId = carId;
	}

	public Integer getShareState() {
		return shareState;
	}

	public void setShareState(Integer shareState) {
		this.shareState = shareState;
	}

	public Integer getExportType() {
		if (exportType == null) {
			return 1;
		}
		return exportType;
	}

	public void setExportType(Integer exportType) {
		this.exportType = exportType;
	}
}
