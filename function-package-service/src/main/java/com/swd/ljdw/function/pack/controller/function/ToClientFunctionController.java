package com.swd.ljdw.function.pack.controller.function;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientVoiceRangeVo;
import com.swd.ljdw.function.pack.entity.pojo.function.FunctionVo;
import com.swd.ljdw.function.pack.entity.pojo.function.ToClientFunctionVo;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;
import com.swd.ljdw.function.pack.service.FunctionService;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.result.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @Description C端APP-功能
 * @Author Eric
 * @Since 2022/11/15 15:53
 */
@Api(tags = "C端APP-功能")
@RestController
@RequestMapping("/toClient/function")
public class ToClientFunctionController extends AbstractController {

    @Autowired
    FunctionService functionService;

    @ApiOperation("获取设备可用的功能")
    @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "Long", dataTypeClass = Long.class, required = true)
    @GetMapping(value = "/getAvailableFunc", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Map<String, FunctionVo>> getAvailableFunc(@RequestParam Long carId) {
        return JsonResponseUtil.succ(functionService.getAvailableFunction(carId));
    }


    @ApiOperation("录音-获取可查询的时长及对应套餐(V1.6)")
    @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "Long", dataTypeClass = Long.class, required = true)
    @GetMapping(value = "/getVoiceDurationPackageInfo", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ClientVoiceRangeVo> getPosDurationPackageInfo(@RequestParam Long carId) {
        return JsonResponseUtil.succ(functionService.getVoiceUsedDay(carId));
    }

}
