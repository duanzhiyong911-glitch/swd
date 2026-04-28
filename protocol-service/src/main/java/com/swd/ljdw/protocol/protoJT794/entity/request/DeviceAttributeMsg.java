package com.swd.ljdw.protocol.protoJT794.entity.request;

import com.swd.ljdw.protocol.pojo.WifiInfo;
import com.swd.ljdw.protocol.protoJT794.entity.PackageData;
import lombok.Data;

/**
 * 终端属性消息
 * @author admin
 */
@Data
public class DeviceAttributeMsg {
	private PackageData pkgData;

	private String imei;
	/**
	 * 终端SIM卡ICCID
	 */
	private String ICCID;
}
