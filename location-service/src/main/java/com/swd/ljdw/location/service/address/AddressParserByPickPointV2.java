package com.swd.ljdw.location.service.address;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.location.constant.address.AddressParseEnum;
import com.swd.ljdw.location.entity.address.AddressPosition;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @description: PickPoint api 解析经纬度地址
 * @author: yanliang
 * @create: 2025-04-21 11:28
 **/
@Slf4j
@Component
public class AddressParserByPickPointV2 implements AddressParser {

	@Override
	public String getAddress (AddressPosition position) {

		String address = "";
		if (StringUtils.isBlank(position.getGeoKey())) {
			return address;
		}
		String geoKey     = position.getGeoKey();
		Double lat        = position.getLat();
		Double lon        = position.getLon();
		String requestUrl = String.format(AddressParseEnum.PICK_POINT.getFormatRequestUrl(), geoKey, lat, lon);
		try {
			HttpResponse execute = HttpRequest.get(requestUrl).timeout(3000).execute();
			if (execute.isOk()) {
				JSONObject jsonObject = JSON.parseObject(execute.body());
				address = Objects.nonNull(jsonObject) ? jsonObject.getString("display_name") : "";
			}
		}
		catch (Exception e) {
			log.error("调用pick point接口解析地址异常,url={},lon={},lat={},geoKey={}", requestUrl, lon, lat, geoKey, e);
		}

		return address;
	}

	@Override
	public void afterPropertiesSet () {
		AddressParserFactory.registerAddressParser(AddressParseEnum.PICK_POINT.getPlatformType(), this);
	}
}
