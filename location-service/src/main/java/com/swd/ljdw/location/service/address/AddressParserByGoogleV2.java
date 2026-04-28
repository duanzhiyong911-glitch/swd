package com.swd.ljdw.location.service.address;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.location.constant.address.AddressParseEnum;
import com.swd.ljdw.location.constant.address.GoogleRespStatus;
import com.swd.ljdw.location.constant.tw.TwAddressResolutionGoogleKeyConstant;
import com.swd.ljdw.location.entity.address.AddressPosition;
import com.swd.ljdw.location.entity.google.GoogleAddressResp;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @description: Google api 解析经纬度地址
 * @author: yanliang
 * @create: 2025-04-21 11:25
 **/
@Slf4j
@Component
public class AddressParserByGoogleV2 implements AddressParser {
	@Resource
	private RedisService redisService;
	public static final String INVALID_KEY = "tw.rm.invalid.geo.key";
	private static final Long EXPIRE = 24 * 60 * 60L;

	@Override
	public String getAddress (AddressPosition position) {

		Set<String>  setList   = redisService.hkeys(INVALID_KEY);
		String       googleKey = TwAddressResolutionGoogleKeyConstant.getValidKey(setList);
		if (StringUtil.isBlank(googleKey)) {
			log.warn("台湾锐猛地址解析google key已全部失效");
			return null;
		}
		Double lon        = position.getLon();
		Double lat        = position.getLat();
		String requestUrl = String.format(AddressParseEnum.GOOGLE.getFormatRequestUrl(), lat, lon, googleKey);
		String address    = GoogleRespStatus.getDefaultDesc();
		try {
			GoogleAddressResp resp = sendGetRequest(requestUrl);
			if (Objects.isNull(resp)) {
				return address;
			}

			if (GoogleRespStatus.success(resp.getStatus()) && ! resp.getResults().isEmpty()) {
				address = resp.getResults().getJSONObject(0).getString("formatted_address");
			} else {
				address = GoogleRespStatus.getRespDescByStatus(resp.getStatus());
			}
			//响应码是否是需要重试的status,换一个key重试
			if (GoogleRespStatus.isNeedRetryStatus(resp.getStatus())) {
				redisService.hsetWithExpire(INVALID_KEY, googleKey, address, 1L, TimeUnit.DAYS);
				setList.add(googleKey);
				googleKey  = TwAddressResolutionGoogleKeyConstant.getValidKey(setList);
				requestUrl = String.format(AddressParseEnum.GOOGLE.getFormatRequestUrl(), lat, lon, googleKey);
				GoogleAddressResp retry = sendGetRequest(requestUrl);
				if (Objects.isNull(retry)) {
					return address;
				}

				if (GoogleRespStatus.success(retry.getStatus()) && ! retry.getResults().isEmpty()) {
					address = retry.getResults().getJSONObject(0).getString("formatted_address");
				} else {
					address = GoogleRespStatus.getRespDescByStatus(resp.getStatus());
				}
				if(GoogleRespStatus.isNeedRetryStatus(retry.getStatus())){
					redisService.hsetWithExpire(INVALID_KEY, googleKey, address, 1L, TimeUnit.DAYS);
				}
			}
		}
		catch (Exception e) {
			log.error("调用谷歌接口解析地址异常url:{}", requestUrl, e);
		}
		return address;
	}

	private static GoogleAddressResp sendGetRequest (String requestUrl) {

		String body = HttpRequest.get(requestUrl).timeout(3000).execute().body();
		if (Objects.nonNull(body)) {
			return JSON.parseObject(body, GoogleAddressResp.class);
		}
		return null;
	}

	@Override
	public void afterPropertiesSet () {
		AddressParserFactory.registerAddressParser(AddressParseEnum.GOOGLE.getPlatformType(), this);
	}

}
