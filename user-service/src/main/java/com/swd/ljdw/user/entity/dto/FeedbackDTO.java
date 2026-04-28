package com.swd.ljdw.user.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * 反馈
 * @author Leon 
 * 2018年4月27日 下午8:06:05
 */
@Data
@ToString
public class FeedbackDTO {
	@ApiModelProperty(value = "反馈id")
	private Integer feedbackId;

	@ApiModelProperty(value = "平台（0：android, 1：ios, 2：web, 3：微信、4：m站）")
	private Integer platform;

	@ApiModelProperty(value = "用户类型")
	private Integer fkIdType;

	@ApiModelProperty(value = "用户id")
	private Long fkId;

	@ApiModelProperty(value = "反馈时间")
	private String feedbackTime;

	@ApiModelProperty(value = "处理时间")
	private String handleTime;

	@ApiModelProperty(value = "状态，0：未处理；1：处理中；2：已处理-感谢反馈；3：已处理-自定义回复")
	private Integer state;

	@ApiModelProperty(value = "标题")
	private String title;

	@ApiModelProperty(value = "手机号码")
	private String contact;

	@ApiModelProperty(value = "内容")
	private String content;

	@ApiModelProperty(value = "图片列表")
	private String imageIds;

	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "图片数组")
	private List<String> images;

	@ApiModelProperty(value = "反馈类型，0: 问题咨询, 1: 功能异常, 2: 用户体验, 3: 新功能建议, 7: 其他")
	private Integer feedType;

	@ApiModelProperty(value = "用户名")
	private String userName;

	@ApiModelProperty(value = "用户类型 0.经销商 1.服务商 2.政企  4：设备")
	private Integer entType;

}
