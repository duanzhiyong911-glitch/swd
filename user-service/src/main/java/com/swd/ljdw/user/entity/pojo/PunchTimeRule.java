package com.swd.ljdw.user.entity.pojo;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 *
 * 
 * @author saiuna
 * @date 2021-04-01 14:51:46
 */
public class PunchTimeRule extends TimeRangePageDto implements Serializable {

	private static final long serialVersionUID = -4063397890250899329L;
	@ApiModelProperty(value = "自增pk")
	private Long ruleId;
	@ApiModelProperty(value = "设备IMEI")
	private String imei;
	@ApiModelProperty(value = "开始时间")
	private String startTime;
	@ApiModelProperty(value = "结束时间")
	private String endTime;
	@ApiModelProperty(value = "逻辑删除状态。0：正常，1：删除")
	private Boolean deleted;
	@ApiModelProperty(value = "创建时间")
	private String createTime;
	@ApiModelProperty(value = "备注")
	private String remark;


	public PunchTimeRule() {
	}

	public PunchTimeRule(String imei, Boolean deleted, String createTime, String startTime, String endTime) {
		this.imei = imei;
		this.deleted = deleted;
		this.createTime = createTime;
		this.startTime = startTime;
		this.endTime = endTime;
	}

    public Long getRuleId() {
		return ruleId;
	}

	public void setRuleId(Long ruleId) {
		this.ruleId = ruleId;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public String getStartTime() {
		return startTime;
	}

	public void setStartTime(String startTime) {
		this.startTime = startTime;
	}

	public String getEndTime() {
		return endTime;
	}

	public void setEndTime(String endTime) {
		this.endTime = endTime;
	}

	public Boolean getDeleted() {
		return deleted;
	}

	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}

	public String getCreateTime() {
		return createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("PunchTimeRule{");
		sb.append("ruleId=").append(ruleId);
		sb.append(", imei='").append(imei).append('\'');
		sb.append(", startTime='").append(startTime).append('\'');
		sb.append(", endTime='").append(endTime).append('\'');
		sb.append(", deleted=").append(deleted);
		sb.append(", createTime='").append(createTime).append('\'');
		sb.append(", remark='").append(remark).append('\'');
		sb.append('}');
		return sb.toString();
	}
}
