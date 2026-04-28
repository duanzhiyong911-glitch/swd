package com.swd.ljdw.device.entity.po;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author admin
 */
@Data
@ToString
@EqualsAndHashCode
public class CarRemindPushRule {
	private Long carId;
	private Long fkId;
	private Integer fkIdType;
	private String emailAddress;

}
