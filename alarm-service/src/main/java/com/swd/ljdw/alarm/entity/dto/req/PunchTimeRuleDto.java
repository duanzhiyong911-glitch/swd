package com.swd.ljdw.alarm.entity.dto.req;


import com.swd.ljdw.alarm.entity.po.PunchTimeRule;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

public class PunchTimeRuleDto {

	@ApiModelProperty(value = "自增pk")
	private Long ruleId;

	@ApiModelProperty(value = "imei列表")
	private List<String> imeis;

	@ApiModelProperty(value = "车辆id列表")
	private List<Long> carIds;

	@ApiModelProperty(value = "打卡时间规则列表")
	private List<PunchTimeRule> punchTimeRules;


	public Long getRuleId() {
		return ruleId;
	}

	public void setRuleId(Long ruleId) {
		this.ruleId = ruleId;
	}

	public List<String> getImeis() {
		return imeis;
	}

	public void setImeis(List<String> imeis) {
		this.imeis = imeis;
	}

	public List<Long> getCarIds() {
		return carIds;
	}

	public void setCarIds(List<Long> carIds) {
		this.carIds = carIds;
	}

	public List<PunchTimeRule> getPunchTimeRules() {
		return punchTimeRules;
	}

	public void setPunchTimeRules(List<PunchTimeRule> punchTimeRules) {
		this.punchTimeRules = punchTimeRules;
	}
}
