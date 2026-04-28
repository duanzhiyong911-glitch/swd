package com.swd.ljdw.device.entity.pojo;

import com.swd.ljdw.device.util.StringUtil;
import lombok.Data;

import java.io.Serializable;

/**
 * 经纬度点
 * 
 * @author Leon 2014-4-11 下午02:19:40
 */
@Data
public class Point implements Serializable {
	private static final long serialVersionUID = 1341731659266666125L;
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
		if (StringUtil.isBlank(tag)) {
			tag = "_";
		}
		this.tag = tag;
	}
}
