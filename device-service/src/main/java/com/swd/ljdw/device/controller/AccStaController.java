package com.swd.ljdw.device.controller;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.api.feign.device.RemoteAccStaService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.RemoteExportResDto;
import com.swd.ljdw.api.pojo.RemoteExportResListDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.device.constant.translate.AccStaTableHeaders;
import com.swd.ljdw.device.constant.translate.AccStatusTranslate;
import com.swd.ljdw.api.pojo.device.AccHistoryDto;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CoordinateDto;
import com.swd.ljdw.device.entity.pojo.AccStaRequestDto;
import com.swd.ljdw.api.pojo.device.AccGroupByCarSta;
import com.swd.ljdw.device.entity.pojo.AccTotalTimeRequestDto;
import com.swd.ljdw.device.entity.pojo.AccTotalTimeRespDto;
import com.swd.ljdw.device.result.AccJsonResult;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Acc统计
 *
 * @author Leon
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "Acc统计")
@RestController
@RequestMapping("/accSta")
public class AccStaController extends AbstractController implements RemoteAccStaService {

    @Autowired
    private CarService carService;
    @Autowired
    private AccHistoryService accHistoryService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private CarFuntionService carFunctionService;
    @Autowired
    private AuthService authService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;


    @RequestMapping(value = "/queryDetailFeign", method = {RequestMethod.GET})
    public JsonResult<List<AccHistoryDto>> queryDetailFeign(@RequestParam("carId") Long carId,
                                                            @RequestParam("startTime") String startTime,
                                                            @RequestParam("endTime") String endTime,
                                                            @RequestParam(value = "state", required = false) Integer state,
                                                            @RequestParam("rowCount") Integer rowCount,
                                                            @RequestParam("pageNO") Integer pageNO,
                                                            @RequestParam(value = "mapType",required = false) Integer mapType){
       return this.queryDetail(carId, startTime, endTime, state, rowCount, pageNO, mapType);
    }

    @ApiOperation(value = "查询详细",response = AccJsonResult.class)
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "state", value = "Acc状态(1:打开；0:关闭;无：全部)", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "startTime", value = "开始时间(UTC时间)", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "endTime", value = "结束时间(UTC时间)", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "pageSize", value = "每页显示数量（默认20)", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "pageIndex", value = "请求页数（默认第一页））", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer", dataTypeClass = Integer.class)
    })
    @RequiresPermissions("device:report:run:acc")
    @RequestMapping(value = "/queryDetail", method = {RequestMethod.GET, RequestMethod.POST})
    public AccJsonResult<List<AccHistoryDto>> queryDetail(Long carId, String startTime, String endTime, Integer state,
                                                          @RequestParam(required = false,defaultValue = "20") Integer pageSize,
                                                          @RequestParam(required = false,defaultValue = "1") Integer pageIndex,
                                                          @RequestParam(required = false,defaultValue = "1") Integer mapType) {

        TokenUser user = getTokenUser();
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        /** 判断是否单车用户 */
        if (Objects.equals(UserConstant.USER_TYPE_CAR,user.getUserType())) {
            carId = user.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }
        /**权限判断*/
        authService.checkDeviceAuth(user,carId);
        // 版本校验
        List<Long> validCarIds = carFunctionService.filterCarVersion(new RemoteValidCarVersionReqDto(Collections.singletonList(carId), SaasFunctionIdConstant.SAAS_FUNCTION_ACC_STATISTICS));
        if (CollectionUtils.isEmpty(validCarIds)) {
            InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                    user.getEntId(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
            ).getData();
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }
        
        Integer count = accHistoryService.queryCount(carId, state, startTime, endTime);
        List<AccHistoryDto> accHistoryDtoList = new ArrayList<>();
        Integer accOnCount = null;
        if (count > 0) {
            //查询数据开始结束时间
            accHistoryDtoList.addAll(accHistoryService.query(carId, state, startTime, endTime, pageSize, pageIndex, null));
            //打火熄火都查询时，返回ACC打火统计数据
            if (state == null) {
                accOnCount = accHistoryService.queryCount(carId, 1, startTime, endTime);
            }
        }
        for (AccHistoryDto accHistory : accHistoryDtoList) {
            //补充开始结束时间
            String initTime = DateTimeUtil.add(accHistory.getPointDt(), -accHistory.getTime(), Calendar.SECOND);
            accHistory.setStartTime(initTime);
            accHistory.setEndTime(accHistory.getPointDt());
            if (accHistory.getLat() != null && accHistory.getLon() != null) {
                CoordinateDto coor = calibrateService.calCoordinate(accHistory.getLat(), accHistory.getLon(), mapType);
                accHistory.setLatc(coor.getLatc());
                accHistory.setLonc(coor.getLonc());
            }
        }
        AccJsonResult accJsonResult = new AccJsonResult();
        accJsonResult.setAccOnCount(accOnCount);
        accJsonResult.setData(accHistoryDtoList);
        accJsonResult.setTotal(count);
        accJsonResult.setRet(ResponseCode.SUCC);
        return accJsonResult;
    }


    @RequestMapping(value = "/queryDetailExportFeign", method = {RequestMethod.GET})
    public JsonResult<RemoteExportResListDto> queryDetailExportFeign(@RequestParam("carId") Long carId,
                                                                     @RequestParam("startTime") String startTime,
                                                                     @RequestParam("endTime") String endTime,
                                                                     @RequestParam(value = "state", required = false) Integer state){
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        /** 判断是否单车用户 */
        if (Objects.equals(UserConstant.USER_TYPE_CAR, user.getUserType())) {
            carId = user.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }
        /**权限判断*/
        authService.checkDeviceAuth(user, carId);
        Integer count = accHistoryService.queryCount(carId, state, startTime, endTime);
        // 获取设备名称
        CarDto car = carService.getByCarId(carId);
        long sum = 0L;

        List<AccHistoryDto> accHistoryDtoList = new ArrayList<>();
        if (count > 0) {
            accHistoryDtoList.addAll(accHistoryService.query(carId, state, startTime, endTime, count, 1, null));
        }
        for (AccHistoryDto accHistory : accHistoryDtoList) {
            //补充开始结束时间
            String initTime = DateTimeUtil.add(accHistory.getPointDt(), -accHistory.getTime(), Calendar.SECOND);
            accHistory.setStartTime(initTime);
            accHistory.setEndTime(accHistory.getPointDt());
            if (accHistory.getLat() != null && accHistory.getLon() != null) {
                CoordinateDto coor = calibrateService.calCoordinate(accHistory.getLat(), accHistory.getLon(), MapConstant.MAP_BAIDU);
                accHistory.setLatc(coor.getLatc());
                accHistory.setLonc(coor.getLonc());
            }
            if (accHistory.getState() == 1){
                sum = sum + accHistory.getTime();
            }
        }

        String tableHeaders = excelHeaderBuilderService.getAccStaDetailTableHeaders(user, startTime, endTime, sum);

        /*导出标题,国际化*/
        List<List<String>> result = new ArrayList<>();
        String lang = user.getLang().toUpperCase();
        Map<Integer, String> translate = languageTransService.translate(AccStatusTranslate.TRANS_TYPE, AccStatusTranslate.TRANS_CODE_LIST, lang);
        int xh = 1;
        List<String> items;
        for (AccHistoryDto accHistory : accHistoryDtoList) {
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            String status = Objects.equals(1, accHistory.getState()) ? translate.get(AccStatusTranslate.ACC_ON.getTransCode()) : translate.get(AccStatusTranslate.ACC_OFF.getTransCode());
            items.add(status);
            items.add(DateTimeUtil.convertUtc0ToLocalTime(accHistory.getStartTime(), user.getTimeZone(), user.getTimeScale()));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(accHistory.getEndTime(), user.getTimeZone(), user.getTimeScale()));
            items.add(languageTransService.getDateTimeString(accHistory.getTime(), lang));
            if (lang.contains("CN")) {
                //国内
                items.add(PlatformConstant.interiorURL + PlatformConstant.latStr + accHistory.getLat() + "&" + PlatformConstant.lngStr + accHistory.getLon());
            } else {
                items.add(PlatformConstant.foreignURL + accHistory.getLat() + "," + accHistory.getLon());
            }
            result.add(items);
        }
        RemoteExportResListDto res = RemoteExportResListDto
                .builder()
                .tableHeads(tableHeaders)
                .result(result)
                .build();
        return JsonResponseUtil.succ(res);
    }

    @ApiOperation(value = "查询详细导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆ID", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "startTime", value = "开始时间", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "state", value = "状态", dataType = "Integer", dataTypeClass = Integer.class)
    })
    @RequestMapping(value = "/queryDetailExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void queryDetailExport(Long carId, String startTime, String endTime, Integer state, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        /** 判断是否单车用户 */
        if (Objects.equals(UserConstant.USER_TYPE_CAR, user.getUserType())) {
            carId = user.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }
        /**权限判断*/
        authService.checkDeviceAuth(user, carId);
        Integer count = accHistoryService.queryCount(carId, state, startTime, endTime);
        // 获取设备名称
        CarDto car = carService.getByCarId(carId);
        long sum = 0L;
        
        List<AccHistoryDto> accHistoryDtoList = new ArrayList<>();
        if (count > 0) {
            accHistoryDtoList.addAll(accHistoryService.query(carId, state, startTime, endTime, count, 1, null));
        }
        for (AccHistoryDto accHistory : accHistoryDtoList) {
            //补充开始结束时间
            String initTime = DateTimeUtil.add(accHistory.getPointDt(), -accHistory.getTime(), Calendar.SECOND);
            accHistory.setStartTime(initTime);
            accHistory.setEndTime(accHistory.getPointDt());
            if (accHistory.getLat() != null && accHistory.getLon() != null) {
                CoordinateDto coor = calibrateService.calCoordinate(accHistory.getLat(), accHistory.getLon(), MapConstant.MAP_BAIDU);
                accHistory.setLatc(coor.getLatc());
                accHistory.setLonc(coor.getLonc());
            }
            if (accHistory.getState() == 1){
                sum = sum + accHistory.getTime();
            }
        }

        String tableHeaders = excelHeaderBuilderService.getAccStaDetailTableHeaders(user, startTime, endTime, sum);

        /*导出标题,国际化*/
        List<List<String>> result = new ArrayList<>();
        String lang = user.getLang().toUpperCase();
        Map<Integer, String> translate = languageTransService.translate(AccStatusTranslate.TRANS_TYPE, AccStatusTranslate.TRANS_CODE_LIST, lang);
        int xh = 1;
        List<String> items;
        for (AccHistoryDto accHistory : accHistoryDtoList) {
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(accHistory.getMachineName());
            items.add(accHistory.getImei());
            String status = Objects.equals(1, accHistory.getState()) ? translate.get(AccStatusTranslate.ACC_ON.getTransCode()) : translate.get(AccStatusTranslate.ACC_OFF.getTransCode());
            items.add(status);
            items.add(DateTimeUtil.convertUtc0ToLocalTime(accHistory.getStartTime(), user.getTimeZone(), user.getTimeScale()));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(accHistory.getEndTime(), user.getTimeZone(), user.getTimeScale()));
            items.add(languageTransService.getDateTimeString(accHistory.getTime(), lang));
            if (lang.contains("CN")) {
                //国内
                items.add(PlatformConstant.interiorURL + PlatformConstant.latStr + accHistory.getLat() + "&" + PlatformConstant.lngStr + accHistory.getLon());
            } else {
                items.add(PlatformConstant.foreignURL + accHistory.getLat() + "," + accHistory.getLon());
            }
            result.add(items);
        }
        ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @RequestMapping(value = "/queryGroupByCarFeign", method = {RequestMethod.GET})
    public JsonResult<List<AccGroupByCarSta>> queryGroupByCarFeign(@RequestParam("userId") Long userId,
                                                       @RequestParam("startTime") String startTime,
                                                       @RequestParam("endTime") String endTime,
                                                       @RequestParam("rowCount") Integer rowCount,
                                                       @RequestParam("pageNO") Integer pageNO){
        return this.queryGroupByCar(userId, startTime, endTime, rowCount, pageNO);
    }

    @ApiOperation(value = "分组查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户ID", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "startTime", value = "开始时间", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "rowCount", value = "行数", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "pageNO", value = "页码", dataType = "Integer", dataTypeClass = Integer.class)
    })
    @RequestMapping(value = "/queryGroupByCar", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<AccGroupByCarSta>> queryGroupByCar(Long userId, String startTime, String endTime, Integer rowCount, Integer pageNO) {
        User user = getUser();
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (userId == null) {
            userId = user.getUserId();
        }
        if (rowCount == null) {
            rowCount = 20;
        }
        if (pageNO == null) {
            pageNO = 1;
        }
        //权限判断
        authUserOperaCar(user.getUserType(), user.getUserId(), user.getUserType(), userId);
        List<CarDto> carDtoList = new ArrayList<>();
        Integer count = 0;
        if (!UserConstant.ACCOUNT_CAR.equals(user.getUserType())) {
            count = carService.queryByUserIdPageCount(userId);
            if (count > 0) {
                carDtoList.addAll(carService.queryByUserIdPage(userId, rowCount, pageNO));
            }
        } else {
            CarDto carDto = carService.getByCarId(userId);
            if (carDto != null) {
                count = 1;
                carDtoList.add(carDto);
            }
        }
        List<AccGroupByCarSta> accGroupByCarStaList = new ArrayList<>();
        if (count > 0) {
            accGroupByCarStaList.addAll(accHistoryService.staByCars(carDtoList, startTime, endTime));
        }
        JsonResult<List<AccGroupByCarSta>> result = JsonResponseUtil.succ(accGroupByCarStaList);
        result.setTotal(count);
        return result;
    }

    @RequestMapping(value = "/queryGroupByCarExportFeign", method = {RequestMethod.GET})
    public JsonResult<RemoteExportResDto> queryGroupByCarExportFeign(@RequestParam("userId") Long userId,
                                                                     @RequestParam("startTime") String startTime,
                                                                     @RequestParam("endTime") String endTime){
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (userId == null) {
            userId = user.getUserId();
        }
        //权限判断
        authUserOperaCar(user.getUserType(), user.getUserId(), user.getUserType(), userId);
        List<CarDto> carDtoList = new ArrayList<>();
        Integer count = 0;
        if (!UserConstant.ACCOUNT_CAR.equals(user.getUserType())) {
            count = carService.queryByUserIdPageCount(userId);
            if (count > 0) {
                carDtoList.addAll(carService.queryByUserIdPage(userId, count, 1));
            }
        } else {
            CarDto carDto = carService.getByCarId(userId);
            if (carDto != null) {
                count = 1;
                carDtoList.add(carDto);
            }
        }
        List<AccGroupByCarSta> accGroupByCarStas = new ArrayList<>();
        if (count > 0) {
            accGroupByCarStas.addAll(accHistoryService.staByCars(carDtoList, startTime, endTime));
        }
        //导出标题,国际化
        List<String[]> result = new ArrayList<>();
        String lang = user.getLang().toUpperCase();
        if (lang.contains("CN")) {
            String[] titles = {"设备名称", "ACC打开时间", "ACC关闭时间"};
            result.add(titles);
        } else if (lang.contains("HK") || lang.contains("TW")) {
            String[] titles = {"設備名稱", "ACC打開時間", "ACC關閉時間"};
            result.add(titles);
        } else {
            String[] titles = {"Target", "ACC ON Time", "ACC OFF Time"};
            result.add(titles);
        }
        for (AccGroupByCarSta accGroupByCarSta : accGroupByCarStas) {
            String[] paramArray = {accGroupByCarSta.getMachineName(), String.valueOf(accGroupByCarSta.getAccOnCount()), String.valueOf(accGroupByCarSta.getAccOffCount())};
            result.add(paramArray);
        }

        RemoteExportResDto res = RemoteExportResDto
                .builder()
                .result(result)
                .build();
        return JsonResponseUtil.succ(res);
    }

    @ApiOperation(value = "按车辆统计导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户ID", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "startTime", value = "开始时间", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "String", dataTypeClass = String.class)
    })
    @RequestMapping(value = "/queryGroupByCarExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void queryGroupByCarExport(Long userId, String startTime, String endTime, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (userId == null) {
            userId = user.getUserId();
        }
       	//权限判断
        authUserOperaCar(user.getUserType(), user.getUserId(), user.getUserType(), userId);
        List<CarDto> carDtoList = new ArrayList<>();
        Integer count = 0;
        if (!UserConstant.ACCOUNT_CAR.equals(user.getUserType())) {
            count = carService.queryByUserIdPageCount(userId);
            if (count > 0) {
                carDtoList.addAll(carService.queryByUserIdPage(userId, count, 1));
            }
        } else {
            CarDto carDto = carService.getByCarId(userId);
            if (carDto != null) {
                count = 1;
                carDtoList.add(carDto);
            }
        }
        List<AccGroupByCarSta> accGroupByCarStas = new ArrayList<>();
        if (count > 0) {
            accGroupByCarStas.addAll(accHistoryService.staByCars(carDtoList, startTime, endTime));
        }

        Map<Integer, String> translate = languageTransService.translate(AccStaTableHeaders.TRANS_TYPE,
                AccStaTableHeaders.TRANS_CODE_LIST,
                user.getLang());
        //导出标题,国际化
        List<String[]> result = new ArrayList<>();
        String[] titles = {translate.get(
                AccStaTableHeaders.DEVICE_NAME.getTransCode()),
                translate.get(AccStaTableHeaders.ACC_OPEN_TIME.getTransCode()),
                translate.get(AccStaTableHeaders.ACC_SHUTDOWN_TIME.getTransCode())};
        result.add(titles);
        for (AccGroupByCarSta accGroupByCarSta : accGroupByCarStas) {
            String[] paramArray = {accGroupByCarSta.getMachineName(), String.valueOf(accGroupByCarSta.getAccOnCount()), String.valueOf(accGroupByCarSta.getAccOffCount())};
            result.add(paramArray);
        }

        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @ApiOperation("查询ACC统计列表")
    @PostMapping(value = "/queryDetailWithUserOrCarId")
//    @FunctionVersionCheck(functionId = 1029, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<List<AccHistoryDto>> queryDetailWithUserOrCarId(@RequestBody AccStaRequestDto accStaRequestDto) {
        Assert.hasLength(accStaRequestDto.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(accStaRequestDto.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(accStaRequestDto.getEndTime(), accStaRequestDto.getStartTime());
        if(diffDays<0||diffDays>31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (accStaRequestDto.getMapType() == null) {
            accStaRequestDto.setMapType(MapConstant.MAP_BAIDU);
        }
        checkVerison(accStaRequestDto.getCarId(), accStaRequestDto.getEntId());
        Integer count=accHistoryService.queryCountByImeiList(accStaRequestDto);
        long sum = 0;
        List<AccHistoryDto> accHistorys= new ArrayList<>();
        if(count>0){
            //查询数据开始结束时间
            accHistorys.addAll(accHistoryService.query(accStaRequestDto));
        }
        Map<String, CarDto> carMap = new HashMap<>();
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(accHistorys)){
            List<String> imeis = accHistorys.stream().map(AccHistoryDto::getImei).collect(Collectors.toList());
            List<CarDto> carDtoList = carService.getByImeis(imeis);
            carMap = carDtoList.stream().collect(Collectors.toMap(CarDto::getImei, carDto -> carDto));
        }
        for(AccHistoryDto accHistory: accHistorys) {
            //补充开始结束时间
            String initTime = DateTimeUtil.add(accHistory.getPointDt(), -accHistory.getTime(), Calendar.SECOND);
            accHistory.setStartTime(initTime);
            accHistory.setEndTime(accHistory.getPointDt());

            if (accHistory.getLat()!=null&&accHistory.getLon()!= null) {
                CoordinateDto coor = calibrateService.calCoordinate(accHistory.getLat(), accHistory.getLon(), accStaRequestDto.getMapType());
                accHistory.setLatc(coor.getLatc());
                accHistory.setLonc(coor.getLonc());
            }
            //通过map映射获取设备名称
//            CarDto carDto = carService.getByImei(accHistory.getImei());
            CarDto carDto = carMap.get(accHistory.getImei());
            String machineName = "-";
            if (carDto != null) {
                machineName = carDto.getMachineName();
            }
            accHistory.setMachineName(machineName);
            if (accHistory.getState() == 1){
                sum = sum + accHistory.getTime();
            }
        }
        JsonResult<List<AccHistoryDto>> result = JsonResponseUtil.succ(accHistorys, count);
        result.setTime(sum);
        return result;
    }


    /* 查询详细导出 */
    @ApiOperation(value = "查询详细导出")
    @GetMapping(value = "/queryDetailWithUserOrCarIdExport")
    @CommonRepeatRequestChecker
    public void queryDetailWithUserOrCarIdExport(AccStaRequestDto accStaRequestDto,HttpServletResponse response) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        Assert.hasLength(accStaRequestDto.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(accStaRequestDto.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        /** 体验用户判断 */
//        userService.demoCheck(user);
        accStaRequestDto.setPageIndex(null);
        accStaRequestDto.setPageSize(null);
        JsonResult<List<AccHistoryDto>> listJsonResult = this.queryDetailWithUserOrCarId(accStaRequestDto);
        List<AccHistoryDto> accHistorys = listJsonResult.getData();
        Long sum = listJsonResult.getTime();
        if (Objects.nonNull(accStaRequestDto.getCarId())||UserUtils.singleDevice(user)){
            CarDto carDto = carService.getByCarId(accStaRequestDto.getCarId());
            Optional.ofNullable(carDto).orElseThrow(()->new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
        }
        String tableHeaders = excelHeaderBuilderService.getAccStaDetailTableHeaders(user,accStaRequestDto.getStartTime(), accStaRequestDto.getEndTime(), sum);
        /*导出标题,国际化*/
        List<List<String>> result=new ArrayList<>();
        String lang=user.getLang().toUpperCase();
        String accOn = "ACC On";String accOff="ACC Off";
        Map<String, String> translate = new HashMap<>();
        String onLang = languageTransService.translate(TranslationTypeEnum.EXPORT.getType(), 58,lang);
        String offLang = languageTransService.translate(TranslationTypeEnum.EXPORT.getType(), 59,lang);
        translate.put(accOn,onLang);translate.put(accOff,offLang);
        int xh = 1;
        List<String> items;
        for(AccHistoryDto accHistory:accHistorys){
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(accHistory.getMachineName());
            items.add(accHistory.getImei());
            String status = Objects.equals(1, accHistory.getState()) ? translate.get(accOn) : translate.get(accOff);
            items.add(status);
            items.add(DateTimeUtil.convertUtc0ToLocalTime(accHistory.getStartTime(), user.getTimeZone(), user.getTimeScale()));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(accHistory.getEndTime(), user.getTimeZone(), user.getTimeScale()));
            items.add(languageTransService.getDateTimeString(accHistory.getTime(), lang));
            if(lang.contains("CN")){//国内
                items.add(PlatformConstant.interiorURL+PlatformConstant.latStr+accHistory.getLat()+"&"+PlatformConstant.lngStr+accHistory.getLon());
            }else{
                items.add(PlatformConstant.foreignURL+accHistory.getLat()+","+accHistory.getLon());
            }
            result.add(items);
        }
        if (!CollectionUtils.isEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcelByList(response,tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    /* 查询详细导出 */
    @ApiOperation(value = "ACC总打火时长（min）")
    @GetMapping(value = "/queryAccTotalTime")
    public JsonResult<AccTotalTimeRespDto> queryAccTotalTime(AccTotalTimeRequestDto accTotalTimeRequestDto) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        Assert.hasLength(accTotalTimeRequestDto.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(accTotalTimeRequestDto.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        Long sum = accHistoryService.queryAccTotalTime(accTotalTimeRequestDto);
        AccTotalTimeRespDto accTotalTimeRespDto = new AccTotalTimeRespDto();
        accTotalTimeRespDto.setSum(Objects.nonNull(sum)?sum / 60:0);
        return JsonResponseUtil.succ(accTotalTimeRespDto);
    }

    private void checkVerison(Long carId, Long entId) {
        TokenUser tokenUser = getTokenUser();
        if (carId!=null || UserUtils.singleDevice(tokenUser)){
            if (UserUtils.singleDevice(tokenUser)){
                carId = tokenUser.getUserId();
            }
            // 版本校验
            List<Long> validCarIds = carFunctionService.filterCarVersion(new RemoteValidCarVersionReqDto(Collections.singletonList(carId), SaasFunctionIdConstant.SAAS_FUNCTION_ACC_STATISTICS));
            if (CollectionUtils.isEmpty(validCarIds)) {
                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                        tokenUser.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
            return;
        } else if (entId == null){
            entId = tokenUser.getEntId();
        }
        // 版本校验
        Boolean versionCar = carFunctionService.checkEntVersionCar(SaasFunctionIdConstant.SAAS_FUNCTION_ACC_STATISTICS, entId, 0, null);
        if (!versionCar) {
            InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                    tokenUser.getEntId(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
            ).getData();
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }
    }

}