package com.swd.ljdw.device.entity.po;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.pojo.CarChangeInfoDto;
import lombok.Data;
import lombok.ToString;
import java.io.Serializable;
import java.util.List;

/**
 *
 * 车辆转移
 * @author saiuna
 * @date 2021-01-22 20:33:20
 */
@Data
@ToString
public class CarTransfer implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 批次号
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	private Long transferId;
	/**
	 * 转移数量
	 */
	private Integer transferCount;
	/**
	 * 操作者编号
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	private Long operateEntId;
	/**
	 * 操作者名
	 */
	private String operateEntName;
	@JsonSerialize(using = ToStringSerializer.class)
	private Long operateEmployeeId;

	private String operateEmployeeName;

	/**
	 * 目标用户
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	private Long targetEntId;
	/**
	 * 目标用户名
	 */
	private String targetEntName;

	/**
	 * 创建时间
	 */
	private String createTime;

	private List<CarChangeInfoDto> cars;
}
