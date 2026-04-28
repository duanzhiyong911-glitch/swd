package com.swd.ljdw.device.service.statistical;

import cn.hutool.core.map.MapUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.device.config.IotLinkProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @description:
 * @author: yanliang
 * @create: 2025-07-28 15:45
 **/

@Slf4j
@Service
public class RemoteServiceImpl implements RemoteService {

	@Resource
	private IotLinkProperties iotLinkProperties;

	@Override
	public List<String> getDataUsageIccIds (List<String> iccIds, Date month) {

		return remoteRequest(iccIds,month);
	}

	private  List<String> remoteRequest (List<String> iccIds, Date dateTime) {

		Map<String, Object> params = new HashMap<>();
		params.put("iccIds", iccIds);
		params.put("yearMonth", dateTime);
		String token = getToken();
		if (StringUtils.isBlank(token)) {
			log.info("token获取为空");
			return Collections.emptyList();
		}
		try {
			String body = HttpRequest
					.post(iotLinkProperties.getGetDataUsageUrl())
					.body(JSON.toJSONString(params))
					.header("token", token)
					.execute()
					.body();
			if(Objects.nonNull(body)){
				Object data = JSONObject.parseObject(body).get("data");
				Object iccIdList = JSONObject.parseObject(JSON.toJSONString(data)).get("iccIds");
				return JSON.parseArray(JSON.toJSONString(iccIdList), String.class);
			}
		}catch (Exception e) {
			log.info("mau统计 请求获取iccid异常{}", e.getMessage(), e);
		}
		return Collections.emptyList();
	}

	public String getToken () {
		Map<String, Object> params = new HashMap<>();
		params.put("loginName", iotLinkProperties.getLoginName());
		params.put("passWord", iotLinkProperties.getPassword());
		params.put("lang", "zh-CN");
		String paramStr = MapUtil.join(params, "&", "=");
		String url = iotLinkProperties.getLoginUrl() + "?" + paramStr;
		try {
			String body = HttpRequest.get(url).execute().body();
			if (StringUtils.isNotBlank(body)) {
				Object data = JSONObject.parseObject(body).get("data");
				return JSONObject.parseObject(JSON.toJSONString(data)).get("token").toString();
			}
		}
		catch (Exception e) {
			log.info("mau统计 请求获取token异常{}", e.getMessage(), e);
		}
		return null;
	}
}
