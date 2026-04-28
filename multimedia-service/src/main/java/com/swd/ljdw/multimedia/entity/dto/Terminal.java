package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

@Data
public class Terminal {
	
	private Integer machineTypeId;
	
	private Boolean wireless;
	
	private String imei;
	
	private String activeTime;
}
