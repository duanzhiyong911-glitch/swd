package com.swd.ljdw.device.controller.fleet;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.annotation.GetSassTokenUser;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.SaasFunctionIdConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.controller.AbstractController;
import com.swd.ljdw.device.entity.dto.RemoteControl;
import com.swd.ljdw.device.entity.dto.RemoteControlResDto;
import com.swd.ljdw.device.entity.dto.req.FleetCarInfoListReqDto;
import com.swd.ljdw.device.entity.dto.req.FleetCarRequestDto;
import com.swd.ljdw.device.entity.dto.req.OilCutLogRequestDto;
import com.swd.ljdw.device.entity.dto.req.OilCutRequestDto;
import com.swd.ljdw.device.entity.dto.res.*;
import com.swd.ljdw.device.entity.fleet.*;
import com.swd.ljdw.device.service.RemoteControlService;
import com.swd.ljdw.device.service.fleet.IFleetCarService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Objects;

@Api(tags = "车队设备相关接口")
@RestController
@RequestMapping("/fleet/car")
public class FleetCarController extends AbstractController {

    @Autowired
    private IFleetCarService fleetCarService;
    @Autowired
    private RemoteControlService remoteControlService;

    @ApiOperation(value = "获取状态分类栏信息")
    @RequestMapping(value = "/carStatus", method = {RequestMethod.POST})
    public JsonResult<List<CarStatusResp>> carStatus(@GetSassTokenUser TokenUser user,
                                                     @RequestBody CarStatusReq req) {
        Assert.notNull(req.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(fleetCarService.getCarStatusBarV2(req));
    }

    @ApiOperation(value = "实时监控-设备信息")
    @FunctionVersionCheck(functionId = SaasFunctionIdConstant.SAAS_FUNCTION_REAL_VIDEO, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    @RequestMapping(value = "/getCarInfo", method = {RequestMethod.GET})
    public JsonResult<FleetMonitoringCarInfoResp> getCarInfo(@RequestParam("carId") Long carId,
                                                             @RequestParam("mapType") Integer mapType) {
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(fleetCarService.getCarInfo(carId, mapType, tokenUser));
    }

    @ApiOperation(value = "分页设备列表")
    @RequestMapping(value = "/getCarInfoList", method = {RequestMethod.POST})
    public JsonResult<List<FleetCarCountAndCarInfoListVO>> getCarInfoList(@RequestBody FleetCarInfoListReqDto fleetCarInfoListDTO) {
        TokenUser user = getTokenUser();
        Assert.notNull(fleetCarInfoListDTO.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(fleetCarInfoListDTO.getMapType(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(fleetCarInfoListDTO.getPageSize(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(fleetCarInfoListDTO.getStatusType(), DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(fleetCarService.getCarInfoListV2(fleetCarInfoListDTO, user));
    }

    @ApiOperation(value = "获取设备详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "mapType", value = "地图类型, 默认百度", dataType = "Integer", dataTypeClass = Integer.class)
    })
    @GetMapping(value = "/getCarAndStatus")
    public JsonResult<FleetCarDto> getCarAndStatus(@RequestParam(value = "carId") Long carId,
                                                   @RequestParam(value = "mapType", defaultValue = "1", required = false) Integer mapType) {
        return JsonResponseUtil.succ(fleetCarService.getFleetCarDetailsByCarId(getTokenUser(), carId, mapType));
    }

    @ApiOperation(value = "更新设备详情")
    @PostMapping(value = "/update")
    public JsonResult<Void> updateCarDetails(@RequestBody FleetCarRequestDto fleetCarRequestDto) {
        TokenUser user = getTokenUser();
        if (StrUtil.isNotBlank(fleetCarRequestDto.getMachineName()) && fleetCarRequestDto.getMachineName().length() > 50) {
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        if (StrUtil.isNotBlank(fleetCarRequestDto.getCarNO()) && fleetCarRequestDto.getCarNO().length() > 50) {
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        fleetCarService.updateFleetCarDetails(fleetCarRequestDto,user);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "锁定-停车功能判断")
    @GetMapping(value = "/checkMachineTypeFunction")
    public JsonResult<FleetMachineTypeFunctionDto> checkMachineTypeFunction() {
        return JsonResponseUtil.succ(fleetCarService.getFleetMachineFunction());
    }

    @ApiOperation(value = "锁定-断油电指令")
    @PostMapping(value = "/setOilCut")
    @FunctionVersionCheck(functionId = 1072L, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<RemoteControlResDto> setOilCut(@RequestBody OilCutRequestDto oilCutRequestDto) {
        return JsonResponseUtil.succ(fleetCarService.setOilCut(oilCutRequestDto, getTokenUser()));
    }

    @ApiOperation(value = "获取设备断油电指令状态")
    @ApiImplicitParam(name = "carId", value = "设备id", required = true)
    @GetMapping(value = "/getOilCutStatus")
    @FunctionVersionCheck(functionId = SaasFunctionIdConstant.SAAS_FUNCTION_INSTRUCTION, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<FleetCarOilStatusDto> getOilCutStatus(@RequestParam(value = "carId") Long carId) {
        return JsonResponseUtil.succ(fleetCarService.getOilCutStatus(carId));
    }

    @ApiOperation(value = "获取停车-锁定指令结果")
    @ApiImplicitParam(name = "serNO", value = "指令编号", required = true)
    @GetMapping(value = "/getControlResult")
    public JsonResult<InstructResultDto> getControlResult(@RequestParam(value = "serNO") String serNO) {
        RemoteControl controlRes = remoteControlService.getControlRes(serNO);
        InstructResultDto instructResultDto = null;
        if (Objects.nonNull(controlRes)) {
            instructResultDto = new InstructResultDto();
            instructResultDto.setResCode(controlRes.getResCode());
        }
        return JsonResponseUtil.succ(instructResultDto);
    }

    @ApiOperation(value = "获取设备断油电指令记录")
    @PostMapping(value = "/getOilCutLogPage")
    @FunctionVersionCheck(functionId = SaasFunctionIdConstant.SAAS_FUNCTION_INSTRUCTION, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<List<OilCutLogDto>> getOilCutLogPage(@RequestBody OilCutLogRequestDto oilCutLogRequestDto) {
        IPage<OilCutLogDto> page = fleetCarService.getOilCutLogPage(oilCutLogRequestDto);
        return JsonResponseUtil.succ(page.getRecords(), Math.toIntExact(page.getTotal()));
    }

    @ApiOperation(value = "获取已过期设备(包含下级)")
    @PostMapping(value = "/getExpireCarList")
    public JsonResult<FleetExpiredCarInfoDto> getExpireCarList(@RequestBody FleetExpiredCarRequestDto fleetExpiredCarRequestDto) {
        FleetExpiredCarInfoDto fleetExpiredCarInfoDto = fleetCarService.getFleetExpiredCarInfoDto(getTokenUser(), fleetExpiredCarRequestDto);
        return JsonResponseUtil.succ(fleetExpiredCarInfoDto, fleetExpiredCarInfoDto.getExpiredCount());
    }

    @ApiOperation(value = "已过期设备下载(包含下级)")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "entId", value = "组织id"),
            @ApiImplicitParam(name = "exportType", value = "1（pdf），2（csv）", required = true),
            @ApiImplicitParam(name = "timeZoneSecond", value = "timeZoneSecond", required = true),
    })
    @GetMapping(value = "/getExpireCarListDownload")
    public void getExpireCarListDownload(@RequestParam(value = "entId", required = false) Long entId,
                                         @RequestParam(value = "exportType") Integer exportType,
                                         @RequestParam(value = "timeZoneSecond") Integer timeZoneSecond, HttpServletResponse response) {
        fleetCarService.downloadFleetExpiredCarInfoDto(getTokenUser(), entId, exportType, timeZoneSecond, response);
    }
}
