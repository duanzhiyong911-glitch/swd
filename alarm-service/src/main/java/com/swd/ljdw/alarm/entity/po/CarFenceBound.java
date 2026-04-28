package com.swd.ljdw.alarm.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 电子围栏车辆绑定
 * @author Leon 
 * 2018年8月8日 下午9:48:40
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("tCarFenceBound")
public class CarFenceBound {
	/** 电子围栏id */
	@TableField("carFenceId")
	private Long carFenceId;
	/** 车辆id */
	@TableField("carId")
	private Long carId;

}
