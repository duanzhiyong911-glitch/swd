package com.swd.ljdw.device.entity.po;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.device.entity.dto.CarDto;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 导入批次
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Data
@ToString
public class CarImport implements Serializable {
	private static final long serialVersionUID = 1L;

	@JsonSerialize(using = ToStringSerializer.class)
	private Long importId;
	@JsonSerialize(using = ToStringSerializer.class)
	private Long operateEntId;
	private String operateEntName;
	@JsonSerialize(using = ToStringSerializer.class)
	private Long operateEmployeeId;
	private String operateEmployeeName;
	@JsonSerialize(using = ToStringSerializer.class)
	private Long targetEntId;
	private String targetEntName;

	private Integer funcPackType;
	@JsonSerialize(using = ToStringSerializer.class)
	private Long funcPackId;
	private String funcPackName;
	private Integer packVersion;
	private Integer lifetime;

	private Integer importCount;

	private String createTime;

	private List<CarDto> cars;

	/**
	 * 做幂等
	 */
	private String busTradeNo;
}
