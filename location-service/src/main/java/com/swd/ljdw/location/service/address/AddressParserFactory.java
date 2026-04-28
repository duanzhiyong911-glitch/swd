package com.swd.ljdw.location.service.address;


import com.swd.ljdw.location.entity.address.AddressPosition;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @description: 地址解析静态工厂
 * @author: yanliang
 * @create: 2025-04-21 11:05
 **/


public class AddressParserFactory {

	private AddressParserFactory() {
	}

	private static final Map<Integer, AddressParser> ADDRESS_PARSER_MAP = new HashMap<>();

	/**
	 * 向工厂注册解析器
	 *
	 * @param platformType 平台类型 参考枚举AddrParsePlatformConstant
	 * @param parser       解析器对象
	 */
	protected static void registerAddressParser (Integer platformType, AddressParser parser) {

		ADDRESS_PARSER_MAP.putIfAbsent(platformType, parser);
	}

	/**
	 * 根据平台类型实现对应 地址解析
	 *
	 * @param position     地址信息
	 * @param platformType 平台类型 参考枚举AddrParsePlatformConstant
	 * @return gps对应地址信息
	 */
	public static String getAddressByPlatformType (AddressPosition position, Integer platformType) {

		AddressParser addressParser = ADDRESS_PARSER_MAP.get(platformType);
		if (Objects.nonNull(addressParser)) {
			return addressParser.getAddress(position);
		}
		return null;
	}
}
