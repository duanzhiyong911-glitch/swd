package com.swd.ljdw.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.base.core.annotation.GetSassTokenUser;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.req.FicMonitorCarsDto;
import com.swd.ljdw.device.entity.dto.req.SupervisorDeviceAddDto;
import com.swd.ljdw.device.entity.dto.req.SupervisorDeviceDeleteDto;
import com.swd.ljdw.device.entity.dto.req.SupervisorDeviceQueryDto;
import com.swd.ljdw.device.entity.dto.res.*;
import com.swd.ljdw.device.entity.pojo.message.CarUserDTO;
import com.swd.ljdw.device.service.ExcelHeaderBuilderService;
import com.swd.ljdw.device.service.SupervisorDeviceService;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Objects;

/**
 * 监管员设备管理
 *
 * @author lrk
 * @date 2025/6/19
 */
@RestController
@RequestMapping("/supervisor")
public class SupervisorDeviceController {

    @Autowired
    private SupervisorDeviceService supervisorDeviceService;

    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;

    @ApiOperation("监管员关联设备总览接口")
    @PostMapping("/overview")
    public JsonResult<List<SupervisorDeviceOverviewDto>> supervisorDeviceOverview(@RequestBody SupervisorDeviceQueryDto queryDto,
                                                                                  @GetSassTokenUser TokenUser user) {
        IPage<SupervisorDeviceOverviewDto> pageResult = supervisorDeviceService.supervisorDeviceOverview(queryDto, user);
        return JsonResponseUtil.succ(pageResult.getRecords(), (int) pageResult.getTotal(), queryDto);
    }

    @ApiOperation(value = "关联设备列表查询")
    @PostMapping("/relatedDevice")
    public JsonResult<List<SupervisorDeviceDto>> queryRelatedDevice(@RequestBody SupervisorDeviceQueryDto queryDto,
                                                                    @GetSassTokenUser TokenUser user) {
        if (Objects.isNull(queryDto.getSupervisorEmpId())) {
            return JsonResponseUtil.fail(ErrorTranslateCode.PARAMETER_ERROR);
        }
        IPage<SupervisorDeviceDto> pageResult = supervisorDeviceService.queryRelatedDevice(queryDto, user);
        return JsonResponseUtil.succ(pageResult.getRecords(), (int) pageResult.getTotal(), queryDto);
    }

    @ApiOperation(value = "关联设备列表导出")
    @PostMapping("/exportRelatedDevice")
    public JsonResult<Void> export(@RequestBody SupervisorDeviceQueryDto queryDto,
                                   @GetSassTokenUser TokenUser user,
                                   @RequestHeader("Accept-Language") String lang,
                                   HttpServletResponse response) {
        if (Objects.isNull(queryDto.getSupervisorEmpId())) {
            return JsonResponseUtil.fail(ErrorTranslateCode.PARAMETER_ERROR);
        }
        ExportExcelUtils.exportExcel(response, "associated_devices_export_data",
                excelHeaderBuilderService.getSupervisorRelatedDeviceHeaders(lang),
                supervisorDeviceService.queryExportData(queryDto, user));
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "未关联设备列表查询")
    @PostMapping("/unrelatedDevice")
    public JsonResult<List<SupervisorDeviceDto>> queryUnrelatedDevice(@RequestBody SupervisorDeviceQueryDto queryDto,
                                                                      @GetSassTokenUser TokenUser user) {
        if (Objects.isNull(queryDto.getSupervisorEmpId())) {
            return JsonResponseUtil.fail(ErrorTranslateCode.PARAMETER_ERROR);
        }
        IPage<SupervisorDeviceDto> pageResult = supervisorDeviceService.queryUnrelatedDevice(queryDto, user);
        return JsonResponseUtil.succ(pageResult.getRecords(), (int) pageResult.getTotal(), queryDto);
    }

    @ApiOperation(value = "批量关联设备")
    @PostMapping("/bind")
    public JsonResult<SupervisorDeviceAddResDto> bind(@RequestBody SupervisorDeviceAddDto supervisorDeviceAddDto,
                                                      @GetSassTokenUser TokenUser user) {
        if (CollectionUtils.isEmpty(supervisorDeviceAddDto.getImeis())) {
            throw new BaseException(DetailedErrorType.IMEI_EMPTY_ERROR);
        }
        if (supervisorDeviceAddDto.getImeis().size() > 500) {
            throw new BaseException(DetailedErrorType.IMEI_SIZE_ERROR);
        }
        return JsonResponseUtil.succ(supervisorDeviceService.bind(user, supervisorDeviceAddDto));
    }

    @ApiOperation(value = "批量解绑设备")
    @PostMapping("/unbind")
    public JsonResult<SupervisorDeviceAddResDto> unbind(@RequestBody SupervisorDeviceDeleteDto supervisorDeviceDeleteDto,
                                                        @GetSassTokenUser TokenUser user) {
        if (CollectionUtils.isEmpty(supervisorDeviceDeleteDto.getImeis())) {
            throw new BaseException(DetailedErrorType.IMEI_EMPTY_ERROR);
        }
        supervisorDeviceService.unbind(user, supervisorDeviceDeleteDto);
        return JsonResponseUtil.succ();
    }

    /* 根据用户名或者imei查询 */
    @ApiOperation(value = "根据用户名或imei查询设备")
    @GetMapping("/searchByNameOrImei")
    public JsonResult<List<CarDto>> searchByNameOrImei(@RequestParam @NotBlank String searchValue, @GetSassTokenUser TokenUser user) {
        List<CarDto> cars = supervisorDeviceService.searchByNameOrImei(user, searchValue);
        return JsonResponseUtil.succ(cars);
    }

    @ApiOperation(value = "定位监控-查询车辆数量")
    @PostMapping(value = "/getMonitorCarsCountInfo")
    public JsonResult<FicMonitorCarGroupVo> getMonitorCarsCountInfo(@GetSassTokenUser TokenUser user) {
        FicMonitorCarGroupVo monitorCarsCountInfo = supervisorDeviceService.getMonitorCarsCountInfo(user);
        return JsonResponseUtil.succ(monitorCarsCountInfo);
    }

    @ApiOperation(value = "定位监控-查询设备信息")
    @PostMapping(value = "/getMonitorCars")
    public JsonResult<List<FicMonitorCarsVo>> getMonitorCars(@RequestBody FicMonitorCarsDto monitorCarsDto,
                                                             @GetSassTokenUser TokenUser user) {
        List<FicMonitorCarsVo> monitorGroupVoList = supervisorDeviceService.getMonitorCars(monitorCarsDto, user);
        return JsonResponseUtil.succ(monitorGroupVoList);
    }

    @ApiOperation("轨迹回放-获取车辆列表信息")
    @PostMapping("/getCarList")
    public JsonResult<List<CarDto>> getCarList(@RequestBody CarUserDTO carUserDTO,
                                               @GetSassTokenUser TokenUser user) {
        Long carId = carUserDTO.getCarId();
        if (Objects.isNull(carId)) {
            return JsonResponseUtil.fail(ErrorTranslateCode.PARAMETER_IS_NULL);
        }
        List<CarDto> cars = supervisorDeviceService.getCarList(carUserDTO, user);
        return JsonResponseUtil.succ(cars);
    }

}
