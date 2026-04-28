package com.swd.ljdw.location.entity.google;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * @description: 谷歌地图api解析响应信息
 * @author: yanliang
 * @create: 2025-05-09 14:56
 **/

@Data
public class GoogleAddressResp {


	private JSONObject plus_code;

	/**
	 * 地址信息
	 */
	private JSONArray results;

	/**
	 * 状态 返回响应码 参考枚举 GoogleRespStatus
	 */
	private String status;


}
