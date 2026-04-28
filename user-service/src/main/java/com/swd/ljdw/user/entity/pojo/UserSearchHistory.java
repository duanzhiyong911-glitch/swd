package com.swd.ljdw.user.entity.pojo;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @description: 用户历史搜索记录
 * @author: yanliang
 * @create: 2026-01-14 13:58
 **/
@Data
@TableName ("t_user_search_history")
public class UserSearchHistory implements Serializable {

	/**
	 * 主键ID
	 */
	@ApiModelProperty (value = "主键ID")
	@TableId (value = "id", type = IdType.AUTO)
	private Long id;

	/**
	 * 用户ID
	 */
	@ApiModelProperty(value = "用户ID")
	@TableField ("ent_id")
	private Long entId;

	/**
	 * 搜索关键词（支持较长关键词）
	 */
	@ApiModelProperty(value = "搜索关键词（支持较长关键词）")
	@TableField("key_word")
	private String keyWord;


	@ApiModelProperty(value = "搜索组件 0客户搜索组件 1设备搜索组件")
	@TableField("module_type")
	private Integer moduleType;

	/**
	 * 是否收藏：0-未收藏，1-已收藏
	 */
	@ApiModelProperty(value = "是否收藏：0-未收藏，1-已收藏")
	@TableField("is_collected")
	private Integer isCollected;

	/**
	 * 搜索记录创建时间（搜索发生时间）
	 */
	@ApiModelProperty(value = "搜索记录创建时间（搜索发生时间）")
	@TableField(value = "created_time")
	private Date createdTime;

	/**
	 * 记录更新时间（收藏/删除操作触发更新）
	 */
	@ApiModelProperty(value = "记录更新时间（收藏/删除操作触发更新）")
	@TableField(value = "updated_time")
	private Date updatedTime;

	/**
	 * 收藏时间
	 */
	@ApiModelProperty(value = "收藏时间")
	@TableField(value = "collected_time")
	private Date collectedTime;

}
