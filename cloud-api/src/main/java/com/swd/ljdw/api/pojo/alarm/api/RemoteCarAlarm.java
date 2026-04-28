package com.swd.ljdw.api.pojo.alarm.api;

import com.swd.ljdw.api.pojo.alarm.AttachmentVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.List;

/**
 * 车辆告警
 * @author Leon 
 * 2017年10月14日 下午5:49:00
 */
@Data
@ToString
public class RemoteCarAlarm {
	@ApiModelProperty(value = "告警id")
	private String alarmId;

	@ApiModelProperty(value = "归属ID类型 1.企业id 2.部门id 3.成员id 4.设备id 5.C端用户id")
	private Integer fkIdType;

	@ApiModelProperty(value = "归属ID")
	private Long fkId;

	@ApiModelProperty(value = "车辆id")
	private Long carId;

	@ApiModelProperty(value = "设备名称")
	private String machineName;

	@ApiModelProperty(value = "告警类型")
	private Integer alarmType;

	@ApiModelProperty(value = "告警时间")
	private String alarmTime;

	@ApiModelProperty(value = "定位时间")
	private String pointTime;

	@ApiModelProperty(value = "速度")
	private Integer speed;

	//限速
	private BigDecimal speedLimit;

	@ApiModelProperty(value = "方向")
	private Integer dir;

	@ApiModelProperty(value = "定位方式")
	private Integer pointType;

	@ApiModelProperty(value = "经度")
	private Double lon;

	@ApiModelProperty(value = "纬度")
	private Double lat;

	@ApiModelProperty(value = "校准经度")
	private Double lonC;

	@ApiModelProperty(value = "校准纬度")
	private Double latC;

	@ApiModelProperty(value = "是否已经读")
	private Boolean isRead;

	@ApiModelProperty(value = "是否是新消息")
	private Boolean isNew;

	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "所属客户,废弃")
	private String userName;

	@ApiModelProperty(value = "附件批次id")
	private String attachmentBatchId;

	@ApiModelProperty(value = "报警通道id")
	private String channelId;

	@ApiModelProperty(value = "附件列表")
	private List<AttachmentVo> attachments;

	@ApiModelProperty(value = "所属客户")
	private String customName;

	@ApiModelProperty(value = "imei号")
	private String imei;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private String createTime;

	@ApiModelProperty(value = "客户端类型")
	private Integer clientType;

	@ApiModelProperty(value = "扩展字段")
	private String extData;

	@ApiModelProperty(value = "门磁号")
	private Integer doorContactNumber;

	@ApiModelProperty(value = "门名称")
	private String doorName;

}
