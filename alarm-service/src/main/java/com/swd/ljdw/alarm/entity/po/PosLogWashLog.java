package com.swd.ljdw.alarm.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

/**
 * POS日志清洗记录
 * @author AI Assistant
 * 2025年1月20日
 */
@Data
@ToString
@TableName("pos_log_wash_log")
public class PosLogWashLog {

	@ApiModelProperty(value = "主键id")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	@ApiModelProperty(value = "imei")
	@TableField("imei")
	private String imei;

	@ApiModelProperty(value = "状态 0 未完成，1 已完成")
	@TableField("status")
	private Integer status;

	@ApiModelProperty(value = "更新时间")
	@TableField("update_time")
	private String updateTime;

	@ApiModelProperty(value = "元数据数")
	@TableField("src_pos_count")
	private Integer srcPosCount;

	@ApiModelProperty(value = "入库数据数")
	@TableField("insert_pos_count")
	private Integer insertPosCount;

	@ApiModelProperty(value = "最后补偿点位时间")
	@TableField("last_pos_pointdt")
	private String lastPosPointdt;

}
