package com.swd.ljdw.user.entity.pojo;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

/**
 * 活动公告
 * 
 * @author saiuna
 * @date 2021-05-17 16:01:42
 */
@Data
@ToString
public class ActivityRelation implements Serializable {

	private static final long serialVersionUID = 7286271724099510868L;

	/**
	 * 关联编号
	 */
	private Long relationId;
	/**
	 * $column.comments
	 */
	private Long activityId;

	/**
	 * 0 未读， 1已读
	 */
	private Boolean readFlag;
	/**
	 * 用户编号
	 */
	private Long fkId;
	/** 用户类型 */
	private Integer fkIdType;
	/** 用户显示名称 */
	private String name;
	private String title;
	private String createTime;

	public ActivityRelation() {
	}

	public ActivityRelation(Long fkId, Integer fkIdType) {
		this.fkId = fkId;
		this.fkIdType = fkIdType;
	}

	public Long getRelationId() {
		return relationId;
	}

	public void setRelationId(Long relationId) {
		this.relationId = relationId;
	}

	public ActivityRelation(Long activityId, Long fkId, Integer fkIdType, String name, String title, String createTime) {
		this.activityId = activityId;
		this.fkId = fkId;
		this.fkIdType = fkIdType;
		this.name = name;
		this.title = title;
		this.createTime = createTime;
	}

}
