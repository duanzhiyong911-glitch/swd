package com.swd.ljdw.alarm.entity.dto.mid;

import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 经纬度点
 * 
 * @author Leon 2014-4-11 下午02:19:40
 */
@Data
@Builder
public class Point {
	private Double x;
	private Double y;
	/**标志位*/
	private String tag;

	public Point() {
		super();
	}

	public Point(Double x, Double y) {
		super();
		this.x = x;
		this.y = y;
	}

	public Point(Double x, Double y, String tag) {
		super();
		this.x = x;
		this.y = y;
		if (StringUtils.isBlank(tag)) {
			tag = "_";
		}
		this.tag = tag;
	}
}
