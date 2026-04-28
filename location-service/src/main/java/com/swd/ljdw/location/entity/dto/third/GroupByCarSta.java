package com.swd.ljdw.location.entity.dto.third;

import lombok.*;
import lombok.experimental.Accessors;

/**
 * 统计总览数据
 * @author Leon 
 * 2017年10月29日 下午4:28:55
 */
@Data
@Builder
@Accessors(chain = true)
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class GroupByCarSta {
	/** imei */
	private String imei;
	/** 里程数 */
	private Integer mileage;
	/** 停留次数 */
	private Integer stopCount;
	/** 超速次数 */
	private Integer overSpeedCount;
}
