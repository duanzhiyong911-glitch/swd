package com.swd.ljdw.location.controller;

import cn.hutool.http.HttpUtil;
import com.swd.ljdw.api.feign.location.RemoteMapService;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.service.MapService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
/**
 * 地址翻译
 * 
 * @author Leon 2017年2月24日 下午5:51:05
 */
@Api("地址翻译")
@RestController
@RequestMapping(RemoteMapService.PATH)
public class MapController implements RemoteMapService {
	@Autowired
	private MapService mapService;

	@ApiOperation(value = "根据经纬度获取地址信息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "token", value = "token"),
			@ApiImplicitParam(name = "lon", value = "经度", required = true, dataType = "double", paramType = "query"),
			@ApiImplicitParam(name = "lat", value = "纬度", required = true, dataType = "double", paramType = "query") })
	@RequestMapping(value = "/getAddress",method = {RequestMethod.GET})
	public JsonResult<String> getAddress(String token, Double lon, Double lat) {
		Assert.notNull(lon, DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(lat, DetailedErrorType.PARAM_IS_NULL);
		return JsonResponseUtil.succ(mapService.getAddress(lon, lat));
	}

	@ApiOperation(value = "保存")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "lon", value = "经度", required = true, dataType = "double", paramType = "query"),
			@ApiImplicitParam(name = "lat", value = "纬度", required = true, dataType = "double", paramType = "query") })
	@PostMapping(value = "/save")
	public Object save(Double lon, Double lat, String address, String mapType) {
		Assert.notNull(lon, DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(lat, DetailedErrorType.PARAM_IS_NULL);
		return mapService.save(lon, lat, address, mapType);
	}

	@Override
	public JsonResult<String> getAddressForApi(Double lon, Double lat) {
		Assert.notNull(lon, DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(lat, DetailedErrorType.PARAM_IS_NULL);
		return JsonResponseUtil.succ(mapService.getAddress(lon, lat));
	}
}