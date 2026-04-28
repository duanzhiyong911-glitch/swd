package com.swd.ljdw.function.pack.controller.pack;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientTrackRangeVo;
import com.swd.ljdw.function.pack.entity.pojo.function.ToClientFunctionBalanceVo;
import com.swd.ljdw.function.pack.entity.pojo.function.ToClientFunctionVo;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.service.FunctionLevelService;
import com.swd.ljdw.function.pack.service.FunctionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description C端APP-套餐
 * @Author Eric
 * @Since 2022/11/15 15:53
 */
@Api(tags = "C端APP-套餐")
@RestController
@RequestMapping("/toClient/package")
public class ToClientPackageController extends AbstractController {

    @Autowired
    private FunctionService functionService;
    @Autowired
    private CarService carService;

//    @Autowired
//    ToClientPackageService toClientPackageService;

    @Autowired
    private FunctionLevelService functionLevelService;

//    @ApiOperation("获取购买的刷新时间（定位时间）（V1.3标记为废弃）")
//    @ApiImplicitParam(name = "carId", value = "车辆id", required = true)
//    @GetMapping(value = "/getPointDtRefreshTime", produces = MediaType.APPLICATION_JSON_VALUE)
//    public JsonResult<ToClientFunctionVo> getPointDtRefreshTime(@RequestParam Long carId) {
//        ToClientFunctionVo availableFunctionByFuncCode = toClientFunctionService.getPointIntervalByFuncCode(carId, FuncCodeConstant.FUNC_LOCATION_DURATION);
//        return JsonResponseUtil.succ(availableFunctionByFuncCode);
//    }

    @ApiOperation("轨迹-获取可查询的时长及对应套餐")
    @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "Long", dataTypeClass = Long.class, required = true)
    @GetMapping(value = "/getPosDurationPackageInfo", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ClientTrackRangeVo> getPosDurationPackageInfo(@RequestParam Long carId) {
        return JsonResponseUtil.succ(functionService.getTrackUsedDay(carId));
    }

    @ApiOperation("获取录音余额，包含普通录音和高清录音")
    @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "Long", dataTypeClass = Long.class, required = true)
    @GetMapping(value = "/getVoiceBalance", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientFunctionVo> getVoiceBalance(@RequestParam Long carId, Integer voiceQuality) {
        CarDto car = carService.getByCarId(carId);
        ToClientFunctionVo functionVo = functionService.getVoiceBalance(carId, voiceQuality, car.getUserId());
        return JsonResponseUtil.succ(functionVo);
    }

    @ApiOperation("V2获取录音余额，包含普通录音和高清录音")
    @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "Long", dataTypeClass = Long.class, required = true)
    @GetMapping(value = "/getVoiceBalanceV2", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientFunctionBalanceVo> getVoiceBalance2(@RequestParam Long carId, Integer voiceQuality) {
        CarDto car = carService.getByCarId(carId);
        ToClientFunctionBalanceVo functionBalanceVo = functionService.getVoiceBalanceV2(carId, voiceQuality, car.getUserId());
        return JsonResponseUtil.succ(functionBalanceVo);
    }


//    @ApiOperation("获取当前已购买的围栏功能套餐信息")
//    @ApiImplicitParam(name = "carId", value = "车辆id", required = true)
//    @GetMapping(value = "/getPurchasedFencePackage", produces = MediaType.APPLICATION_JSON_VALUE)
//    public JsonResult<List<ClientPackageVo>> getPurchasedFencePackage(@RequestParam Long carId) {
//        //获取当前已购买的围栏功能套餐信息
//        List<ClientPackageVo> purchasedFencePackageByFuncCode = toClientFunctionService.getPurchasedFencePackageByFuncCode(carId, FuncCodeConstant.FUNC_FENCE);
//        return JsonResponseUtil.succ(purchasedFencePackageByFuncCode);
//    }

//    @ApiOperation("获取所有套餐信息")
//    @ApiImplicitParam(name = "carId", value = "车辆id", required = true)
//    @GetMapping(value = "/getPackageList", produces = MediaType.APPLICATION_JSON_VALUE)
//    public JsonResult<List<ClientPackageVo>> getPackageList(@RequestParam Long carId) {
//        List<ClientPackageVo> packageList = toClientPackageService.getPackageList(carId);
//        return JsonResponseUtil.succ(packageList);
//    }

//    @ApiOperation("获取基础服务套餐信息(V1.2.3版本前使用)")
//    @ApiImplicitParam(name = "carId", value = "车辆id", required = true)
//    @GetMapping(value = "/getBasePackage", produces = MediaType.APPLICATION_JSON_VALUE)
//    public JsonResult<ClientPackageVo> getBasePackage(@RequestParam Long carId) {
//        ClientPackageVo packageVo = toClientPackageService.getBasePackage(carId);
//        return JsonResponseUtil.succ(packageVo);
//    }
//
//    @ApiOperation("获取基础服务套餐信息(V1.2.3版本后使用)")
//    @ApiImplicitParam(name = "carId", value = "车辆id", required = true)
//    @GetMapping(value = "/getBasePackageNew", produces = MediaType.APPLICATION_JSON_VALUE)
//    public JsonResult<List<ClientPackageVo>> getBasePackageNew(@RequestParam Long carId) {
//        List<ClientPackageVo> packageVos = toClientPackageService.getBasePackageNew(carId);
//        return JsonResponseUtil.succ(packageVos);
//    }

//    @ApiOperation("获取设备信息、有效期、增值服务信息")
//    @ApiImplicitParam(name = "carId", value = "车辆id", required = true)
//    @GetMapping(value = "/getAvailablePackageInfo.do", produces = MediaType.APPLICATION_JSON_VALUE)
//    public JsonResult<List<ClientPackage>> getAvailablePackageInfo(@RequestParam Long carId) {
//        //获取当前已购买的套餐信息
//        List<ClientPackage> availableFuncPackage = toClientPackageService.getAvailablePackageInfo(carId);
//        return JsonResponseUtil.succ(availableFuncPackage);
//    }

}
