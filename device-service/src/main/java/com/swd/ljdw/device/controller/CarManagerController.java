package com.swd.ljdw.device.controller;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.device.RemoteCarManagerService;
import com.swd.ljdw.api.pojo.device.MutiError;
import com.swd.ljdw.api.pojo.device.RemoteCarAddBatchReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarTransferReqDto;
import com.swd.ljdw.api.pojo.device.RemoteClientResetDeviceDto;
import com.swd.ljdw.api.pojo.device.api.TransferBatchReqDto;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.CarMachineTypeReq;
import com.swd.ljdw.device.entity.dto.req.AllocateBatchReqDto;
import com.swd.ljdw.device.entity.dto.req.SaleBatchReqDto;
import com.swd.ljdw.device.entity.dto.req.UpdateCustomExpireTimeBatchReqDto;
import com.swd.ljdw.device.entity.dto.res.SaleBatchResDto;
import com.swd.ljdw.device.service.CarManagerService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.util.CVSUtil;
import com.swd.ljdw.device.util.ExcelUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * 车辆管理
 *
 * @author Leon
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "车辆管理")
@Slf4j
@RestController
@RequestMapping(RemoteCarManagerService.PATH)
public class CarManagerController extends AbstractController implements RemoteCarManagerService {

    @Autowired
    private CarManagerService carManagerService;

    @Autowired
    private CarService carService;

    /**
     * 批量修改车辆的设备类型
     * imies 以逗号隔开，最大限制为500
     * oldMachineTypeId 旧设备类型
     * newMachineTypeId 新设备类型
     * wireless 是否无线
     *
     * @author: saiuna
     * @Date: 2020/9/29  15:06
     */
    @ApiOperation("批量修改设备型号")
    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
    @PutMapping("/updateMachineTypeBatch")
    @RequiresPermissions("device:update:batch:model")
    public JsonResult<Map<String, Object>> updateMachineTypeBatch(@RequestBody CarMachineTypeReq params) {
        TokenUser tokenUser = getTokenUser();
        Assert.notNull(params.getNewMachineTypeId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notEmptyCollect(params.getImeis(), DetailedErrorType.PARAM_IS_NULL);
        //最大为500个
        if (params.getImeis().size() > 500) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_COUNT_ERROR);
        }
        params.setUserId(tokenUser.getUserId());
        params.setLang(tokenUser.getLang());
        return carManagerService.updateCarMachineTypeBatch(tokenUser, params);
    }

    @ApiOperation(value = "获取批量导入信息校验excel模板")
    @GetMapping("/getValidImportInfoExcelUrl")
    public JsonResult<String> getValidImportInfoExcelUrl() {
        TokenUser tokenUser = getTokenUser();
        String url = carService.getValidImportInfoExcelUrl(tokenUser);
        return JsonResponseUtil.succ(url);
    }

//    @Override
//    @OperationLog(module = BusinessType.CAR, action = OperationType.INSERT)
//    // @RequiresPermissions("admin:batch:import")
//    @ApiOperation(value = "批量添加车辆")
//    public JsonResult<List<MutiError>> addBatch(@RequestBody RemoteCarAddReqDto reqDto) {
//        TokenUser tokenUser = getTokenUser();
//        Assert.notNull(reqDto.getTargetEntId(), DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(reqDto.getMachineType(), DetailedErrorType.PARAM_FORMAT_ERROR);
//        Assert.notEmptyCollect(reqDto.getImportList(),  DetailedErrorType.PARAM_IS_NULL);
//        return JsonResponseUtil.succ(carManagerService.addBatch(tokenUser, reqDto));
//    }

    @Override
    public JsonResult<List<MutiError>> carAddBatch(@RequestBody RemoteCarAddBatchReqDto reqDto) {
        Assert.notNull(reqDto.getBatchId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getFuncPackType(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getFuncPackId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getFuncPackName(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getServiceTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getLifetime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getBusTradeNo(), DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(carManagerService.addBatch(reqDto));
    }

    @ApiOperation("批量分配")
    @PostMapping("/allocateBatch")
    @Deprecated
    public JsonResult<Void> allocateBatch(@RequestBody AllocateBatchReqDto reqDto) {
        Assert.notNull(reqDto.getDeptId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notEmptyCollect(reqDto.getImeiList(), DetailedErrorType.PARAM_IS_NULL);
        TokenUser tokenUser = getTokenUser();
        carManagerService.allocateBatch(tokenUser, reqDto);
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("批量转移")
    @PostMapping("/transferBatch")
    public JsonResult<Void> transferBatch(@RequestBody TransferBatchReqDto reqDto) {
        if (Objects.isNull(reqDto.getEntId())){
            throw new BaseException(ErrorTranslateCode.TARGET_ENT_NULL_ERROR);
        }
        if (CollectionUtils.isEmpty(reqDto.getImeiList())){
            throw new BaseException(ErrorTranslateCode.DEVICE_NULL_ERRROR);
        }
        TokenUser tokenUser = getTokenUser();
        carManagerService.transferBatch(tokenUser, reqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(("销售设备"))
    @OperationLog(module = BusinessType.DEVICE, action = OperationType.SALE)
    @PostMapping("/saleBatch")
    public JsonResult<SaleBatchResDto> saleBatch(@RequestBody SaleBatchReqDto reqDto) {
        Assert.notNull(reqDto.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notEmptyCollect(reqDto.getImeiList(), DetailedErrorType.PARAM_IS_NULL);
        TokenUser tokenUser = getTokenUser();
        if (Objects.equals(tokenUser.getEntId(), reqDto.getEntId())) {
            throw new BaseException(ErrorTranslateCode.UNABLE_TO_OPERATE_ON_ITSELF);
        }
        return JsonResponseUtil.succ(carManagerService.saleBatch(tokenUser, reqDto));
    }

    @ApiOperation("批量修改用户到期时间接口")
    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
    @PostMapping("/updateCustomExpireTimeBatch")
    public JsonResult<List<Long>> updateCustomExpireTimeBatch(@Valid @RequestBody UpdateCustomExpireTimeBatchReqDto reqDto) {
        TokenUser tokenUser = getTokenUser();
        List<Long> carIdList = carManagerService.updateCustomExpireTimeBatch(tokenUser, reqDto);
        if (CollectionUtils.isNotEmpty(carIdList)) {
            return JsonResponseUtil.fail(ErrorTranslateCode.USER_EXPIRE_TIME_GT_EXPIRE_TIME, carIdList);
        }
        return JsonResponseUtil.succ();
    }

    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
    @ApiOperation(value = "批量修改车辆信息")
    @ApiImplicitParam(name = "file", value = "上传的文件", dataType = "file", required = true, paramType = "form", dataTypeClass = MultipartFile.class)
    @RequestMapping(value = "/editCarBatch", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<String>> editCarBatch(@RequestParam MultipartFile file) throws IllegalStateException {
        TokenUser tokenUser = getTokenUser();
        if (!ExcelUtil.isExcelFile(Objects.requireNonNull(file.getOriginalFilename()))) {
            throw new BaseException(DetailedErrorType.FILE_TYPE_NOT_SUPPORT);
        }
        List<String> carStrings;
        if (file.getOriginalFilename().endsWith(".csv")) {
            carStrings = CVSUtil.readCVS(file);
        } else {
            carStrings = ExcelUtil.readExcel(file);
        }
        if (carStrings.isEmpty()) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        //批量修改
        return JsonResponseUtil.succ(carManagerService.editCarBatch(tokenUser, carStrings));
    }

    @ApiOperation("批量恢复出厂设置")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "imeis", value = "多个imei号", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "funcPackId", value = "funcPackId", dataType = "String", dataTypeClass = Long.class)
    })
    // @RequiresPermissions("car:manager:reset:batch")
    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
    @RequestMapping(value = "/resetBatch", method = RequestMethod.POST)
    public JsonResult resetBatch(String imeis, Long funcPackId) {
        TokenUser tokenUser = getTokenUser();
        Assert.hasLength(imeis, DetailedErrorType.PARAM_IS_NULL);
        List<String> imeiArray = Arrays.asList(imeis.split(","));
        log.info("批量恢复出厂设置：{}，操作者信息：{}", imeis,JSON.toJSONString(tokenUser));
        carManagerService.resetBatch(tokenUser.getUserId(), imeiArray, funcPackId);
        return JsonResponseUtil.succ();
    }

    /*-------------------------------修正用--------------------------------------------------*/

    /**
     * 修正已激活
     *
     * @author: saiuna
     * @Date: 2021/1/28  9:22
     */
//    @ApiOperation(value = "修正平台激活时间")
//    @RequiresPermissions("sys:menu:delete")
//    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
//    @PutMapping("/reset/reset_platform")
//    public JsonResult<HMapUtils> activePlatform(@RequestBody ResetPlatformReqDto resetPlatformReqDto) {
//        User user = getUser();
//        String lang = user.getLang();
//        List<String> imeis = resetPlatformReqDto.getImeis();
//        if (CollectionUtils.isEmpty(imeis)) {
//            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
//        }
//        if (!getUser().getParentId().equals(UserConstant.ADMIN_PARENT_ID)) {
//            return JsonResponseUtil.fail(DetailedErrorType.NO_DATA_PERMISSION);
//        }
//
//        List<CarDto> byImeis = carService.getByImeis(imeis);
//        if (CollectionUtils.isEmpty(byImeis)) {
//            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
//        }
//
//        String platformTime = resetPlatformReqDto.getPlatformTime();
//
//        List<String> unActiveCar = new ArrayList<>();
//        //指定日期
//        if (StringUtil.isNotBlank(platformTime)) {
//            Boolean validDate = DateTimeUtil.isValidDate(platformTime);
//            if (Boolean.FALSE.equals(validDate)) {
//                return JsonResponseUtil.fail(DetailedErrorType.PARAM_FORMAT_ERROR);
//            }
//            for (CarDto carDto : byImeis) {
//                String calcTime = StringUtil.isBlank(carDto.getActiveTime()) ? carDto.getJoinTime() : carDto.getActiveTime();
//                if (StringUtil.isBlank(calcTime)) {
//                    unActiveCar.add(carDto.getImei());
//                    continue;
//                }
//                carDto.setPlatformTime(platformTime);
//                carService.updatePlateformTime(carDto);
//            }
//        } else {
//            //在原（激活日期）基础上加指定的年份, 默认1年
//            int year = resetPlatformReqDto.getYear() == null ? 1 : resetPlatformReqDto.getYear();
//            for (CarDto carDto : byImeis) {
//
//                String calcTime = StringUtil.isBlank(carDto.getActiveTime()) ? carDto.getJoinTime() : carDto.getActiveTime();
//                if (StringUtil.isBlank(calcTime)) {
//                    unActiveCar.add(carDto.getImei());
//                    continue;
//                }
//                calcTime = calcTime + " 00:00:00";
//                String newPlatformTime = DateTimeUtil.addYear(calcTime, year);
//                carDto.setPlatformTime(newPlatformTime);
//                carService.updatePlateformTime(carDto);
//            }
//        }
//
//        return JsonResponseUtil.succ(new HMapUtils().put("unActiveCar", unActiveCar));
//    }

    @ApiOperation(value = "获取车辆修改模板")
    @GetMapping("/getDemoModifyExcelUrl")
    public JsonResult<String> getDemoModifyExcelUrl() {
        TokenUser tokenUser = getTokenUser();
        String url = carService.getDemoModifyExcelUrl(tokenUser);
        return JsonResponseUtil.succ(url);
    }

    @Override
    @PostMapping(value = "/transferBatchFeign")
    public JsonResult<Void> transferBatchFeign(@RequestBody RemoteCarTransferReqDto carTransferReqDto) {
        // TODO 调用方已弃用 carManagerService.transferBatch(carTransferReqDto.getUser(), carTransferReqDto.getTargetUserId(), carTransferReqDto.getCarIds());
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/resetDevice")
    public JsonResult<Void> resetDevice(@RequestBody RemoteClientResetDeviceDto remoteClientResetDeviceDto) {
        log.info("resetDevice 批量重置设备：{}", JSON.toJSONString(remoteClientResetDeviceDto));
        carManagerService.resetBatch(remoteClientResetDeviceDto.getUserId(), remoteClientResetDeviceDto.getImeiArray(), remoteClientResetDeviceDto.getClientPackId());
        return JsonResponseUtil.succ();
    }

}