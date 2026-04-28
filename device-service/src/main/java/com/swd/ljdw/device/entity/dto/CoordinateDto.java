package com.swd.ljdw.device.entity.dto;

import lombok.Data;

/**
 *  @author gsb
 *
 * @date 2020年3月23日  
 */
@Data
public class CoordinateDto {
	
	/**校验后的纬度*/
	private Double latc;
	/**校验后的经度*/
	private Double lonc;
}
