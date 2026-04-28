package com.swd.ljdw.device.entity.po;

import lombok.Data;
import org.springframework.data.annotation.Id;

/**
 * @author admin
 */
@Data
public class CarCustomExpireTimeLog {
	@Id
	private Integer id;
	private String imei;
	private Long carId;
	private String machineName;
	private String nickName;
	private String userName;
	private Long fkId;
	private Integer fkIdType;
	private String editRemark;
	private String oldCustomExpireTime;
	private String newCustomExpireTime;
	private String createTime;
}
