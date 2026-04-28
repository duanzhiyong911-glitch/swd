package com.swd.ljdw.alarm.entity.dto.res;

import lombok.Data;
import org.apache.commons.codec.digest.DigestUtils;

import java.util.Objects;

/**
 * @description: 围栏绑定设备报警信息
 * @author: yanliang
 * @create: 2025-12-16 13:53
 **/
@Data
public class BoundCarFenceAlarm {

	private Long fkId;

	private Integer fkIdType;

	private Long carFenceId;

	private Integer alarmType;

	private String imei;

	private Double lat;

	private Double lon;

	private String alarmTime;

	private String pointDt;

	public String getUniqueKey () {

		StringBuilder sb = new StringBuilder();
		if (Objects.nonNull(fkId)) {
			sb.append(fkId);
		}
		if (Objects.nonNull(fkIdType)) {
			sb.append("|").append(fkIdType);
		}
		if (Objects.nonNull(carFenceId)) {
			sb.append("|").append(carFenceId);
		}
		if (Objects.nonNull(alarmType)) {
			sb.append("|").append(alarmType);
		}
		if (Objects.nonNull(imei)) {
			sb.append("|").append(imei);
		}
		if (Objects.nonNull(lat)) {
			sb.append("|").append(lat);
		}
		if (Objects.nonNull(lon)) {
			sb.append("|").append(lon);
		}
		if (Objects.nonNull(alarmTime)) {
			sb.append("|").append(alarmTime);
		}
		if (Objects.nonNull(pointDt)) {
			sb.append("|").append(pointDt);
		}
		return DigestUtils.md5Hex(sb.toString());
	}

}
