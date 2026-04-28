package com.swd.ljdw.user.controller.fleet;

import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.controller.AbstractController;
import com.swd.ljdw.user.service.PlaceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author huangjd
 * @date 2024/7/5 15:59
 */
@Api(tags = "车队版用户偏好")
@RestController
@RequestMapping("/fleet/place")
public class FleetPlaceController extends AbstractController {

    @Autowired
    private PlaceService placeService;

    @ApiOperation(value = "删除")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "placeId", value = "地点ID")
    })
    @RequestMapping(value = "/del", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult del(@RequestParam Integer placeId) {
        TokenUser user = getTokenUser();
        /* 校验 */
        Assert.notNull(placeId, DetailedErrorType.PARAM_IS_NULL);
        placeService.delete(placeId);
        return JsonResponseUtil.succ();
    }



}
