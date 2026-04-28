package com.swd.ljdw.commons.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: yanliang
 * @create: 2026-01-28 14:30
 **/
@Getter
@AllArgsConstructor
public enum MachineTypeEnum {

	WIRED(Boolean.FALSE, 40005, "有线"),
	WIRELESS(Boolean.TRUE, 40006, "无线");

	private final Boolean type;

	private final Integer transCode;

	private final String desc;

	public static List<Integer> getTransCodeList () {

		return Arrays.stream(values()).map(MachineTypeEnum::getTransCode).collect(Collectors.toList());
	}

	public static Integer getTransCodeByType (Boolean type) {

		return Arrays
				.stream(values())
				.filter(v -> Objects.equals(v.getType(), type))
				.findFirst()
				.orElse(WIRED)
				.getTransCode();
	}
}
