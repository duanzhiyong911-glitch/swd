package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.api.feign.location.RemoteMapService;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author LSY
 * @since 2025/2/18
 */
@Api("开放api地址翻译")
@RestController
@RequestMapping("openapi/map")
public class OpenApiMapController {
    @Autowired
    private RemoteMapService remoteMapService;

    @ApiOperation(value = "根据经纬度获取地址信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "lon", value = "经度", required = true, dataType = "double", paramType = "query"),
            @ApiImplicitParam(name = "lat", value = "纬度", required = true, dataType = "double", paramType = "query") })
    @GetMapping("/getAddress")
    public JsonResult<String> getAddress(String token, Double lon, Double lat) {
        Assert.notNull(lon, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(lat, DetailedErrorType.PARAM_IS_NULL);
        return remoteMapService.getAddressForApi(lon, lat);
    }
}
