package com.swd.ljdw.device.entity.po;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.device.entity.pojo.CarChangeInfoDto;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 *
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Data
@ToString
public class CarSale implements Serializable {
	private static final long serialVersionUID = 1L;

	@JsonSerialize(using = ToStringSerializer.class)
	private Long saleId;

	private Integer saleCount;
	/**
	 * 操作者编号
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	private Long operateEntId;
	/**
	 * 操作者账号
	 */
	private String operateEntName;
	@JsonSerialize(using = ToStringSerializer.class)
	private Long operateEmployeeId;
	/**
	 * 操作者名
	 */
	private String operateEmployeeName;
	/**
	 * 目标用户
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	private Long targetEntId;
	/**
	 * 买家名
	 */
	private String targetEntName;
	/**
	 * 创建时间
	 */
	private String createTime;

	private String remark;

	private List<CarChangeInfoDto> cars;
}
