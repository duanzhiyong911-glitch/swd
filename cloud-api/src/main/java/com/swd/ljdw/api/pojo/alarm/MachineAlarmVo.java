package com.swd.ljdw.api.pojo.alarm;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author LSY
 * @since 2023/8/18
 */
@Data
@Schema (name = "MachineAlarmVo", description = "车辆警告VO")
public class MachineAlarmVo {

	/**
	 * 车辆id
	 */
	@Schema (description = "车辆Id", example = "1", type = "Long")
	private Long carId;
	/**
	 * 告警类型
	 */
	@Schema (description = "告警类型", example = "1", type = "String")
	private Integer alarmType;
	/**
	 * 告警时间
	 */
	@Schema (description = "告警时间", example = "2024-01-01 00:00:00", type = "Date", format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date alarmTime;

	/**
	 * 定位时间
	 */
	@Schema (description = "定位时间", example = "2024-01-01 00:00:00", type = "Date", format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date pointTime;

	/**
	 * 速度
	 */
	@Schema (description = "速度", example = "1", type = "Integer")
	private Integer speed;
	/**
	 * 方向
	 */
	@Schema (description = "方向", example = "1", type = "Integer")
	private Integer dir;
	/**
	 * 定位方式
	 */
	@Schema (description = "定位方式", example = "1", type = "Integer")
	private Integer pointType;
	/**
	 * 经度
	 */
	@Schema (description = "经度", example = "1", type = "Double")
	private Double lon;
	/**
	 * 纬度
	 */
	@Schema (description = "纬度", example = "1", type = "Double")
	private Double lat;
	/**
	 * 备注
	 */
	@Schema (description = "备注", example = "1", type = "String")
	private String remark;

	@Schema(description = "staTime",example ="2024-01-01 00:00:00",type = "Date", format = "yyyy-MM-dd HH:mm:ss")
	private Date staTime;
	/**
	 * 附件批次id
	 */
	@Schema (description = "附件批次id", example = "1", type = "String")
	private String attachmentBatchId;

	/**
	 * 状态
	 */
	@Schema (description = "状态;0:未删除;1:已删除", example = "1", type = "Integer")
	private Integer status;

	/**
	 * 校验经度
	 */
	@Schema (description = "校验经度", example = "1", type = "Double")
	private Double lonc;

	/**
	 * 校验纬度
	 */
	@Schema (description = "校验纬度", example = "1", type = "Double")
	private Double latc;

	/**
	 * 附件批次
	 */
	@Schema (name = "AttachmentBatchVo", description = "附件批次VO", implementation = AttachmentBatchVo.class)
	private AttachmentBatchVo attachmentBatch;

	/**
	 * 设备名称
	 */
	@Schema (description = "设备名称", example = "1", type = "String")
	private String machineName;

	@Schema (description = "用户名称", example = "1", type = "String")
	private String userName;

	@ArraySchema (schema = @Schema (implementation = AttachmentVo.class, name = "List<AttachmentVo>", description = "附件列表"))
	private List<AttachmentVo> attachmentList;
}

