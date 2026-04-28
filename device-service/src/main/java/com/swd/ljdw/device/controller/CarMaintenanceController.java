package com.swd.ljdw.device.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.pojo.user.userdto.RemoteFkIdResDto;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.constant.CarMaintenanceConstant;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.dto.req.CarMaintenanceListReqDto;
import com.swd.ljdw.device.entity.pojo.CarMaintenance;
import com.swd.ljdw.device.entity.pojo.PositionTotalArchive;
import com.swd.ljdw.device.entity.pojo.PositionTotalArchiveLog;
import com.swd.ljdw.device.entity.pojo.query.CarMaintenanceReq;
import com.swd.ljdw.device.feign.PositionTotalArchiveLogService;
import com.swd.ljdw.device.feign.PositionTotalArchiveService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.CarMaintenanceService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.PositionService;
import com.swd.ljdw.device.util.StringUtil;
import com.swd.ljdw.device.util.validator.ValidatorUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.*;


/**
 *
 * @author saiuna
 * @date 2021-04-12 15:33:47
 */
@Api(tags = "车辆保养")
@RestController
@RequestMapping("/carMaintenance")
public class CarMaintenanceController extends AbstractController {
    @Autowired
    private CarMaintenanceService carMaintenanceService;

    @Autowired
    private AuthService authService;

    @Autowired
    private UserService userService;

    @Autowired
    private PositionService positionService;

    @Autowired
    private PositionTotalArchiveLogService positionTotalArchiveLogService;

    @Autowired
    private PositionTotalArchiveService positionTotalArchiveService;

    @Autowired
    private CarService carService;

    @ApiOperation("获取当前总里程记录")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆ID", required = false, dataType = "Long", dataTypeClass = Long.class)
    })
    @GetMapping("/getPositionTotalArchiveService")
    public JsonResult getPositionTotalArchiveService(@RequestParam("carId") Long carId) {
        TokenUser user = getTokenUser();
        Integer todayMileages = positionService.getTodayMileage(carId, user.getTimeZone());
        PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectById(carId);
        return JsonResponseUtil.succ( positionTotalArchive == null || positionTotalArchive.getMileages() == null ? todayMileages : positionTotalArchive.getMileages() + todayMileages);
    }

    /**
     * 列表
     * @author saiuna
     * @date 2021-04-12 15:33:47
     */
    @ApiOperation("里程保养记录 及 报表导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆编号", required = false, dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "machineName", value = "目标用户编号(默认自身)", required = false, dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "notice", value = "是否开启通知（默认为站内信）， 开启则额外进行邮件通知", required = false, dataType = "boolean", dataTypeClass = Boolean.class),
            @ApiImplicitParam(name = "disable", value = "是否禁用，默认false", required = false, dataType = "boolean", dataTypeClass = Boolean.class),
            @ApiImplicitParam(name = "invalid", value = "是否有效，超过了指定里程 及 指定提醒日期则视为失效", required = false, dataType = "boolean", dataTypeClass = Boolean.class),
            @ApiImplicitParam(name = "targetUserId", value = "目标用户编号", required = false, dataType = "long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "startTime", value = "保养日期的开始时间(UTC时间)", required = true, dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "endTime", value = "保养日期的结束时间(UTC时间)", required = true, dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "pageSize", value = "页面大小 默认20", required = false, dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "pageIndex", value = "页下标 默认1", required = false, dataType = "String", dataTypeClass = String.class)
    })
    @GetMapping("/list")
//   @RequiresPermissions("car:maintenance:list")
    public JsonResult<List<CarMaintenance>> list(CarMaintenanceReq req){
        TokenUser user = getTokenUser();
        if (StringUtil.isNotBlank(req.getStartTime()) && StringUtil.isNotBlank(req.getEndTime())) {
            ValidatorUtils.validParmsOfTime(req.getStartTime(), req.getEndTime());
        }
        if (StringUtil.isNotBlank(req.getMachineName())) {
            req.setMachineName(req.getMachineName().trim());
        }
        List<CarMaintenance> list = new ArrayList<>();
        if (Objects.equals(user.getUserType(), UserConstant.USER_TYPE_CAR)) {
            CarMaintenance maintenance = carMaintenanceService.getTopByCarId(user, user.getUserId());
            if (maintenance != null) {
                maintenance.setUserName(user.getNickName());
                list.add(maintenance);
            }
            return JsonResponseUtil.succ(list, list.size(), req);
        }


        if (req.getCarId() != null) {
//            authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, req.getCarId(), user.getParentId());
            CarMaintenance byCarId = carMaintenanceService.getByCarId(req.getCarId());
            if (byCarId != null) {
                PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectById(byCarId.getCarId());
                byCarId.setMileages(new BigDecimal(positionTotalArchive.getMileages()));
                byCarId.setUserName(user.getNickName());
                //校验判断保养状态返回
                checkMaintenanceStatus(byCarId);
                list.add(byCarId);
            }
            return JsonResponseUtil.succ(list, list.size(), req);
        }

        if (req.getTargetUserId() != null) {
//            authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_AGENT, req.getTargetUserId(), user.getParentId());
            UserDto userDto = userService.getByUserId(req.getTargetUserId());
            if (userDto == null) {
                return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
            }
        }

        req.setUserId(user.getUserId());
        req.setUserType(FkIdType.fromUserType(user.getUserType()));

        Map<String, Object> params = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);

        //添加状态筛选条件
        addParam(req, params);

        Integer count = carMaintenanceService.getListCount(params);
        if (count == 0) {
            return JsonResponseUtil.succ(list, count, req);
        }
        list.addAll(carMaintenanceService.getList(params));

        for (CarMaintenance maintenance : list) {
            PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectById(maintenance.getCarId());
            maintenance.setMileages(new BigDecimal(positionTotalArchive.getMileages()));
            maintenance.setUserName(user.getNickName());
            //校验判断保养状态返回
            checkMaintenanceStatus(maintenance);
        }
        return JsonResponseUtil.succ(list, count, req);
    }



    private void addParam(CarMaintenanceReq req, Map<String, Object> params) {
        if (req.getMaintenanceStatus() != null) {
            if (CarMaintenanceConstant.ENABLE_STATUS.equals(req.getMaintenanceStatus())) {
                req.setDisable(Boolean.FALSE);
            } else if (CarMaintenanceConstant.CLOSE_STATUS.equals(req.getMaintenanceStatus())) {
                req.setDisable(Boolean.TRUE);
            } else if (CarMaintenanceConstant.WARNED_STATUS.equals(req.getMaintenanceStatus())) {
                req.setDisable(Boolean.FALSE);
                params.put("state", "");
            } else if (CarMaintenanceConstant.EXPIRED_STATUS.equals(req.getMaintenanceStatus())) {
                req.setDisable(Boolean.TRUE);
                params.put("state", "");
            }
        }
    }


    private void checkMaintenanceStatus(CarMaintenance maintenance) {
        //判断保养状态
        if (StringUtil.isNotBlank(maintenance.getState())) {
            //判断是否禁用
            if (CarMaintenanceConstant.NOT_DISABLE.equals(maintenance.getDisable())) {
                maintenance.setMaintenanceStatus(CarMaintenanceConstant.WARNED_STATUS);
            } else {
                maintenance.setMaintenanceStatus(CarMaintenanceConstant.EXPIRED_STATUS);
            }
        } else {
            //判断是否禁用
            if (CarMaintenanceConstant.NOT_DISABLE.equals(maintenance.getDisable())) {
                maintenance.setMaintenanceStatus(CarMaintenanceConstant.ENABLE_STATUS);
            } else {
                maintenance.setMaintenanceStatus(CarMaintenanceConstant.CLOSE_STATUS);
            }
        }
    }

    /**
     * 获取车辆的保养记录
     * @author saiuna
     * @date 2021-04-12 15:33:47
     */
    @ApiOperation("获取车辆的保养设置信息")
    @ApiImplicitParam(name = "carId", value = "车俩编号", required = true, dataType = "Long", dataTypeClass = Long.class)
    @GetMapping("/getTopByCarId")
    public JsonResult<CarMaintenance> getTopByCarId(@RequestParam("carId") Long carId){
        TokenUser user = getTokenUser();
        return JsonResponseUtil.succ(carMaintenanceService.getTopByCarId(user, carId));
    }

    @ApiOperation("获取设备里程保养里程")
    @ApiImplicitParam(name = "carId", value = "车俩编号", required = true, dataType = "Long", dataTypeClass = Long.class)
    @GetMapping("/getMileage")
    @FunctionVersionCheck(functionId = 1018, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<Integer> getMileage(@RequestParam("carId") Long carId) {
        return JsonResponseUtil.succ(carMaintenanceService.getMileage(getTokenUser(), carId));
    }

    @ApiOperation("里程保养记录接口")
    @PostMapping("/listByPage")
    public JsonResult<List<CarMaintenance>> listByPage(@RequestBody CarMaintenanceListReqDto reqDto) {
        IPage<CarMaintenance> page = carMaintenanceService.listByPage(getTokenUser(), reqDto);
        return JsonResponseUtil.succ(page.getRecords(), Math.toIntExact(page.getTotal()));
    }

    @ApiOperation("里程保养记录接口（返回当前里程）")
    @PostMapping("/listByPageWithMileages")
    public JsonResult<List<CarMaintenance>> listByPageWithMileages(@RequestBody CarMaintenanceListReqDto reqDto) {
        IPage<CarMaintenance> page = carMaintenanceService.listByPageWithMileages(getTokenUser(), reqDto);
        return JsonResponseUtil.succ(page.getRecords(), Math.toIntExact(page.getTotal()));
    }

    /**
     * 列表导出
     * @author saiuna
     * @date 2021-04-12 15:33:47
     */
    @ApiOperation(value = "列表导出")
    @PostMapping("/export")
    @CommonRepeatRequestChecker
    public void export(@RequestBody CarMaintenanceListReqDto req, HttpServletResponse response){
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        carMaintenanceService.export(user, req, response);
    }

    @ApiOperation("设置车辆总里程")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆编号", required = true, dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "mileage", value = "总里程，必须大于0", required = true, dataType = "BigDecimal", dataTypeClass = BigDecimal.class)
    })
    @PutMapping("/editTotalMileage")
    //   @RequiresPermissions("car:maintenance:info")
    public JsonResult<Void> editTotalMileage(@RequestParam Long carId, Double mileage){
        TokenUser tokenUser = getTokenUser();
        if (Objects.isNull(mileage) || mileage <= 0.999d) {
            throw new BaseException(ErrorTranslateCode.MILEAGE_NULL_ERROR);
        }
        
        if (mileage.compareTo(new Integer(Integer.MAX_VALUE).doubleValue()) > 0) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        int mileageInt = mileage.intValue();
        carMaintenanceService.editTotalMileage(carId, mileageInt, tokenUser);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "获取总里程编辑记录")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "imei", value = "设备IMEI号", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "pageIndex", value = "当前页码，默认值为1", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "pageSize", value = "每页显示的记录数，默认值为20", dataType = "Integer", dataTypeClass = Integer.class)
    })
    @GetMapping("/getTotalMileageEditLog")
    public JsonResult getTotalMileageEditLog(@RequestParam("imei") String imei,
                                             @RequestParam(name = "pageIndex", defaultValue = "1") Integer pageIndex,
                                             @RequestParam(name = "pageSize", defaultValue = "20") Integer pageSize) {
        Assert.notNull(imei, DetailedErrorType.PARAM_IS_NULL);

        Integer count = positionTotalArchiveLogService.getCount(imei);
        List<PositionTotalArchiveLog> list = null;
        if (count > 0) {
            list = positionTotalArchiveLogService.getList(imei, pageIndex, pageSize);
        }
        JsonResult result = JsonResponseUtil.succ(list);
        result.setTotal(count);
        result.setPageIndex(pageIndex);
        result.setPageSize(pageSize);
        return result;
    }

    /**
     * 信息
     * @author saiuna
     * @date 2021-04-12 15:33:47
     */
    @ApiOperation(value = "获取维修记录信息")
    @ApiImplicitParam(name = "maintenanceId", value = "保养编号", dataType = "Long", dataTypeClass = Long.class)
    @GetMapping("/info")
//   @RequiresPermissions("car:maintenance:info")
    public JsonResult info(@RequestParam("maintenanceId") Long maintenanceId){
		CarMaintenance entity = carMaintenanceService.selectById(maintenanceId);
        return JsonResponseUtil.succ(entity);
    }

    /**
     * 保存
     * @author saiuna
     * @date 2021-04-12 15:33:47
     */
    @ApiOperation("新增保养提醒")
    @ApiImplicitParam(name = "carMaintenance", value = "车辆保养参数", dataType = "CarMaintenance", dataTypeClass = CarMaintenance.class)
    @PostMapping("/save")
    @FunctionVersionCheck(functionId = 1018, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
//    @RequiresPermissions("car:maintenance:save")
    public JsonResult<Void> save(@RequestBody CarMaintenance carMaintenance){
        TokenUser user = getTokenUser();
        if (carMaintenance.getCarId() == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        carMaintenanceService.save(user, carMaintenance);
        return JsonResponseUtil.succ();
    }

    /**
     * 修改
     * @author saiuna
     * @date 2021-04-12 15:33:47
     */
    @ApiOperation("更新保养设置")
    @PutMapping("/update")
//   @RequiresPermissions("car:maintenance:update")
    public JsonResult<Void> update(@RequestBody CarMaintenance carMaintenance){
        TokenUser user = getTokenUser();
        Long maintenanceId = carMaintenance.getMaintenanceId();
        if (maintenanceId == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        if (carMaintenance.getNextMileage() != null
                && (carMaintenance.getNextMileage().compareTo(BigDecimal.ZERO) < 0 || carMaintenance.getNextMileage().compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) > 0 )) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
        }

        CarMaintenance maintenance = carMaintenanceService.selectById(maintenanceId);
        if (Objects.isNull(maintenance)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        authService.checkDeviceAuth(user, maintenance.getCarId());

        //产品说要易主
        carMaintenance.setCarId(maintenance.getCarId());
        if (carMaintenance.getType() == null) {
            carMaintenance.setType(maintenance.getType());
        }
        if (carMaintenance.getNextMileage() == null) {
            carMaintenance.setNextMileage(maintenance.getNextMileage());
        }
        if (carMaintenance.getNextTime() == null) {
            carMaintenance.setNextTime(maintenance.getNextTime());
        }
        if (carMaintenance.getNotice() == null) {
            carMaintenance.setNotice(maintenance.getNotice());
        }
        if (carMaintenance.getRemark() == null) {
            carMaintenance.setRemark(maintenance.getRemark());
        }
        carMaintenanceService.update(carMaintenance);
        return JsonResponseUtil.succ();
    }

    /**
     * 根据保养记录删除
     */
    @ApiImplicitParams({
            @ApiImplicitParam(name = "maintenanceId", value = "车俩编号", required = true, dataType = "Long", dataTypeClass = Long.class)
    })
    @GetMapping("/delete")
    public JsonResult deleteBymaintenanceId(@RequestParam("maintenanceId") Long maintenanceId) {
        carMaintenanceService.removeById(maintenanceId);
        return JsonResponseUtil.succ();
    }

    /**
     * 批量禁用
     * @author saiuna
     * @date 2021-04-12 15:33:47
     */
    @ApiOperation(value = "批量禁用")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "maintenanceIds", value = "维修记录ID集合，逗号分隔", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "disable", value = "是否禁用", dataType = "Boolean", dataTypeClass = Boolean.class)
    })
    @PutMapping("/banBatch")
//   @RequiresPermissions("car:maintenance:delete")
    public JsonResult delete(String maintenanceIds, Boolean disable){
        TokenUser user = getTokenUser();
        if (StringUtil.isBlank(maintenanceIds)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        if (disable == null) {
            disable = Boolean.TRUE;
        }

        List<Long> carIdList = StringUtil.getLongList(maintenanceIds.trim());
        RemoteFkIdResDto resourceFkId = userService.getResourceFkId(user.getUserType(), user.getUserId(), user.getEntId());
        carMaintenanceService.banBatch(carIdList, disable, resourceFkId.getFkId(), resourceFkId.getFkIdType());
        return JsonResponseUtil.succ();
    }


}
