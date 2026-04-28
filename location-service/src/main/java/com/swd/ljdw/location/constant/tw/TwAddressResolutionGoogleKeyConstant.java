package com.swd.ljdw.location.constant.tw;

import lombok.Getter;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @description: 台湾锐猛地址解析google key
 * @author: yanliang
 * @create: 2025-05-09 14:08
 **/
@Getter
public enum TwAddressResolutionGoogleKeyConstant {


	GEO_KEY1("AIzaSyBI-PG6Fxzf49NxeCUOrp7aLj9Q3UFdurI");
//	GEO_KEY2("AIzaSyCBuUncnqbXtPgLusWwAlYgUvaSbZAFyqY"),
//	GEO_KEY3("AIzaSyB2xbSpryWoq-RadGnMR0RCxYSLBc7NKdA");

	//---------------分割线，以上为有效key,以下为无效key

//	GEO_KEY4("AIzaSyDsVd5G4gVND7KNVvhxe2K56fHgwCBeN6I"),
//	GEO_KEY5("AIzaSyCnoyZCthkB6g9c_B6HUGR80bP0ypteyLE"),
//	GEO_KEY6("AIzaSyBdmtcC1QQNYLl7iG4NK_ktz7ptQC4pm_o"),
//	GEO_KEY7("AIzaSyD2l4COd7VWNfs-PPTBVVPj0Mtc4x0zMcA"),
//	GEO_KEY8("AIzaSyC_Z5_f0GuFZTOCdRsRXPP9w5HbYtsHJrk");

	private final String geoKey;

	TwAddressResolutionGoogleKeyConstant (String geoKey) {

		this.geoKey = geoKey;
	}

	/**
	 * 获取有效的key
	 *
	 * @param redisInvalidCacheKeys redis记录的无效key
	 * @return 返回任意一个剔除无效key后的有效key
	 */
	public static String getValidKey (Set<String> redisInvalidCacheKeys) {

		List<TwAddressResolutionGoogleKeyConstant> validKeys = Stream.of(values()).collect(Collectors.toList());
		if (CollectionUtils.isNotEmpty(redisInvalidCacheKeys)) {
			validKeys = validKeys
					.stream()
					.filter(key -> ! redisInvalidCacheKeys.contains(key.getGeoKey()))
					.collect(Collectors.toList());
		}
		if (validKeys.isEmpty()) {
			return null;
		}
		int randomIndex = ThreadLocalRandom.current().nextInt(validKeys.size());
		return validKeys.get(randomIndex).getGeoKey();
	}
}
