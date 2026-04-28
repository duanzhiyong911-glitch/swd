package com.swd.ljdw.device.controller;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.user.RemoteEmployeeService;
import com.swd.ljdw.api.pojo.RemoteCarUserReqDto;
import com.swd.ljdw.api.pojo.device.DepartmentDeviceCountReqDto;
import com.swd.ljdw.api.pojo.device.DepartmentDeviceCountResDto;
import com.swd.ljdw.api.pojo.device.DeviceOverviewVo;
import com.swd.ljdw.api.pojo.device.EnterpriseDeviceCountReqDto;
import com.swd.ljdw.api.pojo.device.EnterpriseDeviceCountResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarDto;
import com.swd.ljdw.api.pojo.device.RemoteCarFenceBoundGroupReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarFenceBoundGroupResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarGroupReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarIdReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarIdsByUserReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarImeiDto;
import com.swd.ljdw.api.pojo.device.RemoteCarImeiReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarPageDto;
import com.swd.ljdw.api.pojo.device.RemoteCarPastResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarPathPlanResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarStaDto;
import com.swd.ljdw.api.pojo.device.RemoteCarStaVo;
import com.swd.ljdw.api.pojo.device.RemoteCarStatisticResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarUserDTO;
import com.swd.ljdw.api.pojo.device.RemoteCarsByDeptPageReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByDeptReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByEntIdPageReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByObjectTypeAndIdReq;
import com.swd.ljdw.api.pojo.device.RemoteCarsByUserAndIdReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByUserIdPageReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByUserReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCountByEntIdReqDto;
import com.swd.ljdw.api.pojo.device.RemoteDeviceTypeResDto;
import com.swd.ljdw.api.pojo.device.RemoteExpireCarCountOverviewResDto;
import com.swd.ljdw.api.pojo.device.RemoteExpireCarCountOverviewResV2Dto;
import com.swd.ljdw.api.pojo.device.RemoteExpireCarCountReqDto;
import com.swd.ljdw.api.pojo.device.RemoteExpireCarCountResDto;
import com.swd.ljdw.api.pojo.device.RemoteFallbackVersionReqDto;
import com.swd.ljdw.api.pojo.device.RemoteFleetCarSta;
import com.swd.ljdw.api.pojo.device.RemoteGetCarGroupResDto;
import com.swd.ljdw.api.pojo.device.RemoteGetCarsByObjectTypeLimitDto;
import com.swd.ljdw.api.pojo.device.RemoteGetCarsBySubFlagLimitDto;
import com.swd.ljdw.api.pojo.device.RemoteListCarDtoByMachineTypeResDto;
import com.swd.ljdw.api.pojo.device.RemoteMachineTypeStaReqDto;
import com.swd.ljdw.api.pojo.device.RemoteMachineTypeStaResDto;
import com.swd.ljdw.api.pojo.device.RemoteMachineTypesReqDto;
import com.swd.ljdw.api.pojo.device.RemoteOfflineCarVo;
import com.swd.ljdw.api.pojo.device.RemoteOnlineStatusReqDto;
import com.swd.ljdw.api.pojo.device.RemoteOnlineStatusResDto;
import com.swd.ljdw.api.pojo.device.RemotePlatformUpdateReqDto;
import com.swd.ljdw.api.pojo.device.RemotePunchRecordReqDto;
import com.swd.ljdw.api.pojo.device.RemotePunchRecordResDto;
import com.swd.ljdw.api.pojo.device.RemoteQueryByObjectTypeAndNameAndImeiDto;
import com.swd.ljdw.api.pojo.device.RemoteQueryBySubFlagAndNameAndImeiDto;
import com.swd.ljdw.api.pojo.device.RemoteQueryExpireCarExport;
import com.swd.ljdw.api.pojo.device.RemoteValidImeiReqDto;
import com.swd.ljdw.api.pojo.device.RemoteValidInfoResVo;
import com.swd.ljdw.api.pojo.device.RemoteVideoCountStatReqDto;
import com.swd.ljdw.api.pojo.device.RemoteVideoCountStatResDto;
import com.swd.ljdw.api.pojo.device.api.CountDeviceByParentLinkListReqDto;
import com.swd.ljdw.api.pojo.device.api.CountDeviceByParentLinkListResDto;
import com.swd.ljdw.api.pojo.device.api.RemoteCarInfoApi;
import com.swd.ljdw.api.pojo.device.api.RemoteCarInfoApiVo;
import com.swd.ljdw.api.pojo.device.api.RemoteS711LMileageDto;
import com.swd.ljdw.api.pojo.device.api.RemoteS711LMileageVo;
import com.swd.ljdw.api.pojo.device.api.RemoteS722LCarDTO;
import com.swd.ljdw.api.pojo.device.api.RemoteS722LCarInfoVO;
import com.swd.ljdw.api.pojo.user.api.RemoteExportResDto;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.EntCountResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserperfenceDto;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.sync.CarJoin;
import com.swd.ljdw.commons.pojo.sync.SyncCarJoinMsg;
import com.swd.ljdw.commons.result.BaseResult;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.MD5PasswordUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.device.anno.Shared;
import com.swd.ljdw.device.anno.SqlInjectionCheck;
import com.swd.ljdw.device.constant.translate.CarStatusTranslate;
import com.swd.ljdw.device.constant.translate.DistributorDeviceHeaders;
import com.swd.ljdw.device.convertor.CarConvertor;
import com.swd.ljdw.device.convertor.CarGroupConvertor;
import com.swd.ljdw.device.convertor.ValidImeiConvertor;
import com.swd.ljdw.device.convertor.ValidImportInfoDtoConvertor;
import com.swd.ljdw.device.entity.dto.CarAddReqDto;
import com.swd.ljdw.device.entity.dto.CarDiagnosisResDto;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarGroupDto;
import com.swd.ljdw.device.entity.dto.CarGroupReq;
import com.swd.ljdw.device.entity.dto.CarListReq;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.dto.mid.CarAlarmSwitchDto;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.dto.mid.ValidImportInfoDto;
import com.swd.ljdw.device.entity.dto.req.DeleteCarImportBatchReqDto;
import com.swd.ljdw.device.entity.dto.req.DeleteCarImportReqDto;
import com.swd.ljdw.device.entity.dto.req.DeleteCarRefillBatchReqDto;
import com.swd.ljdw.device.entity.dto.req.DeleteCarRefillReqDto;
import com.swd.ljdw.device.entity.dto.req.DeleteCarUpgradeBatchReqDto;
import com.swd.ljdw.device.entity.dto.req.DeleteCarUpgradeReqDto;
import com.swd.ljdw.device.entity.dto.req.ExportDeviceReqDto;
import com.swd.ljdw.device.entity.dto.req.ExportDistributorDeviceReqDto;
import com.swd.ljdw.device.entity.dto.req.ExportGovernmentEnterpriseDeviceReqDto;
import com.swd.ljdw.device.entity.dto.req.ExportServiceProviderDeviceReqDto;
import com.swd.ljdw.device.entity.dto.req.GetCarListReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchDevicePageReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchDistributorDevicePageReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchGovernmentEnterpriseDevicePageReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchServiceProviderDevicePageReqDto;
import com.swd.ljdw.device.entity.dto.req.UpdateDetailReqDto;
import com.swd.ljdw.device.entity.dto.req.ValidImportImeiReqInfo;
import com.swd.ljdw.device.entity.dto.req.ValidRefillImeiReqDto;
import com.swd.ljdw.device.entity.dto.req.ValidUpgradeImeiReqDto;
import com.swd.ljdw.device.entity.dto.req.VideoStatusQueryReq;
import com.swd.ljdw.device.entity.dto.res.DeviceDetailResDto;
import com.swd.ljdw.device.entity.dto.res.ImportInfoResDto;
import com.swd.ljdw.device.entity.dto.res.RefillInfoResDto;
import com.swd.ljdw.device.entity.dto.res.SearchDevicePageResDto;
import com.swd.ljdw.device.entity.dto.res.SearchDistributorDevicePageResDto;
import com.swd.ljdw.device.entity.dto.res.SearchGovernmentEnterpriseDevicePageResDto;
import com.swd.ljdw.device.entity.dto.res.SearchServiceProviderDevicePageResDto;
import com.swd.ljdw.device.entity.dto.res.StatisticDepartmentDeviceCount;
import com.swd.ljdw.device.entity.dto.res.StatisticDeviceCount;
import com.swd.ljdw.device.entity.dto.res.StatisticEnterpriseDeviceCount;
import com.swd.ljdw.device.entity.dto.res.UpgradeInfoResDto;
import com.swd.ljdw.device.entity.dto.res.VideoStatusRes;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.pojo.BatchSetAlarmSwitchRespDto;
import com.swd.ljdw.device.entity.pojo.CarAllStatus;
import com.swd.ljdw.device.entity.pojo.CarBaseActive;
import com.swd.ljdw.device.entity.pojo.CarSta;
import com.swd.ljdw.device.entity.pojo.carTask.IotCardsVo;
import com.swd.ljdw.device.entity.pojo.dto.pathPlan.CarBusinessPathPlanOriginDto;
import com.swd.ljdw.device.entity.pojo.openApi.CarInfoApi;
import com.swd.ljdw.device.entity.pojo.openApi.CarInfoApiVo;
import com.swd.ljdw.device.entity.pojo.query.CarTaskReq;
import com.swd.ljdw.device.entity.pojo.tree.TreeCar;
import com.swd.ljdw.device.entity.pojo.vo.CarAlarmSwitchVo;
import com.swd.ljdw.device.entity.pojo.vo.CarOverviewVo;
import com.swd.ljdw.device.entity.pojo.vo.CarStatusCountVo;
import com.swd.ljdw.device.entity.pojo.vo.DeviceImageVo;
import com.swd.ljdw.device.entity.pojo.vo.OfflineCarVo;
import com.swd.ljdw.device.feign.CarAlarmSwitchService;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.feign.UserPerfenceService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.CarBluetoothService;
import com.swd.ljdw.device.service.CarGroupService;
import com.swd.ljdw.device.service.CarOfflineRedisService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.CarStatusService;
import com.swd.ljdw.device.service.CarUtilService;
import com.swd.ljdw.device.service.ExcelHeaderBuilderService;
import com.swd.ljdw.device.service.LanguageTransService;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.RenewalManageService;
import com.swd.ljdw.device.service.SupervisorDeviceRelationService;
import com.swd.ljdw.device.service.SupervisorDeviceService;
import com.swd.ljdw.device.service.VideoStatusService;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.CarBusinessUtil;
import com.swd.ljdw.device.util.ExportPDFUtils;
import com.swd.ljdw.device.util.LogUtil;
import com.swd.ljdw.device.util.NumberUtils;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.ResponseUtil;
import com.swd.ljdw.device.util.StringUtil;
import com.swd.ljdw.device.util.Text;
import com.swd.ljdw.device.util.validator.ValidatorUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;


/**
 * @author admin
 */
@Api(tags = "车辆管理")
@Slf4j
@RestController
@RequestMapping(RemoteCarService.PATH)
public class CarController extends AbstractController implements RemoteCarService {
    @Autowired
    private CarService carService;
    @Autowired
    private AuthService authService;
    @Autowired
    private MachineTypeService machineTypeService;
    @Autowired
    private CarAlarmSwitchService carAlarmSwitchService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private CarUtilService carUtilService;
    @Autowired
    private CarGroupService carGroupService;
    @Autowired
    private CarStatusService carStatusService;
    @Autowired
    private UserService userService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private RemoteEmployeeService remoteEmployeeService;
    @Autowired
    private SupervisorDeviceRelationService supervisorDeviceRelationService;
    @Autowired
    private SupervisorDeviceService supervisorDeviceService;
    @Autowired
    private UserPerfenceService userPerfenceService;
    @Autowired
    private CarOfflineRedisService carOfflineRedisService;
    @Autowired
    private CarBluetoothService carBluetoothService;
    @Autowired
    private RenewalManageService renewalManageService;
    @Autowired
    private VideoStatusService videoStatusService;

    @Value("${iot.url:http://prerelease.simcards.cn/OpenApi/getCardsByIccIds}")
    private String iotUrl;

    private static final int MAX_SEARCH_SIZE = 1000;
    private static final Integer IMPORT_TYPE = SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType();
    private static final Integer RENEW_TYPE = SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType();
    private static final Integer UPGRADE_TYPE = SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType();

    private static final Integer INSERT = 1;
    private static final Integer UPDATE = 2;
    private static final Integer DELETE = 3;

    @ApiOperation("获取视频设备实时状态")
    @PostMapping("/getVideoStatus")
    public JsonResult<List<VideoStatusRes>> getVideoStatus(@RequestBody @Valid VideoStatusQueryReq req) {
        return JsonResponseUtil.succ(videoStatusService.getVideoStatus(req));
    }

    @ApiOperation("获取车辆基本信息(单纯的车辆基本信息，不包含状态)")
    @ApiImplicitParam(name = "carId", value = "车辆编号", required = true, dataType = "Long", dataTypeClass = Long.class)
    @GetMapping("/info")
    public JsonResult<CarDto> queryCarInfo(@RequestParam("carId") Long carId) {
       TokenUser user = getTokenUser();

       Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
       //权限判断
       authService.checkDeviceAuth(user, carId);
       CarDto carDto = carService.getByCarId(carId);
       if (Objects.isNull(carDto)) {
           throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
       }
       carDto.setPassword(null);
       return JsonResponseUtil.succ(carDto);
    }

    @Override
    public JsonResult<com.swd.ljdw.api.pojo.device.api.CarDto> infoForApi(Long carId) {
        TokenUser user = getTokenUser();

        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        //权限判断
        authService.checkDeviceAuth(user, carId);
        CarDto carDto = carService.getByCarId(carId);
        if (Objects.isNull(carDto)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        carDto.setPassword(null);
        return JsonResponseUtil.succ(CarConvertor.INSTANCE.carDtoToApiCarDto(carDto));
    }

    /**
     * 设备列表-超超超多条件搜索
     * expireDay 默认7天
     * @author: saiuna
     * @Date: 2020/11/30  9:57
     */
    @ApiOperation("设备列表-超超超多条件搜索")
    @ApiImplicitParam(name = "req", value = "CarListReq", dataType = "CarListReq", dataTypeClass = CarListReq.class)
    @GetMapping("/getComplexList")
    @Deprecated
    public JsonResult getComplexList(CarListReq req) {
        TokenUser user = getTokenUser();
        Long userId = user.getUserId();
//		Integer mapType = req.getMapType() == null ? MapConstant.MAP_BAIDU : req.getMapType();
        if (req.getSubFlage() == null) {
            req.setSubFlage(Boolean.FALSE);
        }
        if (req.getTimeType() != null) {
            ValidatorUtils.validParmsOfTime(req.getStartTime(), req.getEndTime());
        }

        if (req.getTargetUserId() != null && !userId.equals(req.getTargetUserId())) {
            /**鉴权*/
            authService.authUserOperaCar(user.getUserType(), userId, UserConstant.ACCOUNT_AGENT, req.getTargetUserId());
        }
        Map<String, Object> complexList = carService.getComplexList(req, BeanUtil.copyToEntity(user, UserDto.class));
        // 体验账号显示固定数据
        if (Objects.equals(user.getRoleId(), RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId())) {
            carService.fixCarsData(complexList);
        }
        JsonResult result = JsonResponseUtil.succ(complexList.get("cars"));
        result.setTotal((int) complexList.get("count"));
        result.setPageIndex(req.getPageIndex());
        result.setPageSize(req.getPageSize());
        return result;
    }

    /**
     * 批量查询用户对应的设备列表
     * @return jsonResult
     */
    @ApiOperation(value = "批量查询用户对应的设备列表")
    @ApiImplicitParam(name = "req", value = "超多条件请求参数", dataType = "CarListReq", dataTypeClass = CarListReq.class)
    @GetMapping("getComplexListBatch")
    @Deprecated
    public JsonResult getComplexListBatch(CarListReq req) {
        TokenUser user = getTokenUser();
        Long userId = user.getUserId();
        List<Long> targetUserIds = req.getTargetUserIds();
        if (req.getSubFlage() == null) {
            req.setSubFlage(Boolean.FALSE);
        }
        if (req.getTimeType() != null) {
            ValidatorUtils.validParmsOfTime(req.getStartTime(), req.getEndTime());
        }
        UserDto userDto = BeanUtil.copyToEntity(user, UserDto.class);
        JsonResult result = JsonResponseUtil.succ();
        if (CollectionUtils.isNotEmpty(targetUserIds)) {
            List<CarAllStatus> resultCars = new ArrayList<>();
            int total = 0;
            for (Long targetUserId : targetUserIds) {
                if (!userId.equals(targetUserId)) {
                    /**鉴权*/
                    authService.authUserOperaCar(user.getUserType(), userId, UserConstant.ACCOUNT_AGENT, targetUserId);
                }
                req.setTargetUserId(targetUserId);
                Map<String, Object> complexList = carService.getComplexList(req, userDto);
                List<CarAllStatus> cars = (List<CarAllStatus>) complexList.get("cars");
                // 体验账号显示固定数据
                if (Objects.equals(user.getRoleId(), RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId())) {
                    carService.fixCarsData(complexList);
                }
                resultCars.addAll(cars);
                total += (int) complexList.get("count");
            }
            result = JsonResponseUtil.succ(resultCars);
            result.setTotal(total);
        } else {
            if (req.getTargetUserId() != null && !userId.equals(req.getTargetUserId())) {
                /**鉴权*/
                authService.authUserOperaCar(user.getUserType(), userId, UserConstant.ACCOUNT_AGENT, req.getTargetUserId());
            }
            Map<String, Object> complexList = carService.getComplexList(req, userDto);
            // 体验账号显示固定数据
            if (Objects.equals(user.getRoleId(), RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId())) {
                carService.fixCarsData(complexList);
            }
            result = JsonResponseUtil.succ(complexList.get("cars"));
            result.setTotal((int) complexList.get("count"));
        }
        result.setPageIndex(req.getPageIndex());
        result.setPageSize(req.getPageSize());
        return result;
    }

    /**
     * 获取高级搜索的导出数据, 可配置导出
     * @author saiuna
     * @Date: 2021/3/29  16:59
     */
    @ApiOperation("获取高级搜索的导出数据, 可配置导出")
    @ApiImplicitParam(name = "req", value = "CarListReq", dataType = "CarListReq", dataTypeClass = CarListReq.class)
    @RequestMapping(value = "/getComplexListExport", method = {RequestMethod.GET,RequestMethod.POST})
    @Deprecated
    public void getComplexListExport(CarListReq req, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        boolean accountCar = ValidatorUtils.checkAccountCar(user.getUserType());
        if (accountCar) {
            return;
        }
        if (req.getSubFlage() == null) {
            req.setSubFlage(Boolean.FALSE);
        }
        if (req.getTimeType() != null) {
            ValidatorUtils.validParmsOfTime(req.getStartTime(), req.getEndTime());
        }
        // TODO 修改权限校验
        // if (req.getTargetUserId() != null && !userId.equals(req.getTargetUserId()) && !user.getParentId().equals(UserConstant.ADMIN_PARENT_ID)) {
        //     /**鉴权*/
        //     authService.authUserOperaCar(user.getUserType(), userId, UserConstant.ACCOUNT_AGENT, req.getTargetUserId());
        // }
        carService.getComplexListExport(req, BeanUtil.copyToEntity(user, UserDto.class), response);
    }
    /**
     * 设备列表-超超超多条件搜索
     * expireDay 默认7天
     * @author: saiuna
     * @Date: 2020/11/30  9:57
     */
    @ApiOperation("设备列表-超超超多条件搜索")
    @ApiImplicitParam(name = "req", value = "车辆列表多条件搜索参数", dataType = "CarListReq", dataTypeClass = CarListReq.class)
    @PostMapping("/findComplexList")
    @Deprecated
    public JsonResult findComplexList(@RequestBody  CarListReq req) {
        TokenUser user = getTokenUser();
        Long userId = user.getUserId();
//		Integer mapType = req.getMapType() == null ? MapConstant.MAP_BAIDU : req.getMapType();
        if (req.getSubFlage() == null) {
            req.setSubFlage(Boolean.FALSE);
        }
        if (req.getTimeType() != null) {
            ValidatorUtils.validParmsOfTime(req.getStartTime(), req.getEndTime());
        }

        // TODO 修改权限校验
        if (req.getTargetUserId() != null && !userId.equals(req.getTargetUserId())) {
            /**鉴权*/
            authService.authUserOperaCar(user.getUserType(), userId, UserConstant.ACCOUNT_AGENT, req.getTargetUserId());
        }
        Map<String, Object> complexList = carService.getComplexList(req, BeanUtil.copyToEntity(user, UserDto.class));
        // 体验账号显示固定数据
        if (Objects.equals(user.getRoleId(), RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId())) {
            carService.fixCarsData(complexList);
        }
        JsonResult result = JsonResponseUtil.succ(complexList.get("cars"));
        result.setTotal((int) complexList.get("count"));
        result.setPageIndex(req.getPageIndex());
        result.setPageSize(req.getPageSize());
        return result;
    }

    /**
     * 获取高级搜索的导出数据, 可配置导出
     * @author saiuna
     * @Date: 2021/3/29  16:59
     */
    @ApiOperation(value = "获取高级搜索的导出数据, 可配置导出")
    @ApiImplicitParam(name = "req", value = "超多条件搜索", dataType = "CarListReq", dataTypeClass = CarListReq.class)
    @PostMapping("/findComplexListExport")
    public void findComplexListExport(@RequestBody CarListReq req, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        boolean accountCar = ValidatorUtils.checkAccountCar(user.getUserType());
        if (accountCar) {
            return;
        }
        if (req.getSubFlage() == null) {
            req.setSubFlage(Boolean.FALSE);
        }
        if (req.getTimeType() != null) {
            ValidatorUtils.validParmsOfTime(req.getStartTime(), req.getEndTime());
        }

        // TODO 修改权限校验
        // if (req.getTargetUserId() != null && !userId.equals(req.getTargetUserId()) && !user.getParentId().equals(UserConstant.ADMIN_PARENT_ID)) {
        //     /**鉴权*/
        //     authService.authUserOperaCar(user.getUserType(), userId, UserConstant.ACCOUNT_AGENT, req.getTargetUserId());
        // }
        carService.getComplexListExport(req, BeanUtil.copyToEntity(user, UserDto.class), response);
    }

    @ApiOperation("根据车辆id查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "Long", dataTypeClass = Long.class, required = true)
    })
    @Shared
    @GetMapping(value = "/getByCarId")
    public JsonResult<CarDto> getByCarId(@RequestParam Long carId) {
        TokenUser user = getTokenUser();
        //权限判断
//        authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, carId);
        CarDto carDto = carService.getByCarId(carId);
        if (carDto == null) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<CarStatusDto> carStatus = this.getStatusByCarIds(Collections.singletonList(carId));
        if (!carStatus.isEmpty()) {
            carDto.setCarStatus(carStatus.get(0));
        }
        carService.fillCarInfo(carDto, user);
        carDto.setPassword(null);
        return JsonResponseUtil.succ(carDto);
    }

    @ApiOperation("设备详情")
    @ApiImplicitParam(name = "carId", value = "车辆id（单设备用户登录时不传默认对应设备id，其他用户类型调用时必传）", dataType = "Long", dataTypeClass = Long.class)
    @GetMapping("/deviceDetail")
    public JsonResult<DeviceDetailResDto> deviceDetail(@RequestParam(value = "carId", required = false) Long carId) {
        TokenUser tokenUser = getTokenUser();
        if (Objects.equals(tokenUser.getUserType(), UserConstant.USER_TYPE_SAAS) || Objects.equals(tokenUser.getUserType(), UserConstant.USER_TYPE_CLIENT)) {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        } else if (Objects.equals(tokenUser.getUserType(), UserConstant.USER_TYPE_CAR)) {
            carId = tokenUser.getUserId();
        }
        return JsonResponseUtil.succ(carService.deviceDetail(tokenUser, carId));
    }

    /* 根据车辆id查询信息和狀態 */
    @ApiOperation("根据车辆id查询信息和狀態")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer", dataTypeClass = Integer.class)
    })
    @RequestMapping(value = "/getCarAndStatus", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult<CarDto> getCarAndStatus(Long carId,@RequestParam(defaultValue = "1", required = false) Integer mapType) {
        return JsonResponseUtil.succ(carService.getCarAndStatus(carId, mapType, true));
    }
    
    @Override
    public JsonResult<RemoteCarResDto> getCarAndStatusFeign(Long carId, @RequestParam(defaultValue = "1", required = false) Integer mapType) {
        CarDto car = carService.getCarAndStatus(carId, mapType, false);
        return JsonResponseUtil.succ(CarConvertor.INSTANCE.dto2RemoteDto(car));
    }

    @ApiOperation("根据imei号查询车辆信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "imei", value = "车辆imei号", required = true, dataType = "String", dataTypeClass = String.class)
    })
    @GetMapping(value = "/getByImei")
    public JsonResult<CarDto> getByImei(@RequestParam String imei) {
        TokenUser user = getTokenUser();
        CarDto car = carService.getByImei(imei);
        if (car == null) {
            return JsonResponseUtil.fail(ErrorTranslateCode.DEVICE_NOT_EXIST);
        }

        carService.fillCarInfo(car, user);
        CarStatusDto carStatus = new CarStatusDto();
        try {
            carStatus = carStatusService.getCarStatusByImei(car.getImei(), MapConstant.MAP_ORI);
        } catch (Exception e) {
            log.warn("查询车辆状态异常，imei={},exception={}", imei, e.getMessage());
        }
        car.setCarStatus(carStatus);
        car.setPassword(null);
        return JsonResponseUtil.succ(car);
    }

    @Override
    @ApiOperation("根据用户id查询车辆")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户Id", required = true, dataType = "Long", dataTypeClass = Long.class)
    })
    @RequestMapping(value = "/getByUserId", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<RemoteCarResDto>> getByUserId(Long userId) {
        TokenUser user = getTokenUser();
        if (userId == null) {
            userId = user.getEntId();
        }
        //用户间权限判断
//        authService.authUserOperaCar(user.getUserType(), user.getUserId(), null, userId);
        List<CarDto> carDtoList = carService.getByUserId(userId);
        return JsonResponseUtil.succ(BeanUtil.copyToList(carDtoList, RemoteCarResDto.class));
    }

    @ApiOperation(value = "导出用户车辆信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "recursion", value = "是否包含下级用户 默认false", defaultValue = "false", dataType = "Boolean", dataTypeClass = Boolean.class),
            @ApiImplicitParam(name = "userId", value = "用户ID", dataType = "Long", dataTypeClass = Long.class),
    })
    @RequestMapping(value = "/getByUserIdExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void getByUserIdExport(Boolean recursion, Long userId, HttpServletResponse response) {
        if (recursion == null) {
            recursion = false;
        }
        TokenUser user = getTokenUser();
        if (userId == null) {
            userId = user.getUserId();
        }
        List<List<String>> result = getByUserIdExportData(recursion, userId, user.getLang(), getTokenUser());
        ExportExcelUtils.exportExcelByList(response, null, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

//    @ApiOperation(value = "根据用户id查询车辆导出PDF格式")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "recursion", value = "是否包含下级用户", dataType = "Boolean", dataTypeClass = Boolean.class),
//            @ApiImplicitParam(name = "userId", value = "用户id", dataType = "Long", dataTypeClass = Long.class),
//    })
//    @RequestMapping(value = "/getByUserIdExportPDF", method = {RequestMethod.GET, RequestMethod.POST})
//    public void getByUserIdExportPDF(Boolean recursion, Long userId, HttpServletResponse response) {
//        if (recursion == null) {
//            recursion = false;
//        }
//        User user = getUser();
//        if (userId == null) {
//            userId = user.getUserId();
//        }
//
//        List<List<String>> result = getByUserIdExportData(recursion, userId, user.getLang(), getTokenUser());
//        ExportPDFUtils.exprotPDF(response, result, DateTimeUtil.getNowTimeyyyyMMdd());
//    }

    public List<List<String>> getByUserIdExportData(Boolean recursion, Long userId, String lang, TokenUser tokenUser) {
        // todo
        //导出标题国际化
        List<List<String>> result = new ArrayList<>();
        List<String> allList;
        lang = lang.toUpperCase();
        if (lang.contains("CN")) {
            String[] titles = {"序号", "设备", "设备号(IMEI)", "车牌号", "SIM卡号", "状态", "型号", "导入时间", "用户到期", "平台到期", "销售时间", "激活时间"};
            allList = Arrays.asList(titles);
        } else if (lang.contains("HK") || lang.contains("TW")) {
            String[] titles = {"序號", "設備", "設備號(IMEI)", "車牌號", "SIM卡號", "狀態", "型號", "導入時間", "用戶到期", "平臺到期", "銷售時間", "激活時間"};
            allList = Arrays.asList(titles);
        } else {
            String[] titles = {"NO.", "Target", "IMEI", "CarNO", "SIM Card", "Status", "Model", "Ex-Factory Date", "User Due", "Platform Due", "Sale Time", "Active Time"};
            allList = Arrays.asList(titles);
        }
        result.add(0, allList);
        List<CarDto> carDtoList = new ArrayList<>();

        //总数
        Integer count = carService.queryAllCarsByUserIdsPageCount(userId, recursion);
        if (count > 0) {
            carDtoList.addAll(carService.queryAllCarsByUserIdsPage(userId, recursion, count, 1));
        }
        if (!carDtoList.isEmpty()) {

            //获取已经激活的设备id
            List<Long> activeCarIds = new ArrayList<>();
            for (CarDto carDto : carDtoList) {
                if (carDto.getActiveTime() == null) {
                    continue;
                }
                activeCarIds.add(carDto.getCarId());
            }

            List<CarStatusDto> carStatus = this.getStatusByCarIds(activeCarIds);
            Map<Long, CarStatusDto> carStatusMap = new HashMap<>(carStatus.size() + 1);
            for (CarStatusDto cs : carStatus) {
                carStatusMap.put(cs.getCarId(), cs);
            }


            /**解析设备类型名称*/
            List<MachineType> machineTypes = machineTypeService.getAllByUserBuzType();
            Map<Integer, MachineType> machineTypeMap = new HashMap<>(machineTypes.size() + 1);
            for (MachineType m : machineTypes) {
                machineTypeMap.put(m.getMachineTypeId(), m);
            }

            int i = 1;
            for (CarDto carDto : carDtoList) {

                //拼装数据
                CarStatusDto cs = carStatusMap.get(carDto.getCarId());
                if (cs != null) {
                    carDto.setCarStatus(cs);
                }

                MachineType machineType = machineTypeMap.get(carDto.getMachineType());
                Map<Integer, String> translate = languageTransService.translate(CarStatusTranslate.TRANS_TYPE, CarStatusTranslate.TRANS_CODE_LIST, lang);
                Map<String, String> paramsTrans = CarBusinessUtil.getParamsTrans(carDto, translate);
                String[] paramArray = {
                        i + "",
                        carDto.getMachineName(),
                        carDto.getImei(),
                        carDto.getCarNO() == null ? "" : carDto.getCarNO(),
                        carDto.getSimNO(),
                        paramsTrans.get(ParameterConstant.STATUS),
                        machineType == null ? "" : machineType.getMachineTypeName(),
                        carDto.getJoinTime(),
                        carDto.getServiceTime(),
                        carDto.getPlatformTime(),
                        carDto.getSaleTime(),
                        carDto.getActiveTime()
                };
                result.add(Arrays.asList(paramArray));
                i++;
            }

        }
        return result;
    }

    /**
     * 根据车辆id查询车辆状态 简化版
     * @param targetCarIds
     * @return
     */
    public List<CarStatusDto> getStatusByCarIds(List<Long> targetCarIds) {
        List<CarStatusDto> carStatuses = new ArrayList<>();

        //哈希id
        List<String> hashIds = new ArrayList<>();
        for (Long carId : targetCarIds) {
            //查询所在网关队列名称
            String imei = carUtilService.getImeiByCarId(carId);
            if (imei != null) {
                hashIds.add(RedisUtil.getTerHashId(imei));
            }
        }

        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_TYPE);
        fieldList.add(RedisConstant.REDIS_TER_ONLINE);
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);

        Map<String, Map<String, String>> result = new HashMap<>(targetCarIds.size());
        int batchSize = 100;
        int totalSize = hashIds.size();
        int batch = (int) Math.ceil(totalSize * 1D / batchSize);
        for (int i = 0; i < batch; i++) {
            int startIndex = i * batchSize;
            int endIndex = (i + 1) * batchSize;
            if (endIndex > (totalSize - 1)) {
                endIndex = totalSize - 1;
            }
            result.putAll(redisService.getByHashIdsSlave(hashIds.subList(startIndex, endIndex + 1), fieldList));
        }

        if (result.size() == 0) {
            return carStatuses;
        }

        for (Long carId : targetCarIds) {
            String imei = carUtilService.getImeiByCarId(carId);
            Map<String, String> dataMap = result.get(RedisUtil.getTerHashId(imei));
            if (dataMap == null) {
                LogUtil.warn("redis无车辆信息数据carId=" + carId);
                continue;
            }

            String typeString = dataMap.get(RedisConstant.REDIS_TER_TYPE);
            String onlineString = dataMap.get(RedisConstant.REDIS_TER_ONLINE);
            String heartTimeString = dataMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);

            CarStatusDto carStatus = new CarStatusDto();
            //状态数据
            carStatus.setCarId(carId);
            carStatus.setOnline(0);

            if (StringUtil.isBlank(heartTimeString)) {
                continue;
            }
            carStatus.setHeartTime(Long.parseLong(heartTimeString));
            //默认是有线
            boolean wireless = false;
            if (typeString != null) {
                String[] field = typeString.split(",");
                if (field.length == 2) {
                    wireless = Integer.parseInt(field[1]) == 1;
                }
            }

            //无线设备就是30分钟，有线设备就是10分钟
            if (wireless) {
                carStatus.setOnline((Math.abs(System.currentTimeMillis() - carStatus.getHeartTime())) < 1800000 ? 1 : 0);
            } else {
                carStatus.setOnline((Math.abs(System.currentTimeMillis() - carStatus.getHeartTime())) < 600000 ? 1 : 0);
            }
            if (StringUtil.isNotBlank(onlineString)) {
                carStatus.setOnline(Integer.valueOf(onlineString));
            }
            carStatuses.add(carStatus);
        }
        return carStatuses;
    }

//    @ApiOperation("根据用户id分页查询车辆")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "userId", value = "用户id", dataType = "Long", dataTypeClass = Long.class),
//            @ApiImplicitParam(name = "rowCount", value = "行数", dataType = "Integer", dataTypeClass = Integer.class),
//            @ApiImplicitParam(name = "pageNO", value = "页码", dataType = "Integer", dataTypeClass = Integer.class),
//            @ApiImplicitParam(name = "recursion", value = "是否包含下级", dataType = "Boolean", dataTypeClass = Boolean.class),
//            @ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer", dataTypeClass = Integer.class)
//    })
//    @RequestMapping(value = "/getByUserIdPage", method = {RequestMethod.GET, RequestMethod.POST})
//    public JsonResult<List<CarDto>> getByUserIdPage(Long userId, Integer rowCount, Integer pageNO, Boolean recursion, Integer mapType) {
//        User user = getUser();
//
//        if (recursion == null) {
//            recursion = false;
//        }
//        if (userId == null) {
//            userId = user.getUserId();
//        }
//        if (rowCount == null) {
//            rowCount = 20;
//        }
//        if (pageNO == null) {
//            pageNO = 1;
//        }
//        if (mapType == null) {
//            mapType = MapConstant.MAP_BAIDU;
//        }
//
//        List<CarDto> carDtoList = new ArrayList<>();
//
//        //总数
//        Integer count = carService.queryBySubUserIdSPageCount(userId, recursion);
//
//        if (count > 0) {
//            carDtoList.addAll(carService.queryBySubUsersIdPage(userId, rowCount, pageNO, recursion));
//        }
//        //平装组名
//        for (CarDto carDto : carDtoList) {
//            if (carDto.getCarGroupId() != null) {
//                CarGroupDto carGroupDto = carGroupService.getByCarGroupId(carDto.getCarGroupId());
//                carDto.setName(carGroupDto.getName());
//            }
//
//            if (carDto.getUserId() != null) {
//                List<CarGroupDto> carGroupDtos = carGroupService.getByUserId(carDto.getUserId());
//                if (!carGroupDtos.isEmpty()) {
//                    carDto.setCarGroups(carGroupDtos);
//                }
//            }
//        }
//
//
//        //获取已经激活的设备id
//        List<Long> activeCarIds = new ArrayList<>();
//        for (CarDto carDto : carDtoList) {
//            if (carDto.getActiveTime() == null) {
//                continue;
//            }
//            activeCarIds.add(carDto.getCarId());
//        }
//        List<CarStatusDto> carStatus = carStatusService.getStatusByCarIds(activeCarIds, mapType);
//        Map<Long, CarStatusDto> carStatusMap = new HashMap<>(carStatus.size()+1);
//        for (CarStatusDto cs : carStatus) {
//            carStatusMap.put(cs.getCarId(), cs);
//        }
//        //平装数据
//        for (CarDto carDto : carDtoList) {
//            CarStatusDto cs = carStatusMap.get(carDto.getCarId());
//            if (cs != null) {
//                carDto.setCarStatus(cs);
//            }
//        }
//
//        JsonResult<List<CarDto>> result = JsonResponseUtil.succ(carDtoList);
//        result.setTotal(count);
//
//        return result;
//    }

    /*根据用户id分页查询车辆 (包含状态)*/
//    @ApiOperation(value = "根据用户id分页查询车辆 (包含状态)")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "userId", value = "用户id", dataType = "Long", dataTypeClass = Long.class),
//            @ApiImplicitParam(name = "rowCount", value = "每页数量", dataType = "Integer", dataTypeClass = Integer.class),
//            @ApiImplicitParam(name = "pageNO", value = "页码", dataType = "Integer", dataTypeClass = Integer.class)
//    })
//    @RequestMapping(value = "/getCarAndStateByUserIdPage", method = {RequestMethod.GET,RequestMethod.POST})
//    public JsonResult getCarAndStateByUserIdPage(Long userId,Integer rowCount,Integer pageNO) {
//        User user = getUser();
//        Integer timeZoneSecond = user.getTimeZoneSecond();
//        if (userId == null) {
//            userId = user.getUserId();
//        }
//        if (pageNO == null) {
//            pageNO = 1;
//        }
//        if (rowCount == null) {
//            rowCount =20;
//        }
//
//        List<CarAllStatus> cars = new ArrayList<CarAllStatus>();
//
//        /**总数*/
//        Integer count = carService.queryByUserIdPageCount(userId);
//
//        if (count >0) {
//            cars.addAll(carService.queryStateByUserIdPage(userId, rowCount, pageNO, timeZoneSecond));
//        }
//
//        JsonResult result = JsonResponseUtil.succ(cars);
//        result.setTotal(count);
//
//        return result;
//    }

    /**
     * 添加车辆
     */
    @ApiOperation(value = "添加车辆")
    @OperationLog(module = BusinessType.CAR, action = OperationType.INSERT)
    @RequestMapping(value = "/add", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Integer> add(@RequestBody CarAddReqDto carDto) {
        TokenUser user = getTokenUser();
        String lang = user.getLang();
        if (!UserConstant.ACCOUNT_ADMIN.equals(user.getUserType())) {
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }

        //校验
        Assert.notNull(carDto.getUserId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(carDto.getImei(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(carDto.getMachineType(), DetailedErrorType.PARAM_FORMAT_ERROR);
        Assert.hasLength(carDto.getMachineName(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(carDto.getPlatformTime(), DetailedErrorType.PARAM_IS_NULL);
        if (carDto.getImei().length() != 15) {
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }

        //校验设备类型
        Boolean isVaild = checkMachineType(carDto.getMachineType());
        if (Boolean.FALSE.equals(isVaild)) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        CarDto byImei = carService.getByImei(carDto.getImei());
        if (byImei != null) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_ALREADY_EXISTS);
        }

        //密码设置imei号后6位
        carDto.setPassword(MD5PasswordUtil.MD5(carDto.getImei().substring(9, 15)));
        //车牌号默认为空
        carDto.setCarNO("");
        if (carDto.getSimNO() == null) {
            carDto.setSimNO("");
        }
        if (carDto.getRemark() == null) {
            carDto.setRemark("");
        }
        CarDto car = CarConvertor.INSTANCE.saveDtoFromAddReq(carDto);
        car.setCustomExpireTime(carDto.getPlatformTime());
        car.setServiceTime(carDto.getPlatformTime());
        car.setEntId(user.getEntId());
        carService.insert(car);
        this.sendCarJoinMQ(Collections.singletonList(car), INSERT);
        return JsonResponseUtil.succ();
    }

    private Boolean checkMachineType(Integer machineTypeId) {
        if (machineTypeId == null || machineTypeId <= 0) {
            return Boolean.FALSE;
        }
        MachineType typeId = machineTypeService.getByMachineTypeId(machineTypeId);
        return typeId != null;
    }

    @ApiOperation("修改车辆信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "overSpeedSwitch", value = "超速告警开关", dataType = "Boolean", dataTypeClass = Boolean.class),
            @ApiImplicitParam(name = "overSpeedValue", value = "超速告警值", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "carAlarmSwitchesStr", value = "车辆预警文本", dataType = "String", dataTypeClass = String.class)
    })
    @RequiresPermissions("device:update")
    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
    @RequestMapping(value = "/update" , method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult update(@RequestBody CarDto car, Boolean overSpeedSwitch, Integer overSpeedValue, String carAlarmSwitchesStr) {
        TokenUser user = getTokenUser();
        /* 校验 */
        Assert.notNull(car.getCarId(), DetailedErrorType.PARAM_IS_NULL);

        CarDto carDB = carService.getByCarIdServiceTime(car.getCarId());
        if (carDB == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        /** 特定账号【宜农科技】权限判断 */
//        authService.authUserOperaCarSpecific(user,carDB);
        /** 权限判断 */
        authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, car.getCarId());
        //邮箱校验
        if(StringUtil.isNotBlank(car.getEmail())){
            if(!ValidatorUtils.isEmail(car.getEmail())){
                throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
            }
        }
        //APP端的车辆信息修改不涉及告警开关
        if (overSpeedSwitch != null && overSpeedValue != null) {
            if(overSpeedValue<=0) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        }
        List<CarAlarmSwitchDto> carAlarmSwitchList = new ArrayList<>(0);
        if(StringUtil.isNotBlank(carAlarmSwitchesStr)) {
            carAlarmSwitchList = JSONArray.parseArray(carAlarmSwitchesStr,CarAlarmSwitchDto.class);
            for(CarAlarmSwitchDto carAlarmSwitch:carAlarmSwitchList) {
                Assert.notNull(carAlarmSwitch.getType(), DetailedErrorType.PARAM_IS_NULL);
                Assert.notNull(carAlarmSwitch.getIsOpen(), DetailedErrorType.PARAM_IS_NULL);
                carAlarmSwitch.setCarId(car.getCarId());

                if (carAlarmSwitch.getType().equals(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED)) {
                    Assert.hasLength(carAlarmSwitch.getValue(), DetailedErrorType.PARAM_IS_NULL);
                    Integer overSpeed = Integer.valueOf(carAlarmSwitch.getValue());
                    if(overSpeed==null||overSpeed<=0) {
                        throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
                    }
                } else {
                    carAlarmSwitch.setValue("");
                }
            }
        }

        editCarDB(car, carDB);
        /** 服务时间 */
        if (car.getServiceTime() != null
                &&(carDB.getServiceTime()==null||DateTimeUtil.diffDays(car.getServiceTime(), carDB.getServiceTime())!=0)) {
            String oldServieTime = carDB.getServiceTime();
            carDB.setServiceTime(car.getServiceTime());
            carService.updateWithServiceTime(carDB, user, oldServieTime);
        }else {
            carService.update(carDB);
        }

        //APP端的车辆信息修改不涉及车辆告警开关
        if (overSpeedSwitch != null && overSpeedValue != null) {
            CarAlarmSwitchDto carAlarmSwitch = new CarAlarmSwitchDto();
            carAlarmSwitch.setCarId(car.getCarId());
            carAlarmSwitch.setIsOpen(overSpeedSwitch);
            carAlarmSwitch.setType(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED);
            carAlarmSwitch.setValue(String.valueOf(overSpeedValue));
            carAlarmSwitchService.edit(carAlarmSwitch);
        }

        //modify by xuejun on 2019-07-30
        if(StringUtil.isNotBlank(carAlarmSwitchesStr)) {
            carAlarmSwitchService.editBatch(car.getCarId(), carAlarmSwitchList);
        }

        return JsonResponseUtil.succ();
    }

    @ApiOperation("修改设备详情")
    @PostMapping("/updateDetail")
    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
    public JsonResult<Void> updateDetail(@RequestBody UpdateDetailReqDto reqDto) {
        Assert.notNull(reqDto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        carService.updateDetail(getTokenUser(), reqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(("获取图片"))
    @PostMapping("/getImage")
    @ApiImplicitParam(name = "carId", value = "车辆编号", required = true)
    public JsonResult<DeviceImageVo> getImage(@RequestParam String carId) {
        TokenUser user = getTokenUser();
        Assert.notNull(carId,  DetailedErrorType.PARAM_IS_NULL, user.getLang());
        DeviceImageVo deviceImageVo = carService.getImage(carId);
        return JsonResponseUtil.succ(deviceImageVo);
    }

    /**
     * 展示字段的开关
     * @author: saiuna
     * @Date: 2021/1/20  14:23
     */
    @ApiOperation("修改车辆-设置告警开关")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆编号", required = false, dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "carIds", value = "车辆id列表", required = false, dataType = "List", dataTypeClass = List.class),
            @ApiImplicitParam(name = "switches", value = "开关集合", required = false, dataType = "List", dataTypeClass = List.class),
    })
    // @RequiresPermissions("device:update")
    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
    @PutMapping("/update/switch")
    public JsonResult updateBussiness(@RequestBody CarAlarmSwitchVo switchVo) {
        TokenUser user = getTokenUser();
        String lang = user.getLang();
        Long carId = switchVo.getCarId();
        List<CarAlarmSwitchDto> switches = switchVo.getSwitches();
        if (CollectionUtils.isEmpty(switches)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        Assert.notNull(switchVo.getCarId(), DetailedErrorType.PARAM_IS_NULL);

        CarDto carDB = carService.getByCarIdServiceTime(carId);
        if (carDB == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        /** 权限判断 */
        authService.checkDeviceAuth(user, carId);

        for (CarAlarmSwitchDto carAlarmSwitch : switches) {
            carAlarmSwitch.setCarId(carId);

            //开关类型是超速、高低温报警、静止速度，且开关开启状态时，才需要校验值的合法范围
            //添加怠速校验
            if (!carAlarmSwitch.getIsOpen() || !CarAlarmSwitchConstant.CHECK_VALUE_CAR_ALARM_TYPE.contains(carAlarmSwitch.getType())) {
                carAlarmSwitch.setValue("");
                continue;
            }
            //添加怠速默认值
            if(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_IDLE_SHOW_OPEN.equals(carAlarmSwitch.getType())
                    && CharSequenceUtil.isEmpty(carAlarmSwitch.getValue())){
                carAlarmSwitch.setValue("3");
            }

            Assert.hasLength(carAlarmSwitch.getValue(), DetailedErrorType.PARAM_IS_NULL);
            boolean isUseful = CarAlarmSwitchConstant.CAR_ALARM_SWITCH_DRIVE_LIMITATION.equals(carAlarmSwitch.getType()) && // 是否是受限驾驶报警类型
                    carAlarmSwitch.getIsOpen() ? // 且是打开的状态
                    carAlarmSwitchService.checkValueIsTimeList(carAlarmSwitch.getValue(), lang) : // 校验value是否是正确的时间格式
                    (ValidatorUtils.isInteger(carAlarmSwitch.getValue()) || ValidatorUtils.isDouble(carAlarmSwitch.getValue())); // 校验value是否是正确的数字格式
            if (!isUseful) {
                return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL, carAlarmSwitch.getType());
            }
            if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED.equals(carAlarmSwitch.getType()) && Integer.parseInt(carAlarmSwitch.getValue()) <= 0) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            } else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_LOW_TEMPERATURE.equals(carAlarmSwitch.getType()) || CarAlarmSwitchConstant.CAR_ALARM_SWITCH_HIGH_TEMPERATURE.equals(carAlarmSwitch.getType())) {
                if (Integer.parseInt(carAlarmSwitch.getValue()) < -127 || Integer.parseInt(carAlarmSwitch.getValue()) > 127) {
                    return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
                }
            } else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_STATIC_SPEED_VALVE.equals(carAlarmSwitch.getType()) && ((Integer.parseInt(carAlarmSwitch.getValue()) < 0) || Integer.parseInt(carAlarmSwitch.getValue()) > 10)) {
                return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
            } else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_FATIGUE_DRIVING.intValue() == carAlarmSwitch.getType()){
                Integer value = Integer.valueOf(carAlarmSwitch.getValue());
                carAlarmSwitch.setValue(String.valueOf(value * 3600));
            } else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OIL_CHANGE.equals(carAlarmSwitch.getType())
                    && (!NumberUtils.isInteger(carAlarmSwitch.getValue()) || Integer.parseInt(carAlarmSwitch.getValue()) < 0 || Integer.parseInt(carAlarmSwitch.getValue()) > 299)) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE_JUDGMENT.equals(carAlarmSwitch.getType())
                    && (!NumberUtils.isInteger(carAlarmSwitch.getValue()) || Integer.parseInt(carAlarmSwitch.getValue()) < 61 || Integer.parseInt(carAlarmSwitch.getValue()) > 2)) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_IDLE_SHOW_OPEN.equals(carAlarmSwitch.getType())
                    && (!NumberUtils.isInteger(carAlarmSwitch.getValue()) || Integer.parseInt(carAlarmSwitch.getValue()) > 60 || Integer.parseInt(carAlarmSwitch.getValue()) < 1)) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_INSUFFICIENT_FUEL_ALERT.equals(carAlarmSwitch.getType())
                    && (!NumberUtils.isInteger(carAlarmSwitch.getValue()) || Integer.parseInt(carAlarmSwitch.getValue()) > 10000 || Integer.parseInt(carAlarmSwitch.getValue()) < 1)) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }

        }
        carAlarmSwitchService.editBatch(carId, switchVo.getSwitches());
        return JsonResponseUtil.succ();
    }

    /**
     * 维护用-批量修改设备的开关
     * @author: saiuna
     * @Date: 2021/1/28  10:56
     */
//    @ApiOperation(value = "维护用-批量修改设备的开关")
//    @ApiImplicitParam(name = "switchVo", value = "车辆平台告警开关", dataType = "CarAlarmSwitchVo", dataTypeClass = CarAlarmSwitchVo.class)
//    @RequiresPermissions("device:update")
//    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
//    @PutMapping(value = "/update/switchBatch")
//    public JsonResult updateSwitchBatch(@RequestBody CarAlarmSwitchVo switchVo) {
//        User user = getUser();
//        String lang = user.getLang();
//
//        if (!user.getParentId().equals(UserConstant.ADMIN_PARENT_ID)) {
//            return JsonResponseUtil.fail(DetailedErrorType.NO_DATA_PERMISSION);
//        }
//        List<CarAlarmSwitchDto> switches = switchVo.getSwitches();
//        List<Long> carIds = switchVo.getCarIds();
//        if (CollectionUtils.isEmpty(carIds)) {
//            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
//        }
//
////		/** 权限判断 */
////		authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, carId);
//
//        for (CarAlarmSwitchDto carAlarmSwitch : switches) {
//            if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED.equals(carAlarmSwitch)) {
//                Assert.hasLength(carAlarmSwitch.getValue(), DetailedErrorType.PARAM_IS_NULL);
//                boolean isNum = ValidatorUtils.isInteger(carAlarmSwitch.getValue());
//                if (!isNum) {
//                    return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL, carAlarmSwitch.getType());
//                }
//                Integer overSpeed = Integer.valueOf(carAlarmSwitch.getValue());
//                if (overSpeed <= 0) {
//                    throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
//                }
//                continue;
//            }
//        }
//        carAlarmSwitchService.editBatchByCarIds(carIds, switchVo.getSwitches());
//        return JsonResponseUtil.succ();
//    }

    private void editCarDB(CarDto car, CarDto carDB) {
        /** 设备名称 */
        if (car.getMachineName() != null) {
            carDB.setMachineName(car.getMachineName());
        }
        /** 车牌号 */
        if (car.getCarNO() != null) {
            carDB.setCarNO(car.getCarNO());
        }
        /** sim卡号 */
        if (car.getSimNO() != null) {
            carDB.setSimNO(car.getSimNO());
        }
        /** 车主姓名 */
        if (car.getDriverName() != null) {
            carDB.setDriverName(car.getDriverName());
        }
        /** 车主手机 */
        if (car.getDriverTel() != null) {
            carDB.setDriverTel(car.getDriverTel());
        }
        /** 车主邮箱 */
        if (car.getEmail() != null) {
            carDB.setEmail(car.getEmail());
        }
        /** 车主地址 */
        if (car.getAddress() != null) {
            carDB.setAddress(car.getAddress());
        }
        /** 备注 */
        if (car.getRemark() != null) {
            carDB.setRemark(car.getRemark());
        }
        /** 经销商备注 */
        if (car.getAgentRemark() != null) {
            carDB.setAgentRemark(car.getAgentRemark());
        }
        /** 车辆类型 */
        if (car.getCarType() != null) {
            carDB.setCarType(car.getCarType());
        }
        /** 油耗 */
        if (car.getFuelConsumption() != null) {
            carDB.setFuelConsumption(car.getFuelConsumption());
        }
        if (car.getImeiLoginFlag() != null) {
            carDB.setImeiLoginFlag(car.getImeiLoginFlag());
        }
        carDB.setUpdateTime(DateTimeUtil.getNowTime());
    }

    /* 根据用户id分页查询车辆 */
    @RequestMapping(value = "/getNotUseByUserIdsPage", method = {RequestMethod.GET, RequestMethod.POST})
    @ApiOperation(value = "根据用户id分页查询车辆")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户id", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "recursion", value = "是否包含下级用户", dataType = "Boolean", dataTypeClass = Boolean.class),
            @ApiImplicitParam(name = "rowCount", value = "每页条数", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "pageNO", value = "页码", dataType = "Integer", dataTypeClass = Integer.class)
    })
    public JsonResult<List<CarDto>> getNotUseByUserIdsPage(Long userId,
                                                           @RequestParam(required = false, defaultValue = "false") Boolean recursion,
                                                           @RequestParam(required = false,  defaultValue = "20")Integer rowCount,
                                                           @RequestParam(required = false, defaultValue = "1") Integer pageNO) {
        TokenUser user = getTokenUser();
        if (userId == null) {
            userId = user.getUserId();
        }
        List<CarDto> cars = new ArrayList<>();
        /* 总数 */
        Integer count = carService.queryNotUseByUserIdsPageCount(userId, recursion);
        if (count > 0) {
            cars.addAll(carService.queryNotUseByUserIdsPage(userId, recursion, rowCount, pageNO));
        }
        return JsonResponseUtil.succ(cars, count);
    }

    /* 过期分页查询 */
    @ApiOperation(value = "过期分页查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户id", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "recursion", value = "是否包含下级(默认包含)", dataType = "Boolean", dataTypeClass = Boolean.class),
            @ApiImplicitParam(name = "serviceState", value = "服务状态", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "type", value = "设备类型", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "startTime", value = "开始时间", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "rowCount", value = "每页行数", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "pageNO", value = "页数", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer", dataTypeClass = Integer.class)
    })
//    @RequestMapping(value = "/queryExpireCarPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<RemoteCarStaDto>> queryExpireCarPage(String token, Long userId,
                                         @RequestParam(required = false,defaultValue = "false") Boolean recursion,
                                         Integer serviceState,
                                         Integer type,
                                         Integer startTime, Integer endTime,
                                         @RequestParam (required = false,defaultValue = "20") Integer rowCount,
                                         @RequestParam (required = false,defaultValue = "1") Integer pageNO,
                                         @RequestParam (required = false,defaultValue = "1") Integer mapType) {
        TokenUser user = getTokenUser();
        if (userId == null) {
            userId = user.getUserId();
        }
        if(startTime==null||endTime==null){
            type = -1;
        } else {
            /*秒转换成日*/
            startTime=startTime/(24*3600);
            endTime=endTime/(24*3600);
        }
        List<CarSta> cars = new ArrayList<>();
        /* 总数 */
        Integer count = carService.queryExpireCarPageCount(userId, recursion, serviceState, type, startTime, endTime);
        if (count > 0) {
            cars.addAll(carService.queryExpireCarPage(userId, recursion, serviceState, type, startTime, endTime, rowCount, pageNO));
        }
        /*平装组名*/
        for(CarSta carSta:cars) {
            if (carSta.getCarGroupId()!=null) {
                CarGroupDto carGroup = carGroupService.getByCarGroupId(carSta.getCarGroupId());
                carSta.setName(Objects.nonNull(carGroup)?carGroup.getName():"");
            }
            if (carSta.getEntId()!=null) {
                List<CarGroupDto> carGroups = carGroupService.getByEntId(carSta.getEntId());
                if (CollectionUtils.isNotEmpty(carGroups)) {
                    carSta.setCarGroups(carGroups);
                }
            }
        }
        List<Long> activeCarIds = cars.stream().map(CarSta::getCarId).collect(Collectors.toList());
        List<CarStatusDto> carStatus = carStatusService.getStatusByCarIds(activeCarIds, mapType);
        Map<Long, CarStatusDto> carStausMap = new HashMap<>();
        for(CarStatusDto cs:carStatus) {
            carStausMap.put(cs.getCarId(), cs);
        }
        //平装数据
        for(CarSta carSta:cars) {
            CarStatusDto cs = carStausMap.get(carSta.getCarId());
            if (cs!=null) {
                carSta.setCarStatus(cs);
            }
        }
        return JsonResponseUtil.succ(cn.hutool.core.bean.BeanUtil.copyToList(cars,  RemoteCarStaDto.class), count);
    }

    /* 过期查询导出 */
    @ApiOperation(value = "过期查询导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户ID", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "recursion", value = "是否包含下级(默认包含)", dataType = "Boolean", dataTypeClass = Boolean.class),
            @ApiImplicitParam(name = "serviceState", value = "服务状态", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "typeEnm", value = "设备类型", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "startTime", value = "开始时间", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer", dataTypeClass = Integer.class)
    })
//    @RequestMapping(value = "/queryExpireCarExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void queryExpireCarExport(RemoteQueryExpireCarExport carExport) {
        Long userId = carExport.getUserId();
        TokenUser user = getTokenUser();
        if (userId == null) {
            userId = user.getUserId();
        }
        Integer startTime = carExport.getStartTime();
        Integer endTime = carExport.getEndTime();
        Integer type = carExport.getType();
        Boolean recursion = carExport.getRecursion();
        Integer serviceState = carExport.getServiceState();
        Integer mapType = carExport.getMapType();
        HttpServletResponse response = carExport.getResponse();
        if(startTime==null||endTime==null){
            type = -1;
        } else {
            Assert.notNull(startTime, DetailedErrorType.PARAM_IS_NULL);
            Assert.notNull(endTime, DetailedErrorType.PARAM_IS_NULL);
            /*秒转换成日*/
            startTime=startTime/(24*3600);
            endTime=endTime/(24*3600);
        }
        List<CarSta> cars = new ArrayList<CarSta>();
        /* 总数 */
        Integer count = carService.queryExpireCarPageCount(userId, recursion, serviceState, type, startTime, endTime);
        if (count > 0) {
            cars.addAll(carService.queryExpireCarPage(userId, recursion, serviceState, type, startTime, endTime, count, 1));
        }
        /*导出标题,国际化*/
        List<String[]> result=new ArrayList<String[]>();
        String lang=user.getLang().toUpperCase();
        if(lang.contains("CN")){
            String[] titiles={"序号","设备名称","设备号(IMEI)","SIM卡号","状态","平台到期","分组名","最后位置"};
            result.add(titiles);
        }else if(lang.contains("HK")||lang.contains("TW")){
            String[] titiles={"序號","設備名稱","設備號(IMEI)","SIM卡號","狀態","平臺到期","分組名","最後位置"};
            result.add(titiles);
        }else{
            String[]  titiles={"Serial Number", "Device Name", "Device Number (IMEI)", "SIM Card Number", "Status", "Platform Expiration", "Group Name", "Last Position"};
            result.add(titiles);
        }
        if(!cars.isEmpty()){
            int i=1;
            for(CarSta car:cars){
                List<Long> carIds = new ArrayList<Long>();
                carIds.add(car.getCarId());
                List<CarStatusDto> carStatus = carStatusService.getStatusByCarIds(carIds, mapType);
                if (!carStatus.isEmpty()) {
                    car.setCarStatus(carStatus.get(0));
                }
                /*获取状态*/
                String location = "";
                String carGroupNameString="";
                String expireString="";
                Boolean expire=DateTimeUtil.isExpired(car.getPlatformTime());
                if(lang.contains("CN")){
                    carGroupNameString ="默认组";
                    if (car.getCarStatus()!=null) {
                        location = car.getCarStatus().getLatc()+","+car.getCarStatus().getLonc();
                    }
                    if(expire){
                        expireString="过期";
                    }else{
                        expireString="正常";
                    }
                }else if(lang.contains("HK")||lang.contains("TW")){
                    carGroupNameString ="默認組";
                    if (car.getCarStatus()!=null) {
                        location = car.getCarStatus().getLatc()+","+car.getCarStatus().getLonc();
                    }
                    if(expire){
                        expireString="過期";
                    }else{
                        expireString="正常";
                    }
                }else{
                    carGroupNameString ="Default group";
                    if (car.getCarStatus()!=null) {
                        location = car.getCarStatus().getLatc()+","+car.getCarStatus().getLonc();
                    }
                    if(expire){
                        expireString="Have Expired";
                    }else{
                        expireString="Nomal";
                    }
                }
                /*获取分组名*/
                if (car.getCarGroupId()!=null) {
                    CarGroupDto carGroup = carGroupService.getByCarGroupId(car.getCarGroupId());
                    car.setName(carGroup.getName());
                }else {
                    car.setName(carGroupNameString);
                }

                String[] paramArray={i+"",car.getMachineName(),car.getImei(),car.getSimNO(),expireString,car.getPlatformTime(),car.getName(),location};
                result.add(paramArray);
                i++;
            }
        }

        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    /**过期查询导出PDF*/
//    @ApiOperation(value = "过期查询导出PDF")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "userId", value = "用户ID", dataType = "Long", dataTypeClass = Long.class),
//            @ApiImplicitParam(name = "recursion", value = "是否包含下级(默认包含)", dataType = "Boolean", dataTypeClass = Boolean.class),
//            @ApiImplicitParam(name = "serviceState", value = "服务状态", dataType = "Integer", dataTypeClass = Integer.class),
//            @ApiImplicitParam(name = "typeEnm", value = "设备类型", dataType = "Integer", dataTypeClass = Integer.class),
//            @ApiImplicitParam(name = "startTime", value = "开始时间", dataType = "Integer", dataTypeClass = Integer.class),
//            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "Integer", dataTypeClass = Integer.class),
//            @ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer", dataTypeClass = Integer.class)
//    })
//    @RequestMapping(value = "/queryExpireCarExportPDF", method = {RequestMethod.GET, RequestMethod.POST})
//    public void queryExpireCarExportPDF(Long userId,Boolean recursion,Integer serviceState,Integer type,Integer startTime,Integer endTime,Integer mapType,HttpServletResponse response) {
//
//        User user = getUser();
//        if (userId==null) {
//            userId = user.getUserId();
//        }
//        if (recursion==null) {
//            recursion = false;
//        }
//
//        if (mapType==null) {
//            mapType = MapConstant.MAP_BAIDU;
//        }
//
//        if(startTime==null||endTime==null){
//            type = -1;
//        }else {
//            Assert.notNull(startTime, DetailedErrorType.PARAM_IS_NULL);
//            Assert.notNull(endTime, DetailedErrorType.PARAM_IS_NULL);
//            /**秒转换成日*/
//            startTime=startTime/(24*3600);
//            endTime=endTime/(24*3600);
//        }
//
//        /**导出标题国际化*/
//        List<List<String>> result = new ArrayList<List<String>>();
//        String lang = user.getLang().toUpperCase();
//        List<String> allList = new ArrayList<String>();
//        if (lang.contains("CN")) {
//            String[] titles = {"序号","设备名称","设备号(IMEI)","SIM卡号","状态","平台到期","分组名","最后位置"};
//            allList = Arrays.asList(titles);
//        }else if (lang.contains("HK")||lang.contains("TW")) {
//            String[] titles = {"序號","設備名稱","設備號(IMEI)","SIM卡號","狀態","平臺到期","分組名","最後位置"};
//            allList = Arrays.asList(titles);
//        }else {
//            String[] titles = {"Serial Number", "Device Name", "Device Number (IMEI)", "SIM Card Number", "Status","Platform Expiration", "Group Name", "Last Position "};
//            allList = Arrays.asList(titles);
//        }
//        result.add(0,allList);
//
//        List<CarSta> cars = new ArrayList<CarSta>();
//        /**总数*/
//        Integer count = carService.queryExpireCarPageCount(userId, recursion, serviceState, type, startTime, endTime);
//        if (count >0) {
//            cars.addAll(carService.queryExpireCarPage(userId, recursion, serviceState, type, startTime, endTime, count, 1));
//        }
//
//        if(cars.size()>0){
//            int i=1;
//            for(CarSta car:cars){
//
//                List<Long> carIds = new ArrayList<Long>();
//                carIds.add(car.getCarId());
//                List<CarStatusDto> carStatus = carStatusService.getStatusByCarIds(carIds, mapType);
//                if (carStatus.size() >0) {
//                    car.setCarStatus(carStatus.get(0));
//                }
//                /**获取状态*/
//                String location = "";
//                String carGroupNameString="";
//                String expireString="";
//                Boolean expire=DateTimeUtil.isExpired(car.getPlatformTime());
//                if(lang.contains("CN")){
//                    carGroupNameString ="默认组";
//                    if (car.getCarStatus()!=null) {
//                        location = car.getCarStatus().getLatc()+","+car.getCarStatus().getLonc();
//                    }
//                    if(expire){
//                        expireString="过期";
//                    }else{
//                        expireString="正常";
//                    }
//                }else if(lang.contains("HK")||lang.contains("TW")){
//                    carGroupNameString ="默認組";
//                    if (car.getCarStatus()!=null) {
//                        location = car.getCarStatus().getLatc()+","+car.getCarStatus().getLonc();
//                    }
//                    if(expire){
//                        expireString="過期";
//                    }else{
//                        expireString="正常";
//                    }
//                }else{
//                    carGroupNameString ="Default group";
//                    if (car.getCarStatus()!=null) {
//                        location = car.getCarStatus().getLatc()+","+car.getCarStatus().getLonc();
//                    }
//                    if(expire){
//                        expireString="Have Expired";
//                    }else{
//                        expireString="Nomal";
//                    }
//                }
//                /**获取分组名*/
//                if (car.getCarGroupId()!=null) {
//                    CarGroupDto carGroup = carGroupService.getByCarGroupId(car.getCarGroupId());
//                    car.setName(carGroup.getName());
//                }else {
//                    car.setName(carGroupNameString);
//                }
//
//                String[] paramArray={i+"",car.getMachineName(),car.getImei(),car.getSimNO(),expireString,car.getPlatformTime(),car.getName(),location};
//                result.add(Arrays.asList(paramArray));
//                i++;
//            }
//        }
//
//        ExportPDFUtils.exprotPDF(response, result, DateTimeUtil.getNowTimeyyyyMMdd());
//    }

    @Override
    public JsonResult<List<RemoteCarStaDto>> queryOfflineCarPageApi(RemoteOfflineCarVo remoteOfflineCarVo){
        OfflineCarVo offlineCarVo = cn.hutool.core.bean.BeanUtil.copyProperties(remoteOfflineCarVo, OfflineCarVo.class);
        offlineCarVo.setEntId(remoteOfflineCarVo.getUserId());
        JsonResult<List<CarSta>> listJsonResult = this.queryOfflineCarPage(offlineCarVo);
        return JsonResponseUtil.succ(
                cn.hutool.core.bean.BeanUtil.copyToList(listJsonResult.getData(), RemoteCarStaDto.class),
                listJsonResult.getTotal(),
                listJsonResult.getPageSize(),
                listJsonResult.getPageIndex()
        );
    }

    /* 离线分页查询 */
    @ApiOperation("离线分页查询")
    @ApiImplicitParam(name = "offlineCarVo", value = "离线车辆实体", dataType = "OfflineCarVo", dataTypeClass = OfflineCarVo.class)
    @RequestMapping(value = "/queryOfflineCarPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarSta>> queryOfflineCarPage(OfflineCarVo offlineCarVo) {
        TokenUser user = getTokenUser();
        Assert.notNull(offlineCarVo, DetailedErrorType.PARAM_IS_NULL);
        if (StringUtils.isBlank(offlineCarVo.getStartTime())&&StringUtils.isBlank(offlineCarVo.getMinInterval())){
            Assert.notNull(offlineCarVo.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        }
        if (StringUtils.isBlank(offlineCarVo.getEndTime())&&StringUtils.isBlank(offlineCarVo.getMaxInterval())){
            Assert.notNull(offlineCarVo.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        }
        if (StringUtils.isNotBlank(offlineCarVo.getMinInterval())){
            offlineCarVo.setStartTime(offlineCarVo.getMinInterval());
        }
        if (StringUtils.isNotBlank(offlineCarVo.getMaxInterval())){
            offlineCarVo.setEndTime(offlineCarVo.getMaxInterval());
        }
        if(offlineCarVo.getStartTime().length()>8 || offlineCarVo.getEndTime().length()>8 ){
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (offlineCarVo.getEntId() == null) {
            offlineCarVo.setEntId(user.getEntId());
        }
        //单设备
        if (UserUtils.singleDevice(user)) {
            offlineCarVo.setCarId(user.getUserId());
        }
        /* 总数 */
        List<CarSta> cars = carService.queryOfflineCarPage(offlineCarVo);
        return JsonResponseUtil.succ(cars, offlineCarVo.getCount(), offlineCarVo.getPageIndex(), offlineCarVo.getPageSize());
    }

    /* 离线分页查询
     当前方案如果设备量过大，会导致redis压力过大，暂时搁置
    （具体的离线状态以redis为准，避免redis与tlastpos状态不同步的情况） */
    @Deprecated
    @ApiOperation("离线分页查询-Deprecated")
    @ApiImplicitParam(name = "offlineCarVo-Deprecated", value = "离线车辆实体", dataType = "OfflineCarVo", dataTypeClass = OfflineCarVo.class)
    @RequestMapping(value = "/queryOfflineCarPage-Deprecated", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarSta>> queryOfflineCarPageV2(OfflineCarVo offlineCarVo) {
        TokenUser user = getTokenUser();
        Assert.notNull(offlineCarVo, DetailedErrorType.PARAM_IS_NULL);
        if (StringUtils.isBlank(offlineCarVo.getStartTime())&&StringUtils.isBlank(offlineCarVo.getMinInterval())){
            Assert.notNull(offlineCarVo.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        }
        if (StringUtils.isBlank(offlineCarVo.getEndTime())&&StringUtils.isBlank(offlineCarVo.getMaxInterval())){
            Assert.notNull(offlineCarVo.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        }
        if (StringUtils.isNotBlank(offlineCarVo.getMinInterval())){
            offlineCarVo.setStartTime(offlineCarVo.getMinInterval());
        }
        if (StringUtils.isNotBlank(offlineCarVo.getMaxInterval())){
            offlineCarVo.setEndTime(offlineCarVo.getMaxInterval());
        }
        if(offlineCarVo.getStartTime().length()>8 || offlineCarVo.getEndTime().length()>8 ){
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (offlineCarVo.getEntId() == null) {
            offlineCarVo.setEntId(user.getEntId());
        }
        //总账号不允许包含下级
        if (offlineCarVo.getEntId()==1&&offlineCarVo.getRecursion()){
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        /* 总数 */
        CarOfflineRedisService.OfflineCarResult offlineCarResult = carOfflineRedisService.queryOfflineCarWithTotalFromRedis(offlineCarVo, false);
        return JsonResponseUtil.succ(offlineCarResult.getCars(), offlineCarResult.getTotalCount(), offlineCarVo.getPageIndex(), offlineCarVo.getPageSize());
    }

    /* 离线查询导出*/
    @ApiOperation(value = "离线查询导出")
    @ApiImplicitParam(name = "offlineCarVo", value = "离线车辆VO", dataType = "OfflineCarVo", dataTypeClass = OfflineCarVo.class)
    @RequestMapping(value = "/queryOffineCarExport", method = {RequestMethod.GET, RequestMethod.POST})
    @CommonRepeatRequestChecker
    public void queryOffineCarExport(OfflineCarVo offlineCarVo,HttpServletResponse response) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        Assert.notNull(offlineCarVo, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(offlineCarVo.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(offlineCarVo.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        if (StringUtils.isNotBlank(offlineCarVo.getMinInterval())){
            offlineCarVo.setStartTime(offlineCarVo.getMinInterval());
        }
        if (StringUtils.isNotBlank(offlineCarVo.getMaxInterval())){
            offlineCarVo.setEndTime(offlineCarVo.getMaxInterval());
        }
        if(offlineCarVo.getStartTime().length()>8 || offlineCarVo.getEndTime().length()>8 ){
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }
        if (offlineCarVo.getEntId() == null) {
            offlineCarVo.setEntId(user.getEntId());
        }
        /** 总数 */
        offlineCarVo.setOffset(null);
        offlineCarVo.setPageSize(null);
        offlineCarVo.setPageIndex(null);
        List<CarSta> cars = new ArrayList<>(carService.queryOfflineCarPage(offlineCarVo));
        /*导出标题,国际化*/
        String offlineStaTableHeaders = excelHeaderBuilderService.getOfflineStaTableHeaders(user.getLang());
        List<List<String>> result = new ArrayList<>();
        String lang = user.getLang().toUpperCase();
        Map<Integer, MachineType> machineTypeMap = new HashMap<>();
        List<MachineType> machineTypes = machineTypeService.getAllByUserBuzType();
        for (MachineType machineType : machineTypes) {
            machineTypeMap.put(machineType.getMachineTypeId(), machineType);
        }
        if (!cars.isEmpty()) {
            int i = 1;
            for (CarSta car : cars) {
                MachineType mc = machineTypeMap.get(car.getMachineType());
                List<String> items = new ArrayList<>();
                items.add(String.valueOf(i));
                items.add(car.getMachineName());
                items.add(car.getEntName());
                items.add(car.getImei());
                items.add(car.getSimNO());
                items.add(mc == null ? "" : mc.getMachineTypeName());
//                items.add(car.getPlatformTime());
//                items.add(car.getServiceTime());
                items.add(DateTimeUtil.convertUtc0ToLocalTime(car.getPlatformTime(),user.getTimeZone(),user.getTimeScale()));
                items.add(DateTimeUtil.convertUtc0ToLocalTime(car.getServiceTime(),user.getTimeZone(),user.getTimeScale()));
                items.add(DateTimeUtil.convertUtc0ToLocalTime(car.getPointDt(),user.getTimeZone(),user.getTimeScale()));
                items.add(DateTimeUtil.convertUtc0ToLocalTime(car.getDataDt(),user.getTimeZone(),user.getTimeScale()));
                items.add(DateTimeUtil.getDistanceTimes(car.getDataDt(), DateTimeUtil.getUTCNowTime(), lang));
                String place= PlatformConstant.foreignURL+ car.getLat()+","+ car.getLon();
                if (lang.contains("CN")) { //国内
                    place = PlatformConstant.interiorURL+PlatformConstant.latStr+ car.getLat()+"&"+PlatformConstant.lngStr+ car.getLon();
                }
                items.add(place);
                result.add(items);
                i++;
            }
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcelByList(response, offlineStaTableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);

    }

    /* 离线查询导出*/
    @Deprecated
    @ApiOperation(value = "离线查询导出")
    @ApiImplicitParam(name = "offlineCarVo-Deprecated", value = "离线车辆VO", dataType = "OfflineCarVo", dataTypeClass = OfflineCarVo.class)
    @RequestMapping(value = "/queryOffineCarExport-Deprecated", method = {RequestMethod.GET, RequestMethod.POST})
    @CommonRepeatRequestChecker
    public void queryOffineCarExportV2(OfflineCarVo offlineCarVo,HttpServletResponse response) {
        TokenUser user = getTokenUser();
        Assert.notNull(offlineCarVo, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(offlineCarVo.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(offlineCarVo.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        if (StringUtils.isNotBlank(offlineCarVo.getMinInterval())){
            offlineCarVo.setStartTime(offlineCarVo.getMinInterval());
        }
        if (StringUtils.isNotBlank(offlineCarVo.getMaxInterval())){
            offlineCarVo.setEndTime(offlineCarVo.getMaxInterval());
        }
        if(offlineCarVo.getStartTime().length()>8 || offlineCarVo.getEndTime().length()>8 ){
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }
        if (offlineCarVo.getEntId() == null) {
            offlineCarVo.setEntId(user.getEntId());
        }
        //单设备
        if (UserUtils.singleDevice(user)) {
            offlineCarVo.setCarId(user.getUserId());
        }
        Long entId = offlineCarVo.getEntId();
        //总账号不允许包含下级
        if (offlineCarVo.getEntId()==1&&offlineCarVo.getRecursion()){
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        /** 总数 */
        offlineCarVo.setOffset(null);
        offlineCarVo.setPageSize(null);
        offlineCarVo.setPageIndex(null);
//        List<CarSta> cars = new ArrayList<>(carService.queryOfflineCarPage(offlineCarVo));
        CarOfflineRedisService.OfflineCarResult offlineCarResult = carOfflineRedisService.queryOfflineCarWithTotalFromRedis(offlineCarVo, true);
        List<CarSta> cars=offlineCarResult.getCars();
        /*导出标题,国际化*/
        String offlineStaTableHeaders = excelHeaderBuilderService.getOfflineStaTableHeaders(user.getLang());
        List<List<String>> result = new ArrayList<>();
        String lang = user.getLang().toUpperCase();
        Map<Integer, MachineType> machineTypeMap = new HashMap<>();
        List<MachineType> machineTypes = machineTypeService.getAllByUserBuzType();
        for (MachineType machineType : machineTypes) {
            machineTypeMap.put(machineType.getMachineTypeId(), machineType);
        }
        setUserPerfence(user);
        if (!cars.isEmpty()) {
            int i = 1;
            for (CarSta car : cars) {
                MachineType mc = machineTypeMap.get(car.getMachineType());
                List<String> items = new ArrayList<>();
                items.add(String.valueOf(i));
                items.add(car.getMachineName());
                items.add(car.getEntName());
                items.add(car.getImei());
                items.add(car.getSimNO());
                items.add(mc == null ? "" : mc.getMachineTypeName());
                items.add(DateTimeUtil.convertUtc0ToLocalTime(car.getPlatformTime(), user.getTimeZone(), user.getTimeScale()));
                items.add(DateTimeUtil.convertUtc0ToLocalTime(car.getServiceTime(), user.getTimeZone(), user.getTimeScale()));
                items.add(DateTimeUtil.getDistanceTimes(car.getDataDt(), DateTimeUtil.getUTCNowTime(), lang));
                result.add(items);
                i++;
            }
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcelByList(response, offlineStaTableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);

    }

    private String getTimeScale(Long entId) {
        RemoteUserperfenceDto perfence = userPerfenceService.queryByUserIdAndPerfenceId(entId, UserPerfenceConstant.TIME_SCALE);
        if (perfence != null) {
            return perfence.getPerfenceString();
        } else {
            return UserPerfenceConstant.TIME_SCALE_24.toString();
        }
    }

    /**离线导出PDF*/
    @ApiOperation(value = "离线导出PDF")
    @ApiImplicitParam(name = "offlineCarVo", value = "离线车辆VO", dataType = "OfflineCarVo", dataTypeClass = OfflineCarVo.class)
    @RequestMapping(value = "/queryOffineCarExportPDF", method = {RequestMethod.GET, RequestMethod.POST})
    public void queryOffineCarExportPDF(OfflineCarVo offlineCarVo,HttpServletResponse response) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        Assert.notNull(offlineCarVo, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(offlineCarVo.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(offlineCarVo.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        if (StringUtils.isNotBlank(offlineCarVo.getMinInterval())){
            offlineCarVo.setStartTime(offlineCarVo.getMinInterval());
        }
        if (StringUtils.isNotBlank(offlineCarVo.getMaxInterval())){
            offlineCarVo.setEndTime(offlineCarVo.getMaxInterval());
        }
        if(offlineCarVo.getStartTime().length()>8 || offlineCarVo.getEndTime().length()>8 ){
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }
        if (offlineCarVo.getEntId() == null) {
            offlineCarVo.setEntId(user.getEntId());
        }
        /** 总数 */
        offlineCarVo.setOffset(null);
        offlineCarVo.setPageSize(null);
        offlineCarVo.setPageIndex(null);
        List<CarSta> cars = new ArrayList<>(carService.queryOfflineCarPage(offlineCarVo));

        /*导出标题,国际化*/
        List<List<String>> result = new ArrayList<List<String>>();
        String lang=user.getLang().toUpperCase();
        List<String> allList = new ArrayList<String>();
        if(lang.contains("CN")){
            String[] titiles={"序号","设备名称","所属客户","设备号(IMEI)","SIM卡号","型号","平台到期","用户到期","当前定位时间","离线开始时间","离线时长"};
            allList = Arrays.asList(titiles);
        }else if(lang.contains("HK")||lang.contains("TW")){
            String[] titiles={"序號","設備名稱","所屬客戶","設備號(IMEI)","SIM卡號","型號","平臺到期","用戶到期","當前定位時間","離線開始時間","離線時長"};
            allList = Arrays.asList(titiles);
        }else{
            String[]  titiles={"Serial Number", "Equipment Name", "Owned Customer", "Equipment Number (IMEI)", "SIM Card Number", "Model",
                    "Platform Expiration", "User Expiration","GPS Update Time","Offline start time", "Offline duration"};
            allList = Arrays.asList(titiles);
        }

        result.add(0, allList);
        Map<Integer, String> machineTypeMap = machineTypeService.getMachineTypeMapWithName();
        if(cars.size()>0){
            int i=1;
            for(CarSta car:cars){
                String[] paramArray={i+"",car.getMachineName(),car.getName(),car.getImei(),car.getSimNO(),machineTypeMap.getOrDefault(car.getMachineType(), ""),
                        DateTimeUtil.convertUtc0ToLocalTime(car.getPlatformTime(),user.getTimeZone(),user.getTimeScale()),
                        DateTimeUtil.convertUtc0ToLocalTime(car.getServiceTime(),user.getTimeZone(),user.getTimeScale()),
                        DateTimeUtil.convertUtc0ToLocalTime(car.getPointDt(),user.getTimeZone(),user.getTimeScale()),
                        DateTimeUtil.convertUtc0ToLocalTime(car.getDataDt(),user.getTimeZone(),user.getTimeScale()),
                        DateTimeUtil.getDistanceTimes(car.getDataDt(), DateTimeUtil.getUTCNowTime(), lang)};
                result.add(Arrays.asList(paramArray));
                i++;
            }
        }
        ExportPDFUtils.exprotPDF(response, result, DateTimeUtil.getNowTimeyyyyMMdd());
    }

    /**离线导出PDF*/
    @Deprecated
    @ApiOperation(value = "离线导出PDF")
    @ApiImplicitParam(name = "offlineCarVo-Deprecated", value = "离线车辆VO", dataType = "OfflineCarVo", dataTypeClass = OfflineCarVo.class)
    @RequestMapping(value = "/queryOffineCarExportPDF-Deprecated", method = {RequestMethod.GET, RequestMethod.POST})
    public void queryOffineCarExportPDFV2(OfflineCarVo offlineCarVo,HttpServletResponse response) {
        TokenUser user = getTokenUser();
        Assert.notNull(offlineCarVo, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(offlineCarVo.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(offlineCarVo.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        if (StringUtils.isNotBlank(offlineCarVo.getMinInterval())){
            offlineCarVo.setStartTime(offlineCarVo.getMinInterval());
        }
        if (StringUtils.isNotBlank(offlineCarVo.getMaxInterval())){
            offlineCarVo.setEndTime(offlineCarVo.getMaxInterval());
        }
        if(offlineCarVo.getStartTime().length()>8 || offlineCarVo.getEndTime().length()>8 ){
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }
        if (offlineCarVo.getEntId() == null) {
            offlineCarVo.setEntId(user.getEntId());
        }
        //总账号不允许包含下级
        if (offlineCarVo.getEntId()==1&&offlineCarVo.getRecursion()){
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        //单设备
        if (UserUtils.singleDevice(user)) {
            offlineCarVo.setCarId(user.getUserId());
        }
        /** 总数 */
        offlineCarVo.setOffset(null);
        offlineCarVo.setPageSize(null);
        offlineCarVo.setPageIndex(null);
//        List<CarSta> cars = new ArrayList<>(carService.queryOfflineCarPage(offlineCarVo));
        CarOfflineRedisService.OfflineCarResult offlineCarResult = carOfflineRedisService.queryOfflineCarWithTotalFromRedis(offlineCarVo, true);
        List<CarSta> cars=offlineCarResult.getCars();

        /*导出标题,国际化*/
        List<List<String>> result = new ArrayList<List<String>>();
        String lang=user.getLang().toUpperCase();
        List<String> allList = new ArrayList<String>();
        if(lang.contains("CN")){
            String[] titiles={"序号","设备名称","所属客户","设备号(IMEI)","SIM卡号","型号","平台到期","用户到期","离线时长"};
            allList = Arrays.asList(titiles);
        }else if(lang.contains("HK")||lang.contains("TW")){
            String[] titiles={"序號","設備名稱","所屬客戶","設備號(IMEI)","SIM卡號","型號","平臺到期","用戶到期","離線時長"};
            allList = Arrays.asList(titiles);
        }else{
            String[]  titiles={"Serial Number", "Equipment Name", "Owned Customer", "Equipment Number (IMEI)", "SIM Card Number", "Model", "Platform Expiration", "User Expiration", "Offline duration"};
            allList = Arrays.asList(titiles);
        }

        result.add(0, allList);
        Map<Integer, String> machineTypeMap = machineTypeService.getMachineTypeMapWithName();
        if(cars.size()>0){
            int i=1;
            for(CarSta car:cars){
                String[] paramArray={i+"",car.getMachineName(),car.getName(),car.getImei(),car.getSimNO(),machineTypeMap.getOrDefault(car.getMachineType(), "")
                        ,car.getPlatformTime(),car.getServiceTime(),DateTimeUtil.getDistanceTimes(car.getDataDt(), DateTimeUtil.getUTCNowTime(), lang)};
                result.add(Arrays.asList(paramArray));
                i++;
            }
        }
        ExportPDFUtils.exprotPDF(response, result, DateTimeUtil.getNowTimeyyyyMMdd());
    }

    /* 静止分页查询 */
    @ApiOperation(value = "静止分页查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户ID", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "recursion", value = "是否包含下级", dataType = "Boolean", dataTypeClass = Boolean.class),
            @ApiImplicitParam(name = "startTime", value = "开始时间", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "rowCount", value = "每页数量", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "pageNO", value = "页码", dataType = "Integer", dataTypeClass = Integer.class)
    })
    @RequestMapping(value = "/queryStopCarPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarSta>> queryStopCarPage(Long userId,
                                       @RequestParam(required = false,  defaultValue = "false") Boolean recursion,
                                       Integer startTime, Integer endTime,@RequestParam (required = false, defaultValue = "20") Integer rowCount,
                                       @RequestParam  (required = false, defaultValue = "1") Integer pageNO) {
        TokenUser user = getTokenUser();
        Assert.notNull(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(endTime, DetailedErrorType.PARAM_IS_NULL);
        if (userId == null) {
            userId = user.getUserId();
        }
        List<CarSta> cars = new ArrayList<>();
        /* 总数 */
        Integer count = carService.queryStopCarPageCount(userId, recursion, startTime, endTime);
        if (count > 0) {
            cars.addAll(carService.queryStopCarPage(userId, recursion, startTime, endTime, rowCount, pageNO));
        }
        return JsonResponseUtil.succ(cars, count);
    }

    /**静止导出excel*/
    @ApiOperation(value = "静止导出excel")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户ID", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "recursion", value = "是否包含下级，默认为false", dataType = "Boolean", dataTypeClass = Boolean.class),
            @ApiImplicitParam(name = "startTime", value = "开始时间", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "Integer", dataTypeClass = Integer.class)
    })
    @RequestMapping(value = "queryStopCarExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void queryStopCarExport(Long userId, Boolean recursion, Integer startTime, Integer endTime,HttpServletResponse response) {
        TokenUser tokenUser = getTokenUser();
        Assert.notNull(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(endTime, DetailedErrorType.PARAM_IS_NULL);

        if (userId == null) {
            userId = tokenUser.getUserId();
        }

        if (recursion == null) {
            recursion = false;
        }


        /*导出标题,国际化*/
        List<String[]> result=new ArrayList<String[]>();
        String lang=tokenUser.getLang().toUpperCase();
        if(lang.contains("CN")){
            String[] titiles={"序号","设备名称","所属客户","设备号(IMEI)","SIM卡号","型号","平台到期","用户到期","静止时长"};
            result.add(titiles);
        }else if(lang.contains("HK")||lang.contains("TW")){
            String[] titiles={"序號","設備名稱","所屬客戶","設備號(IMEI)","SIM卡號","型號","平臺到期","用戶到期","靜止時長"};
            result.add(titiles);
        }else{
            String[]  titiles={"Serial Number", "Equipment Name", "Owned Customer", "Equipment Number (IMEI)", "SIM Card Number", "Model", "Platform Expiration", "User Expiration", "Still Duration"};
            result.add(titiles);
        }

        List<CarSta> cars = new ArrayList<CarSta>();

        /** 总数 */
        Integer count = carService.queryStopCarPageCount(userId, recursion, startTime, endTime);

        if (count > 0) {
            cars.addAll(carService.queryStopCarPage(userId, recursion, startTime, endTime, count, 1));
        }

        Map<Integer, MachineType> machineTypeMap = new HashMap<Integer, MachineType>();
        List<MachineType>machineTypes =  machineTypeService.getAllByUserBuzType();
        for(MachineType machineType:machineTypes) {
            machineTypeMap.put(machineType.getMachineTypeId(), machineType);
        }
        if(cars.size()>0){
            int i = 1;
            for(CarSta car:cars){
                if (car.getCarGroupId()!=null) {
                    CarGroupDto  carGroup = carGroupService.getByCarGroupId(car.getCarGroupId());
                    car.setName(carGroup.getName());
                }else {
                    car.setName(tokenUser.getNickName());
                }
                MachineType mc = machineTypeMap.get(car.getMachineType());
                String[] paramArray={i+"",car.getMachineName(),car.getName(),car.getImei(),car.getSimNO(),mc==null?"":mc.getMachineTypeName(),car.getPlatformTime(),car.getServiceTime(),DateTimeUtil.getDistanceTimes(car.getDataDt(), DateTimeUtil.getUTCNowTime(), lang)};
                result.add(paramArray);
                i++;
            }
        }

        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    /**静止导出PDF*/
//    @ApiOperation(value = "静止导出PDF")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "userId", value = "用户ID", dataType = "Long", dataTypeClass = Long.class),
//            @ApiImplicitParam(name = "recursion", value = "是否包含下级，默认为false", dataType = "Boolean", dataTypeClass = Boolean.class),
//            @ApiImplicitParam(name = "startTime", value = "开始时间", dataType = "Integer", dataTypeClass = Integer.class),
//            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "Integer", dataTypeClass = Integer.class)
//    })
//    @RequestMapping(value = "queryStopCarExportPDF", method = {RequestMethod.GET, RequestMethod.POST})
//    public void queryStopCarExportPDF(Long userId, Boolean recursion, Integer startTime, Integer endTime,HttpServletResponse response) {
//        User user = getUser();
//        TokenUser tokenUser = getTokenUser();
//        Assert.notNull(startTime, DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(endTime, DetailedErrorType.PARAM_IS_NULL);
//        if (userId == null) {
//            userId = user.getUserId();
//        }
//        if (recursion == null) {
//            recursion = false;
//        }
//        /*导出标题,国际化*/
//        List<List<String>> result = new ArrayList<List<String>>();
//        List<String> allList = new ArrayList<String>();
//        String lang=user.getLang().toUpperCase();
//        if(lang.contains("CN")){
//            String[] titiles={"序号","设备名称","所属客户","设备号(IMEI)","SIM卡号","型号","平台到期","用户到期","静止时长"};
//            allList = Arrays.asList(titiles);
//        }else if(lang.contains("HK")||lang.contains("TW")){
//            String[] titiles={"序號","設備名稱","所屬客戶","設備號(IMEI)","SIM卡號","型號","平臺到期","用戶到期","靜止時長"};
//            allList = Arrays.asList(titiles);
//        }else{
//            String[]  titiles={"Serial Number", "Equipment Name", "Owned Customer", "Equipment Number (IMEI)", "SIM Card Number", "Model", "Platform Expiration", "User Expiration", "Still Duration"};
//            allList = Arrays.asList(titiles);
//        }
//
//        result.add(0, allList);
//
//        List<CarSta> cars = new ArrayList<CarSta>();
//
//        /** 总数 */
//        Integer count = carService.queryStopCarPageCount(userId, recursion, startTime, endTime);
//
//        if (count > 0) {
//            cars.addAll(carService.queryStopCarPage(userId, recursion, startTime, endTime, count, 1));
//        }
//        Map<Integer, MachineType> machineTypeMap = new HashMap<Integer, MachineType>();
//        List<MachineType> machineTypes = machineTypeService.getAllByUserBuzType();
//        for(MachineType machineType:machineTypes) {
//            machineTypeMap.put(machineType.getMachineTypeId(), machineType);
//        }
//        if(cars.size()>0){
//            int i=1;
//            for(CarSta car:cars){
//                if (car.getCarGroupId()!=null) {
//                    CarGroupDto  carGroup = carGroupService.getByCarGroupId(car.getCarGroupId());
//                    car.setName(carGroup.getName());
//                }else {
//                    car.setName(user.getName());
//                }
//                MachineType mc = machineTypeMap.get(car.getMachineType());
//                String[] paramArray={i+"",car.getMachineName(),car.getName(),car.getImei(),car.getSimNO(),mc==null?"":mc.getMachineTypeName(),car.getPlatformTime(),car.getServiceTime(),DateTimeUtil.getDistanceTimes(car.getDataDt(), DateTimeUtil.getUTCNowTime(), lang)};
//                result.add(Arrays.asList(paramArray));
//                i++;
//            }
//        }
//        ExportPDFUtils.exprotPDF(response, result, DateTimeUtil.getNowTimeyyyyMMdd());
//    }

    @ApiOperation(value = "删除车辆信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆ID", dataType = "Long", dataTypeClass = Long.class)
    })
    @RequiresPermissions("device:delete")
    @OperationLog(module = BusinessType.CAR, action = OperationType.DELETE)
    @RequestMapping(value = "/del", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult del(Long carId) {
        TokenUser user = getTokenUser();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);

        /** 权限判断 */
		authService.checkDeviceAuth(user, carId);

        CarDto car = carService.getByCarId(carId);

        if (car != null) {
            log.info("设备删除,删除设备相关数据：{},操作者信息：{}", car.getImei(), JSONObject.toJSONString(user));
            carService.del(carId);
        }

        return JsonResponseUtil.succ();
    }

//	@RequiresPermissions("device:delete:batch")
    @ApiOperation("批量删除设备")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carIds", value = "车辆id集合", dataType = "String", dataTypeClass = String.class)
    })
    @OperationLog(module = BusinessType.CAR, action = OperationType.DELETE)
    @RequestMapping(value = "/delBatch", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult delBatch(String carIds) {
        Assert.hasLength(carIds, DetailedErrorType.PARAM_IS_NULL);

        List<Long> carIdArray=StringUtil.getLongList(carIds);
        log.info("批量删除设备：{},操作者信息：{}", JSONArray.toJSONString(carIds), JSONObject.toJSONString(getTokenUser()));
        for(Long carId:carIdArray){
            carService.del(carId);
            // 删除监管员里的设备
            supervisorDeviceRelationService.deleteByCarId(carId);
        }
        // 删除蓝牙设备
        carBluetoothService.deleteByCarIds(carIdArray);
        renewalManageService.del(carIdArray);

        SyncCarJoinMsg syncCarJoinMsg = new SyncCarJoinMsg();
        syncCarJoinMsg.setDeleteList(carIdArray.stream().map(carId -> {
                    CarJoin carJoin = new CarJoin();
                    carJoin.setCarId(carId);
                    return carJoin;
                }
        )
        .collect(Collectors.toList()));
        mqProducer.sendSyncCarJoinMsg(syncCarJoinMsg);

        return JsonResponseUtil.succ();
    }

    @ApiOperation("批量删除设备（并发版本）")
    @ApiImplicitParam(name = "parentLink", value = "企业层级路径前缀", required = true, dataType = "string")
    @OperationLog(module = BusinessType.CAR, action = OperationType.DELETE)
    @RequestMapping(value = "/delBatchAsync", method = RequestMethod.POST)
    public JsonResult delBatchAsync(@RequestParam("parentLink") String parentLink) {
        log.info("批量删除设备（并发版本）：{},操作者信息：{}", parentLink, JSONObject.toJSONString(getTokenUser()));
        carService.delCarBatchAsync(parentLink);
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("重置密码")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "password", value = "密码", dataType = "String", dataTypeClass = String.class)
    })
//    @RequiresPermissions("device:reset:password")
    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
    @RequestMapping(value = "/resetPsw", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> resetPsw(Long carId, String password) {
        TokenUser userToken = getTokenUser();
        //校验
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);

        if (StringUtil.isBlank(password)) {
            password = "123456";
        }
        //权限判断
        authService.checkDeviceAuth(userToken, carId);
        carService.updatePsw(carId, password);
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<Void> resetPswForApi(Long id, String password) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        //权限判断
        authService.checkDeviceAuth(tokenUser, id);
        carService.updatePsw(id, password);
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<RemoteExportResDto> getByUserIdForExport(Boolean recursion, Long userId) {
        return JsonResponseUtil.succ(carService.getByUserIdForExport(recursion, userId));
    }

    @ApiOperation(value = "重置密码")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "imeis", value = "设备IMEI号，多个使用英文逗号隔开", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "password", value = "密码", dataType = "String", dataTypeClass = String.class)
    })
    @RequiresPermissions("device:reset:password")
    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
    @RequestMapping(value = "/resetPsws", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Integer> resetPsws(String imeis, String password) {
        carService.resetPsws(imeis, password);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "设置型号")
    @RequestMapping(value = "/setMachineType", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Integer> setMachineType() {
        List<String> machineTypes = Text.readText("C:\\data.txt");
        for (String machineType : machineTypes) {
            String[] fields = machineType.split(";");
            if (fields.length == 3) {
                LogUtil.info(machineType);
                redisService.set(RedisUtil.getTerHashId(fields[0]), RedisConstant.REDIS_TER_TYPE, fields[1] + "," + fields[2]);
            }
        }
        return JsonResponseUtil.succ();
    }


    @ApiOperation(value = "上月导入的设备量")
    @RequestMapping(value = "/lastMonthImportCount", method = {RequestMethod.GET, RequestMethod.POST})
    public void lastMonthImportCount(HttpServletResponse response) {
        Integer count = carService.getLastMonthImportCount();
        count = count == null ? 0 : count;
        ResponseUtil.print(response, "上月设备导入总量：" + count);
    }


    /**--------------------------------------------自定义任务--数据导出 Start-----------------------------------------------**/


    /**
     * 自定义任务
     */
    @ApiOperation(value = "自定义任务")
    @ApiImplicitParam(name = "req", value = "车辆任务请求参数", dataType = "CarTaskReq", dataTypeClass = CarTaskReq.class)
    @PostMapping("/task/export")
    @Deprecated
    public JsonResult taskExport(CarTaskReq req) {
        TokenUser user = getTokenUser();
        if (!req.getAllFlage() && StringUtil.isBlank(req.getBaseParams())) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        carService.handleTaskExport(req, BeanUtil.copyToEntity(user, UserDto.class));
        return JsonResponseUtil.succ();
    }


    /**--------------------------------------------自定义任务--数据导出 end -----------------------------------------------**/

    /**
     * 获取iccid状态
     */
    @ApiOperation("获取车辆基本信息(单纯的车辆基本信息，不包含状态)")
    @ApiImplicitParam(name = "carId", value = "车辆编号", required = true, dataType = "Long", dataTypeClass = Long.class)
    @GetMapping("/getIccidState")
    public JsonResult<IotCardsVo> getIccidState(@RequestParam Long carId) {
        //长度应该为20，规则不清晰
        TokenUser user = getTokenUser();
        authService.checkDeviceAuth(user, carId);
        CarDto car = carService.getByCarId(carId);
        if(car==null) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (StringUtil.isBlank(car.getIccid()) && StringUtil.isBlank(car.getSimNO())) {
            return JsonResponseUtil.succ();
        }
        List<String> cardNosOrIccIds = StringUtil.isNotBlank(car.getIccid()) ?
                Lists.newArrayList(car.getIccid()) : Lists.newArrayList(car.getSimNO());

        List<IotCardsVo> iotIccidData = CarBusinessUtil.getIotIccidData(cardNosOrIccIds, iotUrl);
        IotCardsVo iotCardsVo;
        if (!iotIccidData.isEmpty()) {
            iotCardsVo = iotIccidData.get(0);
            if (iotCardsVo.getAbnormal() != 0) {
                //3: 异常
                iotCardsVo.setExpireType(3);
            }else if (StringUtil.isNotBlank(iotCardsVo.getExpireTime())) {
                String expireTime = iotCardsVo.getExpireTime();
                try {
                    long days = DateTimeUtil.diffDays(expireTime, DateTimeUtil.getNowTime());
                    if (days > 30) {
                        iotCardsVo.setExpireType(1);
                    } else {
                        iotCardsVo.setExpireType(2);
                    }
                } catch (Exception e) {
                    iotCardsVo.setExpireType(-1);
                }
            } else {
                iotCardsVo.setExpireType(-1);
            }
        } else {
            //-1 无返回值
            iotCardsVo = new IotCardsVo(car.getIccid(), -1, -1);
        }
        return JsonResponseUtil.succ(iotCardsVo);
    }
    
    /**
     * 设备诊断
     *
     * @param carId 车辆id
     */
    @ApiOperation(value = "设备诊断")
    @ApiImplicitParam(name = "carId", value = "车辆ID", dataType = "Long", dataTypeClass = Long.class, required = true)
    @GetMapping("/getCarDiagnosis")
    public JsonResult<CarDiagnosisResDto> getCarDiagnosis(@RequestParam("carId") Long carId) {
        TokenUser user = getTokenUser();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        authService.checkDeviceAuth(user, carId);
        CarDiagnosisResDto carDiagnosisResDto = carStatusService.getCarDiagnosisByCarId(carId);
        return JsonResponseUtil.succ(carDiagnosisResDto);
    }

    @ApiOperation("轨迹回放-获取车辆列表信息")
    @PostMapping("/getCarList")
    public JsonResult<List<CarDto>> getCarList(@RequestBody GetCarListReqDto reqDto) {
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(carService.getCarList(tokenUser, reqDto));
    }

    @Override
    @GetMapping(value = "/getByImeiFeign")
    public JsonResult<RemoteCarResDto> getByImeiFeign(@RequestParam("imei") String imei) {
        CarDto carDto = carService.getByImei(imei);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(carDto, RemoteCarResDto.class));
    }

    @Override
    @GetMapping(value = "/getByCarIdFeign")
    public JsonResult<RemoteCarResDto> getByCarIdFeign(@RequestParam("carId") Long carId) {
        CarDto carDto = carService.getByCarId(carId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(carDto, RemoteCarResDto.class));
    }

    @Override
    @GetMapping(value = "/getOpenCarByCarId")
    public JsonResult<RemoteCarResDto> getOpenCarByCarId(@RequestParam("carId") Long carId) {
        CarDto carDto = this.getByCarId(carId).getData();
        return JsonResponseUtil.succ(cn.hutool.core.bean.BeanUtil.copyProperties(carDto, RemoteCarResDto.class));
    }

    @Override
    @GetMapping(value = "/getCustomExpireTimeByCarId")
    public JsonResult<String> getCustomExpireTimeByCarId(@RequestParam("carId") Long carId) {
        return JsonResponseUtil.succ(carService.getCustomExpireTimeByCarId(carId));
    }

    @Override
    @PostMapping("/getImeisByMachineType")
    public JsonResult<RemotePunchRecordResDto> getImeisByMachineType(@RequestBody RemotePunchRecordReqDto reqDto) {
        List<String> imeiList = carService.getImeisByMachineType(reqDto.getMachineTypes(), reqDto.getEntId(), reqDto.getActive(), reqDto.getSubFlag(), reqDto.getGroupId());
        RemotePunchRecordResDto resDto = new RemotePunchRecordResDto(imeiList);
        return JsonResponseUtil.succ(resDto);
    }

    @Override
    @PostMapping("/listCarDtoByMachineType")
    public JsonResult<RemoteListCarDtoByMachineTypeResDto> listCarDtoByMachineType(@RequestBody RemotePunchRecordReqDto reqDto) {
        List<CarDto> carDtos = carService.listCarDtoByMachineType(reqDto.getMachineTypes(), reqDto.getEntId(), reqDto.getActive(), reqDto.getSubFlag(), reqDto.getGroupId());
        List<com.swd.ljdw.api.pojo.location.third.CarDto> carDtoList = cn.hutool.core.bean.BeanUtil.copyToList(carDtos, com.swd.ljdw.api.pojo.location.third.CarDto.class);
        RemoteListCarDtoByMachineTypeResDto resDto = new RemoteListCarDtoByMachineTypeResDto(carDtoList);
        return JsonResponseUtil.succ(resDto);
    }

    @Override
    @PostMapping("/queryExpireCarPageCount")
    public JsonResult<RemoteExpireCarCountResDto> queryExpireCarPageCount(@RequestBody RemoteExpireCarCountReqDto reqDto) {
        Integer expireCarPageCount = carService.queryExpireCarPageCount(reqDto.getUserId(), reqDto.getRecursion(),
                reqDto.getServiceState(), reqDto.getType(), reqDto.getStartTime(), reqDto.getEndTime());
        RemoteExpireCarCountResDto resDto = new RemoteExpireCarCountResDto(expireCarPageCount);
        return JsonResponseUtil.succ(resDto);
    }

    @Override
    @PostMapping("/queryExpireCount")
    public JsonResult<RemoteExpireCarCountResDto> queryExpireCount(@RequestBody RemoteExpireCarCountReqDto reqDto) {
        Integer expireCount = carService.queryExpireCount(reqDto.getUserId(), reqDto.getServiceState());
        RemoteExpireCarCountResDto resDto = new RemoteExpireCarCountResDto(expireCount);
        return JsonResponseUtil.succ(resDto);
    }

    @Override
    @PostMapping("/getExpireCarCount")
    public JsonResult<RemoteExpireCarCountOverviewResDto> getExpireCarCount(@RequestBody TokenUser user) {
        return JsonResponseUtil.succ(carService.getExpireCarCount(user));
    }

    @Override
    @PostMapping("/getExpireCarCountV2")
    public JsonResult<RemoteExpireCarCountOverviewResV2Dto> getExpireCarCountV2(@RequestBody TokenUser user) {
        return JsonResponseUtil.succ(carService.getExpireCarCountV2(user));
    }

    @Override
    @PostMapping("/getByCarIds")
    public JsonResult<List<RemoteCarResDto>> getByCarIds(@RequestBody RemoteCarIdReqDto reqDto) {
        return JsonResponseUtil.succ(BeanUtil.copyToList(carService.getByCarIds(reqDto.getCarIds()), RemoteCarResDto.class));
    }

    @Override
    @GetMapping("/getActiveImeiAndCarIdByUser")
    public JsonResult<List<RemoteCarResDto>> getActiveImeiAndCarIdByUser(Long userId) {
        return JsonResponseUtil.succ(BeanUtil.copyToList(carService.getActiveImeiAndCarIdByUser(userId), RemoteCarResDto.class));
    }

    @Override
    @PostMapping("/getMachineTypeSta")
    @Deprecated
    public JsonResult<List<RemoteMachineTypeStaResDto>> getMachineTypeSta(@RequestBody RemoteMachineTypeStaReqDto reqDto) {
        Map<String, Object> params = new HashMap<>();
        if (reqDto.getIsSub()){
            // swd账号
            params.put("isSub", reqDto.getIsSub());
            TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
            EnterpriseDto enterpriseDto = enterpriseService.getBaseEntById(tokenUser.getEntId());
            params.put("parentLink", enterpriseDto.getParentLink());
        } else {
            // 非swd账号
            params.put("entIds", reqDto.getEntIds());
        }
        return JsonResponseUtil.succ(BeanUtil.copyToList(carService.getMachineTypeSta(params), RemoteMachineTypeStaResDto.class));
    }

    @Override
    @GetMapping(value = "/getByCarIdServiceTime")
    public JsonResult<RemoteCarResDto> getByCarIdServiceTime(Long carId) {
        CarDto carDto = carService.getByCarIdServiceTime(carId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(carDto, RemoteCarResDto.class));
    }

    @Override
    @PostMapping("/updatePlatformTime")
    public JsonResult<Void> updatePlatformTime(@RequestBody RemotePlatformUpdateReqDto reqDto) {
        CarDto carDto = new CarDto();
        carDto.setCarId(reqDto.getCarId());
        carDto.setPlatformTime(reqDto.getServiceTime());
        carDto.setUpdateTime(reqDto.getUpdateTime());
        carDto.setServiceTime(reqDto.getServiceTime());
        carService.updatePlateformTime(carDto);
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/batchUpdateServiceTime")
    public JsonResult<Void> batchUpdateServiceTime(@RequestBody List<RemotePlatformUpdateReqDto> platformUpdateReqDtoList) {
        carService.updateServiceTimeBatch(platformUpdateReqDtoList);
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/getBaseByCarIds")
    public JsonResult<List<RemoteCarResDto>> getBaseByCarIds(@RequestBody RemoteCarIdReqDto reqDto) {
        return JsonResponseUtil.succ(BeanUtil.copyToList(carService.getBasebyCarIds(reqDto.getCarIds()), RemoteCarResDto.class));
    }

    @Override
    @PostMapping("/getList")
    public JsonResult<List<RemoteCarPastResDto>> getList(@RequestBody RemoteCarIdReqDto reqDto) {
        return JsonResponseUtil.succ(BeanUtil.copyToList(carService.getList(reqDto.getCarIds()), RemoteCarPastResDto.class));
    }

    @Override
    @PostMapping("/queryByImeiBatch")
    public JsonResult<List<RemoteCarResDto>> queryByImeiBatch(@RequestBody RemoteCarImeiReqDto reqDto) {
        return JsonResponseUtil.succ(BeanUtil.copyToList(carService.queryByImeiBatch(reqDto.getImeis()), RemoteCarResDto.class));
    }

    @Override
    @PostMapping("/getByImeis")
    public JsonResult<List<RemoteCarResDto>> getByImeis(@RequestBody RemoteCarImeiReqDto reqDto) {
        return JsonResponseUtil.succ(BeanUtil.copyToList(carService.getByImeis(reqDto.getImeis()), RemoteCarResDto.class));
    }

    @Override
    @PostMapping ("/getCarListByEntIds")
    public JsonResult<List<RemoteCarResDto>> getCarListByEntIds (@RequestBody RemoteCarImeiReqDto reqDto) {

        return JsonResponseUtil.succ(BeanUtil.copyToList(carService.getCarListByEntIds(reqDto.getEntIds()), RemoteCarResDto.class));
    }

    @Override
    @PostMapping("/getOnlineStatusCar")
    public JsonResult<RemoteOnlineStatusResDto> getOnlineStatusCar(@RequestBody RemoteOnlineStatusReqDto reqDto) {
        Integer statusCount = carService.getOnlineStatusCar(BeanUtil.copyToEntity(reqDto, CarListReq.class), BeanUtil.copyToEntity(reqDto.getUser(), UserDto.class));
        return JsonResponseUtil.succ(new RemoteOnlineStatusResDto(statusCount));
    }

    @Override
    @PostMapping("/queryExpireCarCount")
    public JsonResult<RemoteExpireCarCountResDto> queryExpireCarCount(@RequestBody RemoteExpireCarCountReqDto reqDto) {
        Integer count = carService.queryExpireCarCount(reqDto.getParentId(), reqDto.getUserId(), reqDto.getRecursion(), reqDto.getServiceState());
        return JsonResponseUtil.succ(new RemoteExpireCarCountResDto(count));
    }

    @Override
    @GetMapping("/selectDeviceType")
    public JsonResult<RemoteDeviceTypeResDto> selectDeviceType(String imei) {
        int deviceType = carService.selectDeviceType(imei);
        return JsonResponseUtil.succ(new RemoteDeviceTypeResDto(deviceType));
    }

    @Override
    @GetMapping("/getMaxId")
    public JsonResult<Long> getMaxId() {
        return JsonResponseUtil.succ(carService.findMaxCarId());
    }

    @Override
    @PostMapping("/queryGroup")
    public JsonResult<List<RemoteCarFenceBoundGroupResDto>> queryGroup(@RequestBody RemoteCarFenceBoundGroupReqDto reqDto) {
        return JsonResponseUtil.succ(carService.queryGroupBound(reqDto.getCarIds(), reqDto.getSearch()));
    }

    @Override
    @PostMapping("/getCarsByUserAndId")
    public JsonResult<List<RemoteCarResDto>> getCarsByUserAndId(@RequestBody RemoteCarsByUserAndIdReqDto reqDto) {
        return JsonResponseUtil.succ(carService.getCarsByUserAndId(reqDto.getCarIds(), reqDto.getUserId(), reqDto.getSearch()));
    }

    @Override
    @PostMapping("/getCarsByObjectTypeAndId")
    public JsonResult<List<RemoteCarResDto>> getCarsByObjectTypeAndId(@RequestBody RemoteCarsByObjectTypeAndIdReq reqDto) {
        return JsonResponseUtil.succ(carService.getCarsByObjectTypeAndId(reqDto.getCarIds(), reqDto.getObjectId(), reqDto.getObjectType(), reqDto.getSearch()));
    }

    @Override
    @PostMapping("/getCarBusinessPathPlanByCarIds")
    public JsonResult<List<RemoteCarPathPlanResDto>> getCarBusinessPathPlanByCarIds(@RequestBody RemoteCarIdReqDto reqDto) {
        List<CarBusinessPathPlanOriginDto> carBusinessPathPlanByCarIds = carService.getCarBusinessPathPlanByCarIds(reqDto.getCarIds());
        return JsonResponseUtil.succ(BeanUtil.copyToList(carBusinessPathPlanByCarIds, RemoteCarPathPlanResDto.class));
    }

    @Override
    @PostMapping("/getCarsByEntIdPage")
    public JsonResult<List<RemoteCarResDto>> getCarsByEntIdPage(@RequestBody RemoteCarsByDeptPageReqDto reqDto) {
        return carService.getCarsByEntIdPage(reqDto);
    }

    @Override
    @GetMapping("/getCarIdsByUserId")
    public JsonResult<List<Long>> getCarIdsByUserId(Long userId) {
        return JsonResponseUtil.succ(carService.getCarIdsByUserId(userId));
    }

    @Override
    @PostMapping("/getCarAlarmCarIdsByUser")
    public JsonResult<List<Long>> getCarAlarmCarIdsByUser(@RequestBody RemoteCarIdsByUserReqDto reqDto) {
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(
                carService.getCarAlarmCarIdsByUser(
                        reqDto.getObjectId(), reqDto.getObjectType(), reqDto.getSearchValue(), reqDto.getIncludeChild(), tokenUser
                )
        );
    }

    @Override
    @GetMapping(value = "/getByImeiServiceTime")
    public JsonResult<RemoteCarResDto> getByImeiServiceTime(String imei) {
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(carService.getByImeiServiceTime(imei), RemoteCarResDto.class));
    }

    @Override
    @PostMapping("/queryByUserIdAndGroupIdPage")
    public JsonResult<List<RemoteCarResDto>> queryByUserIdAndGroupIdPage(@RequestBody RemoteCarsByUserIdPageReqDto reqDto) {
        JsonResult<List<RemoteCarResDto>> result = JsonResponseUtil.succ();
        Long objectId = reqDto.getObjectId();
        Integer objectType = reqDto.getObjectType();
        Long carGroupId = reqDto.getCarGroupId();
        Integer pageIndex = reqDto.getPageIndex();
        Integer pageSize = reqDto.getPageSize();
        Boolean active = reqDto.getActive();
        Integer count = carService.queryByEntIdAndGroupIdPageCount(objectId, carGroupId, active, null);
        List<CarDto> list = count > 0 ? carService.queryByEntIdAndGroupIdPage(objectId, carGroupId, pageIndex, pageSize, active, null) : new ArrayList<>();
        result.setData(BeanUtil.copyToList(list, RemoteCarResDto.class));
        result.setTotal(count);
        result.setPageIndex(pageIndex);
        result.setPageSize(pageSize);
        return result;
    }

    @Override
    public JsonResult<List<RemoteCarResDto>> queryOnlyMachineNameByUserIdAndGroupIdPage(RemoteCarsByUserIdPageReqDto remoteCarsByUserIdPageReqDto) {
        JsonResult<List<RemoteCarResDto>> result = JsonResponseUtil.succ();
        Long objectId = remoteCarsByUserIdPageReqDto.getObjectId();
        Long carGroupId = remoteCarsByUserIdPageReqDto.getCarGroupId();
        Integer pageIndex = remoteCarsByUserIdPageReqDto.getPageIndex();
        Integer pageSize = remoteCarsByUserIdPageReqDto.getPageSize();
        Boolean active = remoteCarsByUserIdPageReqDto.getActive();
        Integer count = carService.queryByEntIdAndGroupIdPageCount(objectId, carGroupId, active, null);
        List<CarDto> list = count > 0 ? carService.queryByEntIdAndGroupIdPage(objectId, carGroupId, pageIndex, pageSize, active, null) : new ArrayList<>();
        List<RemoteCarResDto> remoteCarResDtos = list.stream()
                .map(carDto -> {
                    RemoteCarResDto remoteCarResDto = new RemoteCarResDto();
                    remoteCarResDto.setCarId(carDto.getCarId());
                    remoteCarResDto.setMachineName(carDto.getMachineName());
                    return remoteCarResDto;
                })
                .collect(Collectors.toList());
        result.setData(remoteCarResDtos);
        result.setTotal(count);
        result.setPageIndex(pageIndex);
        result.setPageSize(pageSize);
        return result;
    }

    @Override
    @PostMapping("/queryByEntIdAndGroupIdPage")
    public JsonResult<List<RemoteCarResDto>> queryByEntIdAndGroupIdPage(@RequestBody RemoteCarsByEntIdPageReqDto reqDto) {
        Long entId = reqDto.getEntId();
        Long carGroupId = reqDto.getCarGroupId();
        Integer pageIndex = reqDto.getPageIndex();
        Integer pageSize = reqDto.getPageSize();
        Boolean active = reqDto.getActive();
        List<Long> versionIds = reqDto.getVersionIds();
        Integer count = carService.queryByEntIdAndGroupIdPageCount(entId, carGroupId, active, versionIds);
        List<CarDto> list = count > 0 ? carService.queryByEntIdAndGroupIdPage(entId, carGroupId,pageIndex, pageSize, active, versionIds) : new ArrayList<>();
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemoteCarResDto.class), count, pageIndex, pageSize);
    }

    @Override
    public JsonResult<List<RemoteCarResDto>> queryByEntIdAndGroupIdAndVersionIdsPage(@RequestBody RemoteCarsByEntIdPageReqDto reqDto) {
        JsonResult<List<RemoteCarResDto>> result = JsonResponseUtil.succ();
        Long entId = reqDto.getEntId();
        Long carGroupId = reqDto.getCarGroupId();
        Integer pageIndex = reqDto.getPageIndex();
        Integer pageSize = reqDto.getPageSize();
        Boolean active = reqDto.getActive();
        List<Long> versionIds = reqDto.getVersionIds();
        Integer count = carService.queryByEntIdAndGroupIdPageCount(entId, carGroupId, active, versionIds);
        List<CarDto> list = count > 0 ? carService.queryByEntIdAndGroupIdPage(entId, carGroupId,pageIndex, pageSize, active, versionIds) : new ArrayList<>();
        result.setData(BeanUtil.copyToList(list, RemoteCarResDto.class));
        result.setTotal(count);
        result.setPageIndex(pageIndex);
        result.setPageSize(pageSize);
        return result;
    }

    @ApiOperation(value = "根据客户id查询包含下级客户所有设备")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "entId", value = "客户id", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "pageIndex", value = "分页数量", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "pageSize", value = "分页大小", dataType = "Integer", dataTypeClass = Integer.class),
    })
    @Override
    @PostMapping("/queryAllCarsByEntIdsPage")
    public List<RemoteCarResDto> queryAllCarsByEnIdFixPage(Long entId, Integer pageIndex, Integer pageSize) {
        List<CarDto> list =  carService.queryAllCarsByEntIdPage(entId,pageIndex,pageSize) ;
        return BeanUtil.copyToList(list, RemoteCarResDto.class);
    }

    @Override
    @GetMapping("/queryAllCarIdsByEntIdAndGroupId")
    public JsonResult<List<Long>> queryAllCarIdsByEntIdAndGroupId(Long entId, Long carGroupId) {
        return JsonResponseUtil.succ(carService.queryAllCarIdsByEntIdAndGroupId(entId, carGroupId));
    }
    
    @Override
    @Deprecated
    public JsonResult<List<Long>> queryAllCarIdsByEntIdAndGroupId(Long entId, Long carGroupId, Boolean subFlag) {
        return JsonResponseUtil.succ(carService.queryAllCarIdsByEntIdAndGroupId(entId, carGroupId, subFlag));
    }
    
//    @Override
//    public JsonResult<List<Long>> queryAllCarIdsByObjectIdAndGroupId(Long objectId,Integer objectType,Long groupId) {
//        return JsonResponseUtil.succ(carService.queryAllCarIdsByObjectIdAndGroupId(objectId, objectType, groupId));
//    }

    @Override
    @GetMapping("/getActiveImeisByUser")
    public JsonResult<List<String>> getActiveImeisByUser(Long userId) {
        return JsonResponseUtil.succ(carService.getActiveImeisByUser(userId));
    }

    @Override
    public JsonResult<List<RemoteCarResDto>> getByObjectIds(@RequestBody RemoteCarReqDto remoteCarReqDto) {
        return JsonResponseUtil.succ(BeanUtil.copyToList(carService.getByObjectIds(remoteCarReqDto), RemoteCarResDto.class));
    }

    @Override
    public JsonResult<List<RemoteCarResDto>> getBySubFlag(@RequestParam("entId") Long entId, @RequestParam("subFlag") Integer subFlag, @RequestParam("parentLink") String parentLink) {
        return JsonResponseUtil.succ(BeanUtil.copyToList(carService.getBySubFlag(entId, subFlag, parentLink), RemoteCarResDto.class));
    }

//    @Override
//    @PostMapping("/getByToken")
//    public JsonResult<List<RemoteCarResDto>> getByToken(@RequestBody RemoteGetByTokenReqDto reqDto) {
//        ArrayList<Long> objectIdList = new ArrayList<>();
//        Integer objectType = userService.getObjectList(reqDto.getIncludeSubFlag(), reqDto.getUser(), objectIdList);
//        return JsonResponseUtil.succ(BeanUtil.copyToList(carService.getByObjectIds(new RemoteCarReqDto(objectIdList, objectType)), RemoteCarResDto.class));
//    }

    @Override
    @GetMapping("/getCarsWithSub")
    public JsonResult<List<RemoteCarResDto>> getCarsWithSub(Long userId) {
        return JsonResponseUtil.succ(BeanUtil.copyToList(carService.getCarsWithSub(userId), RemoteCarResDto.class));
    }

    @Override
    @PostMapping("/getAllVideoCars")
    public JsonResult<List<RemoteCarResDto>> getAllVideoCars(@RequestBody RemoteCarsByUserReqDto reqDto) {
        return JsonResponseUtil.succ(carService.getAllVideoCars(reqDto));
    }

    @Override
    @PostMapping("/getAllVideoProCars")
    public JsonResult<List<RemoteCarResDto>> getAllVideoProCars(@RequestBody RemoteCarsByUserReqDto reqDto) {
        return JsonResponseUtil.succ(carService.getAllVideoProCars(reqDto));
    }

    @Override
    @PostMapping("/getCarsByBaseCondition")
    public JsonResult<List<RemoteCarResDto>> getCarsByBaseCondition(@RequestBody RemoteCarGroupReqDto reqDto) {
        List<TreeCar> trees = carService.getCarsByBaseCndition(BeanUtil.copyToEntity(reqDto, CarGroupReq.class));
        return JsonResponseUtil.succ(BeanUtil.copyToList(trees, RemoteCarResDto.class));
    }

    @Override
    @GetMapping("/getNewCarByUser")
    public JsonResult<RemoteCarResDto> getNewCarByUser(@RequestParam("userId") Long userId) {
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(carService.getNewCarbyUser(userId), RemoteCarResDto.class));
    }

    @Override
    @GetMapping("/getNewCarbyObjectId")
    public JsonResult<RemoteCarResDto> getNewCarbyObjectId(@RequestParam("objectId") Long objectId,@RequestParam("objectType") Integer objectType) {
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(carService.getNewCarbyObjectId(objectId, objectType), RemoteCarResDto.class));
    }

    @Override
    @PostMapping("/getCarsByUser")
    public JsonResult<List<RemoteCarResDto>> getCarsByUser(@RequestBody RemoteCarsByUserReqDto reqDto) {
        Long entId = reqDto.getEntId();
        Boolean subFlag = reqDto.getSubFlag();
        List<Long> versionIds = reqDto.getVersionIds();
        List<Long> entIds = new ArrayList<>();
        if (Objects.nonNull(subFlag) && subFlag) {
            List<RemoteEnterprise> childrenEntIdList = enterpriseService.getChildrenEntIdList(entId, subFlag);
            entIds.addAll(childrenEntIdList.stream().map(RemoteEnterprise::getEntId).collect(Collectors.toList()));
        } else {
            entIds.add(entId);
        }
        List<CarDto> carsByUser = carService.getCarsByUser(entIds, reqDto.getActive(), reqDto.getPageIndex(), reqDto.getPageSize(), versionIds);
        Integer count = carsByUser.size();
        if (Objects.nonNull(reqDto.getPageIndex()) && Objects.nonNull(reqDto.getPageSize())) {
            count = carService.getCarsByUserCount(entIds, reqDto.getActive(), versionIds);
        }
        return JsonResponseUtil.succ(BeanUtil.copyToList(carsByUser, RemoteCarResDto.class), count, reqDto.getPageIndex(), reqDto.getPageSize());
    }

    @Override
    @PostMapping("/getCarsByEnt")
    public JsonResult<List<RemoteCarResDto>> getCarsByEnt(@RequestBody RemoteCarsByDeptReqDto reqDto) {
        List<CarDto> carsByUser = carService.getCarsByEnt(reqDto.getEntId(), reqDto.getActive());
        return JsonResponseUtil.succ(BeanUtil.copyToList(carsByUser, RemoteCarResDto.class));
    }

    @Override
    @GetMapping("/getActiveCountByUserId")
    public JsonResult<Integer> getActiveCountByUserId(@RequestParam("userId") Long userId) {
        Integer activeCountByUserId = carService.getActiveCountByUserId(userId);
        return JsonResponseUtil.succ(activeCountByUserId);
    }


    @Override
    public JsonResult<Integer> getActiveCountByEntId(Long entId) {
        Integer activeCountByEntId = carService.getActiveCountByEntId(entId);
        return JsonResponseUtil.succ(activeCountByEntId);
    }

    @Override
    @GetMapping("/getActiveCarMsg")
    public JsonResult<List<RemoteCarResDto>> getActiveCarMsg(@RequestParam("userId") Long userId,
                                                             @RequestParam("pageIndex") int pageIndex,
                                                             @RequestParam("pageSize") int pageSize) {
        List<CarDto> activeCarMsg = carService.getActiveCarMsg(userId, pageIndex, pageSize);
        return JsonResponseUtil.succ(BeanUtil.copyToList(activeCarMsg, RemoteCarResDto.class));
    }


    @ApiOperation(value = "设备导入-Iccid 下载模板")
    @GetMapping("/iccid/getImprotExcelUrl")
    public JsonResult getImprotExcelUrl() {
        return JsonResponseUtil.succ(carService.getImportExcelUrl());
    }

    @ApiOperation("批量新增司机")
    @PostMapping("/iccid/improtExcel")
    public JsonResult<String> improtExcel(@RequestParam MultipartFile file) {
        String res = "";
        try {
            res = carService.improtExcel(file, getTokenUser());
        } catch (IOException e) {
            return JsonResponseUtil.fail(SourceErrorType.SERVICE);
        }
        return JsonResponseUtil.succ(res);
    }

    @Override
    public JsonResult<List<Long>> getActiveCarIdByImeiEnd(String imeiEnd) {
        return JsonResponseUtil.succ(carService.getActiveCarIdByImeiEnd(imeiEnd));
    }

    @ApiOperation(value = "通过多个imei设置设备的开关")
    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
    @PostMapping(value = "/update/updateSwitchBatchByImei")
    public JsonResult<BatchSetAlarmSwitchRespDto> updateSwitchBatchByImei(@RequestBody CarAlarmSwitchVo switchVo) {
        TokenUser user = getTokenUser();
        return JsonResponseUtil.succ(carService.updateSwitchBatchByImei(switchVo, user));
    }

    @Override
    @Deprecated
    public JsonResult<List<RemoteCarStatisticResDto>> statisticByDepartment(List<Long> deptIdList) {
        return JsonResponseUtil.succ(carService.statisticByDepartment(deptIdList));
    }

    @Override
    public JsonResult<Boolean> hasDevice(Long deptId) {
        return JsonResponseUtil.succ(carService.hasDevice(deptId));
    }

    @Override
    public JsonResult<List<EnterpriseDeviceCountResDto>> getEnterpriseDeviceCount(EnterpriseDeviceCountReqDto enterpriseDeviceCountReqDto) {
        return JsonResponseUtil.succ(carService.getEnterpriseDeviceCount(enterpriseDeviceCountReqDto.getEntIdList()));
    }
    
    @Override
    public JsonResult<List<EnterpriseDeviceCountResDto>> getEnterpriseDeviceAllCount() {
        return JsonResponseUtil.succ(carService.getEnterpriseDeviceAllCount());
    }

    @Override
    public JsonResult<List<DepartmentDeviceCountResDto>> getDepartmentDeviceCount(DepartmentDeviceCountReqDto departmentDeviceCountReqDto) {
        return JsonResponseUtil.succ(carService.getDepartmentDeviceCount(departmentDeviceCountReqDto.getDeptIdList()));
    }

    @Override
    @PostMapping("/updatePsw")
    public JsonResult<Void> updatePsw(@RequestParam("carId") Long carId, @RequestParam("password") String password) {
       carService.updatePsw(carId, password);
       return JsonResponseUtil.succ();
    }

    @ApiOperation("企业设备数量接口(包含下级组织设备数量)")
    @GetMapping("/statisticEnterpriseDeviceCount")
    public JsonResult<StatisticEnterpriseDeviceCount> statisticEnterpriseDeviceCount(@RequestParam("entId") Long entId) {
        Assert.notNull(entId, DetailedErrorType.PARAM_IS_NULL);
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(carService.statisticEnterpriseDeviceCount(tokenUser, entId));
    }

    @ApiOperation("经销商设备搜索分页")
    @PostMapping("/searchDistributorDevicePage")
    public JsonResult<List<SearchDistributorDevicePageResDto>> searchDistributorDevicePage(@RequestBody SearchDistributorDevicePageReqDto reqDto) {
        Assert.notNull(reqDto.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        if (CollectionUtils.isNotEmpty(reqDto.getQueryStrList()) && reqDto.getQueryStrList().size() > MAX_SEARCH_SIZE) {
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }
        if (reqDto.getTimeType() != null) {
            ValidatorUtils.validParmsOfTime(reqDto.getStartTime(), reqDto.getEndTime());
        }
        TokenUser tokenUser = getTokenUser();
        authService.checkEntAuth(tokenUser, reqDto.getEntId());
        IPage<SearchDistributorDevicePageResDto> searchDevicePageResDtoIPage = carService.searchDistributorDevicePage(tokenUser, reqDto);
        return JsonResponseUtil.succ(searchDevicePageResDtoIPage.getRecords(), Math.toIntExact(searchDevicePageResDtoIPage.getTotal()));
    }

    @ApiOperation("导出经销商设备列表")
    @PostMapping("/exportDistributorDevice")
    public void exportDistributorDevice(@RequestBody ExportDistributorDeviceReqDto reqDto, HttpServletResponse response) {
        Assert.notNull(reqDto.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notEmptyCollect(reqDto.getFieldNames(), DetailedErrorType.PARAM_IS_NULL);
        if (!new HashSet<>(DistributorDeviceHeaders.FIELD_NAME_LIST).containsAll(reqDto.getFieldNames())) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (CollectionUtils.isNotEmpty(reqDto.getQueryStrList()) && reqDto.getQueryStrList().size() > MAX_SEARCH_SIZE) {
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }
        TokenUser tokenUser = getTokenUser();
        authService.checkEntAuth(tokenUser, reqDto.getEntId());
        setUserPerfence(tokenUser);
        carService.exportDistributorDevice(tokenUser, reqDto, response);
    }

    @ApiOperation("服务商设备搜索分页")
    @PostMapping("/searchServiceProviderDevicePage")
    public JsonResult<List<SearchServiceProviderDevicePageResDto>> searchServiceProviderDevicePage(@RequestBody SearchServiceProviderDevicePageReqDto reqDto) {
        Assert.notNull(reqDto.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        if (CollectionUtils.isNotEmpty(reqDto.getQueryStrList()) && reqDto.getQueryStrList().size() > MAX_SEARCH_SIZE) {
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }
        TokenUser tokenUser = getTokenUser();
        IPage<SearchServiceProviderDevicePageResDto> searchDevicePageResDtoIPage = carService.searchServiceProviderDevicePage(tokenUser, reqDto);
        return JsonResponseUtil.succ(searchDevicePageResDtoIPage.getRecords(), Math.toIntExact(searchDevicePageResDtoIPage.getTotal()));
    }

    @ApiOperation("导出服务商设备列表")
    @PostMapping("/exportServiceProviderDevice")
    public void exportServiceProviderDevice(@RequestBody ExportServiceProviderDeviceReqDto reqDto, HttpServletResponse response) {
        Assert.notNull(reqDto.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        if (CollectionUtils.isNotEmpty(reqDto.getQueryStrList()) && reqDto.getQueryStrList().size() > MAX_SEARCH_SIZE) {
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }
        TokenUser tokenUser = getTokenUser();
        carService.exportServiceProviderDevice(tokenUser, reqDto, response);
    }

    @ApiOperation("部门设备数量接口(仅进货/库存包含下级部门设备数量)")
    @GetMapping("/statisticDepartmentDeviceCount")
    @Deprecated
    public JsonResult<StatisticDepartmentDeviceCount> statisticDepartmentDeviceCount(@RequestParam("deptId") Long deptId) {
        Assert.notNull(deptId, DetailedErrorType.PARAM_IS_NULL);
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(carService.statisticDepartmentDeviceCount(tokenUser, deptId));
    }

    @ApiOperation("政企设备搜索分页")
    @PostMapping("/searchGovernmentEnterpriseDevicePage")
    public JsonResult<List<SearchGovernmentEnterpriseDevicePageResDto>> searchGovernmentEnterpriseDevicePage(@RequestBody SearchGovernmentEnterpriseDevicePageReqDto reqDto) {
        Assert.notNull(reqDto.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        if (CollectionUtils.isNotEmpty(reqDto.getQueryStrList()) && reqDto.getQueryStrList().size() > MAX_SEARCH_SIZE) {
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }
        TokenUser tokenUser = getTokenUser();
        IPage<SearchGovernmentEnterpriseDevicePageResDto> searchDevicePageResDtoIPage = carService.searchGovernmentEnterpriseDevicePage(tokenUser, reqDto);
        return JsonResponseUtil.succ(searchDevicePageResDtoIPage.getRecords(), Math.toIntExact(searchDevicePageResDtoIPage.getTotal()));
    }

    @ApiOperation("导出政企设备列表")
    @PostMapping("/exportGovernmentEnterpriseDevice")
    public void exportGovernmentEnterpriseDevice(@RequestBody ExportGovernmentEnterpriseDeviceReqDto reqDto, HttpServletResponse response) {
        Assert.notNull(reqDto.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        if (CollectionUtils.isNotEmpty(reqDto.getQueryStrList()) && reqDto.getQueryStrList().size() > MAX_SEARCH_SIZE) {
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }
        TokenUser tokenUser = getTokenUser();
        carService.exportGovernmentEnterpriseDevice(tokenUser, reqDto, response);
    }

    @ApiOperation("设备数量展示")
    @GetMapping("/statisticDeviceCount")
    public JsonResult<StatisticDeviceCount> statisticDeviceCount(@RequestParam("id") Long id) {
        Integer entType = getTokenUser().getEntType();
        if (UserUtils.isOrganization(entType)) {
            JsonResult<StatisticEnterpriseDeviceCount> jsonResult = statisticEnterpriseDeviceCount(id);
            List<RemoteEmployeeBriefInfoDto> remoteEmployeeBriefInfoDtos = remoteEmployeeService.getSupperAdminOfEnt(Collections.singleton(id)).getData();
            JsonResult<StatisticDeviceCount> statisticDeviceCountJsonResult = JsonResponseUtil.of(jsonResult, CarConvertor.INSTANCE::statisticEnterpriseDeviceCountToStatisticDeviceCount);
            statisticDeviceCountJsonResult.getData().setUserName(CollectionUtils.isNotEmpty(remoteEmployeeBriefInfoDtos)?remoteEmployeeBriefInfoDtos.get(0).getUserName():StringUtils.EMPTY);
            return statisticDeviceCountJsonResult;
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    @ApiOperation("设备搜索")
    @PostMapping("/searchDevicePage")
    @SqlInjectionCheck (checkParam = "queryStrList", desc = "校验查询字符串列表")
    public JsonResult<List<SearchDevicePageResDto>> searchDevicePage(@RequestBody SearchDevicePageReqDto reqDto) {
        Integer entType = getTokenUser().getEntType();
        List<String> queryStrList = reqDto.getQueryStrList();
        if (queryStrList != null) {
            queryStrList.removeIf(str -> str == null || str.trim().isEmpty());
        }
        if (EntType.GOVERNMENT_ENTERPRISE.getValue().equals(entType) || EntType.DISTRIBUTOR.getValue().equals(entType) || EntType.COMMON_USER.getValue().equals(entType)) {
            JsonResult<List<SearchDistributorDevicePageResDto>> jsonResult = searchDistributorDevicePage(CarConvertor.INSTANCE.searchDevicePageReqDtoToSearchDistributorDevicePageReqDto(reqDto));
            return JsonResponseUtil.of(jsonResult, CarConvertor.INSTANCE::searchDistributorDevicePageResDtoListToSearchDevicePageResDtoList);
        } else if (EntType.SERVICE_PROVIDER.getValue().equals(entType)) {
            JsonResult<List<SearchServiceProviderDevicePageResDto>> jsonResult = searchServiceProviderDevicePage(CarConvertor.INSTANCE.searchDevicePageReqDtoToSearchServiceProviderDevicePageReqDto(reqDto));
            return JsonResponseUtil.of(jsonResult, CarConvertor.INSTANCE::searchServiceProviderDevicePageResDtoListToSearchDevicePageResDtoList);
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    @ApiOperation("根据登录用户设备搜索")
    @PostMapping("/searchDeviceByLoginPage")
    @SqlInjectionCheck (checkParam = "queryStrList", desc = "校验查询字符串列表")
    public JsonResult<List<SearchDevicePageResDto>> searchDeviceByLoginPage(@RequestBody SearchDevicePageReqDto reqDto) {
        TokenUser tokenUser = getTokenUser();
        Integer entType = tokenUser.getEntType();
        Long entId = tokenUser.getEntId();
        // 监管员只查询关联的设备
        if (RoleConstant.Role.TOB_SUPERVISOR.getRoleId().equals(tokenUser.getRoleId())) {
            JsonResult<List<SearchDistributorDevicePageResDto>> jsonResult = supervisorDeviceService.searchSupervisorDevicePage(tokenUser, CarConvertor.INSTANCE.searchDevicePageReqDtoToSearchDistributorDevicePageReqDto(reqDto));
            return JsonResponseUtil.of(jsonResult, CarConvertor.INSTANCE::searchDistributorDevicePageResDtoListToSearchDevicePageResDtoList);
        } else if (EntType.GOVERNMENT_ENTERPRISE.getValue().equals(entType) || EntType.DISTRIBUTOR.getValue().equals(entType) || EntType.COMMON_USER.getValue().equals(entType)) {
            reqDto.setId(Objects.isNull(reqDto.getId())?entId:reqDto.getId());
            JsonResult<List<SearchDistributorDevicePageResDto>> jsonResult = searchDistributorDevicePage(CarConvertor.INSTANCE.searchDevicePageReqDtoToSearchDistributorDevicePageReqDto(reqDto));
            return JsonResponseUtil.of(jsonResult, CarConvertor.INSTANCE::searchDistributorDevicePageResDtoListToSearchDevicePageResDtoList);
        } else if (EntType.SERVICE_PROVIDER.getValue().equals(entType)) {
            reqDto.setId(Objects.isNull(reqDto.getId())?entId:reqDto.getId());
            JsonResult<List<SearchServiceProviderDevicePageResDto>> jsonResult = searchServiceProviderDevicePage(CarConvertor.INSTANCE.searchDevicePageReqDtoToSearchServiceProviderDevicePageReqDto(reqDto));
            return JsonResponseUtil.of(jsonResult, CarConvertor.INSTANCE::searchServiceProviderDevicePageResDtoListToSearchDevicePageResDtoList);
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    @ApiOperation("设备列表导出")
    @PostMapping("/exportDevice")
    @CommonRepeatRequestChecker
    @SqlInjectionCheck (checkParam = "queryStrList", desc = "校验设备列表导出参数")
    public void exportDevice(@RequestBody ExportDeviceReqDto reqDto, HttpServletResponse response) {
        Integer entType = getTokenUser().getEntType();
        if (EntType.GOVERNMENT_ENTERPRISE.getValue().equals(entType) || EntType.DISTRIBUTOR.getValue().equals(entType) || EntType.COMMON_USER.getValue().equals(entType)) {
            exportDistributorDevice(CarConvertor.INSTANCE.exportDeviceReqDtoToExportDistributorDeviceReqDto(reqDto), response);
        } else if (EntType.SERVICE_PROVIDER.getValue().equals(entType)) {
            exportServiceProviderDevice(CarConvertor.INSTANCE.exportDeviceReqDtoToExportServiceProviderDeviceReqDto(reqDto), response);
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }


    @ApiOperation("校验导入设备imei")
    @PostMapping("/validImportImei")
    public JsonResult<ImportInfoResDto> validImportImei(@RequestBody ValidImportImeiReqInfo reqInfo) {
        if (Objects.isNull(reqInfo.getBatchId())
                && (Objects.isNull(reqInfo.getMachineTypeId()) || Objects.isNull(reqInfo.getEntId()))) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if (CollectionUtils.isEmpty(reqInfo.getImeiList()) && CollectionUtils.isEmpty(reqInfo.getCardOrders())){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        final List<ValidImportInfoDto> validImportInfoDtos = Lists.newArrayList();
        final Map<String /*imei*/, ValidImportInfoDto> validImportInfoDtoMap = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(reqInfo.getImeiList())){
            validImportInfoDtos.addAll(ValidImportInfoDtoConvertor.INSTANCE.fromImeiList(reqInfo.getImeiList()));
        }
        if (CollectionUtils.isNotEmpty(reqInfo.getCardOrders())){
            reqInfo.getCardOrders().forEach(cardOrder -> {
                ValidImportInfoDto validImportInfoDto = cn.hutool.core.bean.BeanUtil.copyProperties(cardOrder, ValidImportInfoDto.class);
                if (validImportInfoDtoMap.containsKey(cardOrder.getImei())){
                    validImportInfoDto = validImportInfoDtoMap.get(cardOrder.getImei());
                    validImportInfoDto.setIccid(StringUtils.isNotBlank(cardOrder.getIccid())?cardOrder.getIccid():validImportInfoDto.getIccid());
                } else {
                    validImportInfoDtoMap.put(cardOrder.getImei(), validImportInfoDto);
                }
            });
            validImportInfoDtos.addAll(new ArrayList<>(validImportInfoDtoMap.values()));
        }
        return JsonResponseUtil.succ(carService.validImportInfo(getTokenUser(), reqInfo.getBatchId(), reqInfo.getMachineTypeId(), reqInfo.getEntId(), reqInfo.getVersionId(), reqInfo.getLifetime(), validImportInfoDtos));
    }

//    @ApiOperation(value = "校验导入设备信息", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    @PostMapping(value = "/validImportInfo", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
//    public JsonResult<ImportInfoResDto> validImportInfo(@RequestParam(required = false) Long batchId,
//                                                        @RequestParam(required = false) Integer machineTypeId,
//                                                        @RequestParam(required = false) Long entId,
//                                                        @RequestPart MultipartFile file) {
//        if (Objects.isNull(batchId)
//                && (Objects.isNull(machineTypeId) || Objects.isNull(entId))) {
//            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
//        }
//        Assert.notNull(file, DetailedErrorType.PARAM_IS_NULL);
//        InputStream inputStream;
//        try {
//            inputStream = file.getInputStream();
//        } catch (IOException e) {
//            throw new BaseException(SourceErrorType.SERVICE);
//        }
//        List<ValidImportInfoDto> validImportInfoDtoList = EasyExcel.read(inputStream)
//                .head(ValidImportInfoDto.class)
//                .sheet()
//                .doReadSync();
//        validImportInfoDtoList = validImportInfoDtoList.stream()
//                .filter(Objects::nonNull)
//                .collect(Collectors.toList());
//        Assert.notEmptyCollect(validImportInfoDtoList, DetailedErrorType.PARAM_IS_NULL);
//        return JsonResponseUtil.succ(carService.validImportInfo(getTokenUser(), batchId, machineTypeId, entId, validImportInfoDtoList));
//    }

    @ApiOperation("删除导入批次接口")
    @PostMapping("/deleteCarImportBatch")
    public JsonResult<Void> deleteCarImportBatch(@RequestBody DeleteCarImportBatchReqDto reqDto) {
        Assert.notNull(reqDto.getBatchId(), DetailedErrorType.PARAM_IS_NULL);
        carService.deleteCarImportBatch(getTokenUser(), reqDto.getBatchId());
        return JsonResponseUtil.succ();
    }

    @ApiOperation("删除导入批次中的某台设备")
    @PostMapping("/deleteCarImport")
    public JsonResult<Void> deleteCarImport(@RequestBody DeleteCarImportReqDto reqDto) {
        Assert.notNull(reqDto.getBatchId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getImei(), DetailedErrorType.PARAM_IS_NULL);
        carService.deleteCarImport(getTokenUser(), reqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("校验续订设备信息")
    @PostMapping("/validRefillImei")
    @Deprecated
    public JsonResult<RefillInfoResDto> validRefillImei(@RequestBody ValidRefillImeiReqDto reqDto) {
        Assert.notEmptyCollect(reqDto.getImeiList(), DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(carService.validRefillImei(getTokenUser(), reqDto.getBatchId(), reqDto.getLifetime(), reqDto.getImeiList()));
    }

    @ApiOperation("删除续订批次接口")
    @PostMapping("/deleteCarRefillBatch")
    public JsonResult<Void> deleteCarRefillBatch(@RequestBody DeleteCarRefillBatchReqDto reqDto) {
        Assert.notNull(reqDto.getBatchId(), DetailedErrorType.PARAM_IS_NULL);
        carService.deleteCarRefillBatch(getTokenUser(), reqDto.getBatchId());
        return JsonResponseUtil.succ();
    }

    @ApiOperation("删除续订批次中的某台设备")
    @PostMapping("/deleteCarRefill")
    public JsonResult<Void> deleteCarRefill(@RequestBody DeleteCarRefillReqDto reqDto) {
        Assert.notNull(reqDto.getBatchId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getImei(), DetailedErrorType.PARAM_IS_NULL);
        carService.deleteCarRefill(getTokenUser(), reqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("校验升级设备信息")
    @PostMapping("/validUpgradeImei")
    @Deprecated
    public JsonResult<UpgradeInfoResDto> validUpgradeImei(@RequestBody ValidUpgradeImeiReqDto reqDto) {
        Assert.notEmptyCollect(reqDto.getImeiList(), DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(carService.validUpgradeImei(getTokenUser(), reqDto.getBatchId(), reqDto.getVersionId(), reqDto.getLifetime(), reqDto.getImeiList()));
    }

    @ApiOperation("删除升级批次接口")
    @PostMapping("/deleteCarUpgradeBatch")
    public JsonResult<Void> deleteCarUpgradeBatch(@RequestBody DeleteCarUpgradeBatchReqDto reqDto) {
        Assert.notNull(reqDto.getBatchId(), DetailedErrorType.PARAM_IS_NULL);
        carService.deleteCarUpgradeBatch(getTokenUser(), reqDto.getBatchId());
        return JsonResponseUtil.succ();
    }

    @ApiOperation("删除升级批次中的某台设备")
    @PostMapping("/deleteCarUpgrade")
    public JsonResult<Void> deleteCarUpgrade(@RequestBody DeleteCarUpgradeReqDto reqDto) {
        Assert.notNull(reqDto.getBatchId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getImei(), DetailedErrorType.PARAM_IS_NULL);
        carService.deleteCarUpgrade(getTokenUser(), reqDto);
        return JsonResponseUtil.succ();
    }

    @Override
    @GetMapping("/getCountByEntId")
    public JsonResult<Integer> getCountByEntId(Long entId) {
        return JsonResponseUtil.succ(carService.getCountByEntId(entId));
    }

    @Override
    @PostMapping("/getCountByEntIdList")
    public JsonResult<List<EntCountResDto>> getCountByEntIdList(@RequestBody RemoteCountByEntIdReqDto countByEntIdReqDto) {
        return JsonResponseUtil.succ(carService.getCountByEntIdList(countByEntIdReqDto.getEntIdList()));
    }

    @Override
    public JsonResult<Integer> existsBound(Long userId, Long carId) {
        return JsonResponseUtil.succ(carService.existsBound(userId, carId));
    }

    @GetMapping("/getDeviceOverview")
    @ApiOperation("设备数量概览")
    public JsonResult<CarOverviewVo> getDeviceOverview() {
        TokenUser tokenUser = getTokenUser();
        CarOverviewVo deviceOverview = carService.getCarOverview(tokenUser);
        return JsonResponseUtil.succ(deviceOverview);
    }

    @ApiOperation(value = "获取用户设备状态数量", notes = "根据条件获取用户设备状态数量", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "includeSubFlag", value = "是否包含下级", dataType = "boolean", dataTypeClass = Boolean.class, paramType = "form"),
    })
    @RequestMapping(value = "/getCarStatusCount", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<CarStatusCountVo> getCarStatusCount(Boolean includeSubFlag) {
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(carService.getCarStatusCount(includeSubFlag, tokenUser));
    }

    @Override
    @GetMapping("/queryOfflineCarSingle")
    public JsonResult<RemoteCarStaVo> queryOfflineCarSingle(@RequestParam("carId") Long carId,
                                                            @RequestParam("startTime") Integer startTime,
                                                            @RequestParam("endTime") Integer endTime) {
        CarSta carSta = carService.queryOfflineCarSingle(carId, startTime, endTime);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(carSta, RemoteCarStaVo.class));
    }

    /**
     * 更新单台设备在线状态
     */
    @RequestMapping("/updateCarOnline")
    public void updateCarOnline(String imei) {
        LogUtil.info("开始手动执行 更新设备在线");
        CarDto carDto = carService.getByImei(imei);
        if (carDto != null) {
            Car car = cn.hutool.core.bean.BeanUtil.copyProperties(carDto, Car.class);
            carService.handleMachineOnline(car);
        }
        LogUtil.info("开始手动执行 更新设备在线 ---------------------- 执行完毕");
    }

    /**
     * 更新单台设备离线状态
     */
    @RequestMapping("/updateCarOffline")
    public void updateCarOffline(String imei) {
        LogUtil.info("开始手动执行 更新设备离线");
        CarDto carDto = carService.getByImei(imei);
        if (carDto != null) {
            Car car = cn.hutool.core.bean.BeanUtil.copyProperties(carDto, Car.class);
            carService.handleMachineOffline(car);
        }
        LogUtil.info("开始手动执行 更新设备离线 ---------------------- 执行完毕");
    }

    @RequestMapping("/checkCarOffline")
    public void checkCarOffline() {
        LogUtil.info("开始手动执行 检查设备离线");
        List<CarBaseActive> cars = carService.getAllActive();
        if (cars != null) {
            for (CarBaseActive car : cars) {
                Long carId = car.getCarId();
                CarDto carDto = carService.getByCarId(carId);
                Car byCarId = cn.hutool.core.bean.BeanUtil.copyProperties(carDto, Car.class);
                String imei = byCarId.getImei();
                try{
                    String terHashId = RedisUtil.getTerHashId(imei);
                    String s = redisService.get(terHashId, RedisConstant.REDIS_TER_LAST_PKGDT);
                    if (CharSequenceUtil.isNotEmpty(s)) {
                        long pkgTimeLong = Long.parseLong(s);
                        long l = System.currentTimeMillis();
                        long l1 = DateTimeUtil.diffDays(new Date(l), new Date(pkgTimeLong));
                        if (l1 > 3) {
                            log.info(CharSequenceUtil.format("检查设备离线imei:{}处理中！",imei));
                            carService.handleMachineOffline(byCarId);
                        }else{
                            LogUtil.info(CharSequenceUtil.format("检查设备离线不处理的imei:{}！",imei));
                        }
                    } else {
                        carService.handleMachineOffline(byCarId);
                    }
                } catch (Exception e){
                    log.info(CharSequenceUtil.format("检查设备离线imei:{}处理失败！",imei));
                }
            }
        }
        log.info("开始手动执行 检查设备离线 ---------------------- 执行完毕");
    }

    @Override
    public JsonResult<List<String>> getDirectlyImeiList(TokenUser user) {
        return JsonResponseUtil.succ(carService.getDirectlyImeiList(user));
    }

    @Override
    public JsonResult<DeviceOverviewVo> getDeviceOverview(TokenUser user, Long targetEntId) {
        return JsonResponseUtil.succ(carService.getDeviceOverview(user, targetEntId));
    }

    @Override
    public JsonResult<Integer> getAllCount(TokenUser user) {
        return JsonResponseUtil.succ(carService.getAllCount(user));
    }

    @Override
    public JsonResult<Long> getCarIdByImei(String imei) {
        return JsonResponseUtil.succ(carService.getCarIdByImei(imei));
    }

    @Override
    public JsonResult<RemoteFleetCarSta> queryOfflineCarByImei(String imei) {
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(carService.queryOfflineCarByImei(imei), RemoteFleetCarSta.class));
    }

    @Override
    public JsonResult<List<com.swd.ljdw.api.pojo.location.third.CarDto>> getCarsByObjectTypeLimit(@RequestBody RemoteGetCarsByObjectTypeLimitDto reqDto) {
        RemoteCarPageDto pageDto = carService.getCarsByObjectTypeLimit(
                reqDto.getObjectIds(),
                reqDto.getObjectType(),
                reqDto.getIsActive(),
                reqDto.getOffset(),
                reqDto.getPageSize(),
                reqDto.getMachineTypes()
        );
        return JsonResponseUtil.succ(pageDto.getCarDtoList(), pageDto.getTotal());
    }

    @Override
    public JsonResult<List<com.swd.ljdw.api.pojo.location.third.CarDto>> getCarsBySubFlagLimit(@RequestBody RemoteGetCarsBySubFlagLimitDto reqDto) {
        RemoteCarPageDto pageDto = carService.getCarsBySubFlagLimit(
                reqDto.getEntId(),
                reqDto.getIsActive(),
                reqDto.getOffset(),
                reqDto.getPageSize(),
                reqDto.getMachineTypes(),
                reqDto.getSubFlag(),
                reqDto.getParentLink()
        );
        return JsonResponseUtil.succ(pageDto.getCarDtoList(), pageDto.getTotal());
    }

    @Override
    public JsonResult<List<com.swd.ljdw.api.pojo.location.third.CarDto>> queryByObjectTypeAndNameAndImei(@RequestBody RemoteQueryByObjectTypeAndNameAndImeiDto reqDto) {

        RemoteCarPageDto pageDto = carService.queryByObjectTypeAndNameAndImei(reqDto.getObjectIds(), reqDto.getObjectType(), reqDto.getSearchContent(), reqDto.getPageSize(), reqDto.getPageIndex());
        return JsonResponseUtil.succ(pageDto.getCarDtoList(), pageDto.getTotal());
    }

    @Override
    public JsonResult<List<com.swd.ljdw.api.pojo.location.third.CarDto>> queryBySubFlagAndNameAndImei(@RequestBody RemoteQueryBySubFlagAndNameAndImeiDto reqDto) {
        RemoteCarPageDto pageDto = carService.queryBySubFlagAndNameAndImei(
                reqDto.getEntId(),
                reqDto.getSearchContent(),
                reqDto.getPageSize(),
                reqDto.getPageIndex(),
                reqDto.getSubFlag(),
                reqDto.getParentLink()
        );
        return JsonResponseUtil.succ(pageDto.getCarDtoList(), pageDto.getTotal());
    }

//    @Override
//    public JsonResult<List<com.swd.ljdw.api.pojo.location.third.CarDto>> queryByObjectTypeAndNameAndImeiBatch(@RequestBody RemoteQueryByObjectTypeBatchReqDto reqDto) {
//        RemoteCarPageDto pageDto = carService.queryByObjectTypeAndNameAndImeiBatch(reqDto);
//        return JsonResponseUtil.succ(pageDto.getCarDtoList(), pageDto.getTotal());
//    }

    @Override
    public JsonResult<List<RemoteCarResDto>> getActiveByEntId(Long entId, Integer pageIndex, Integer pageSize) {
        List<CarDto> activeCarMsg = carService.getActiveByEntId(entId, pageIndex, pageSize);
        return JsonResponseUtil.succ(BeanUtil.copyToList(activeCarMsg, RemoteCarResDto.class));
    }


    @Override
    public JsonResult<Void> fallbackVersion(RemoteFallbackVersionReqDto remoteFallbackVersionReqDto) {
        carService.fallbackVersion(remoteFallbackVersionReqDto);
        return JsonResponseUtil.succ();
    }


    /**
     * 判断是否是视频设备
     * `deviceType` 0：普通设备，1：视频设备',
     * @param imei imei号（单设备用户账号）
     * @return 视频设备 true：是，false：不是
     */
    @PostMapping("/isVideoDevice")
    @Override
    public BaseResult<Boolean> isVideoDevice(@RequestParam String imei) {
        int deviceType = carService.selectDeviceType(imei);
        return JsonResponseUtil.succ(deviceType == 1);
    }

    @Override
    public JsonResult<List<RemoteCarResDto>> getByImeisForShip(RemoteCarImeiReqDto reqDto) {
        return JsonResponseUtil.succ(BeanUtil.copyToList(carService.getByImeisForShip(reqDto.getImeis()), RemoteCarResDto.class));
    }
    
    @Override
    public Integer getActiveCountDeviceByMachineType(List<Integer> machineTypeIdList) {
        return carService.getActiveCountDeviceByMachineType(machineTypeIdList);
    }
    
    @Override
    public List<RemoteCarImeiDto> getActivateDeviceByMachineType(Map<String, Object> page) {
        return carService.getActivateDeviceByMachineType(page);
    }
    
    @Override
    public JsonResult<List<RemoteCarResDto>> queryByMachineNameOrImei(String condition) {
        return JsonResponseUtil.succ(
                Optional.ofNullable(carService.queryByMachineNameOrImei(condition))
                        .map(CarConvertor.INSTANCE::dtoList2RemoteDtoList)
                        .orElse(new ArrayList<>())
        );
    }
    
    @Override
    public JsonResult<RemoteGetCarGroupResDto> getCarGroupById(Long groupId) {
        CarGroupDto carGroupDto = carGroupService.getByCarGroupId(groupId);
        return Optional.ofNullable(carGroupDto)
                .map(CarGroupConvertor.INSTANCE::saveRemoteDtoFromPo)
                .map(JsonResponseUtil::succ)
                .orElse(null);
    }

    @Override
    public JsonResult<List<RemoteCarImeiDto>> getDeviceByEnt(Long entId) {
        return JsonResponseUtil.succ(CarConvertor.INSTANCE.toRemoteCarImeiDtoList(carService.getDeviceByEnt(entId)));
    }
    
    @Override
    public JsonResult<RemoteValidInfoResVo> validImei(RemoteValidImeiReqDto reqDto) {
        Integer operateType = reqDto.getOperateType();
        Assert.notNull(operateType, DetailedErrorType.PARAM_IS_NULL);
        // imei去重
        if (CollectionUtils.isNotEmpty(reqDto.getImeiList())){
            reqDto.setImeiList(reqDto.getImeiList().stream().distinct().map(StringUtils::trim).collect(Collectors.toList()));
        }
        // 根据操作类型进行不同处理
        switch (operateType) {
            case 1:
                // 设备导入
                ValidImportImeiReqInfo importImeiReq = ValidImeiConvertor.INSTANCE.remote2ImportReq(reqDto);
                JsonResult<ImportInfoResDto> importInfoRes = this.validImportImei(importImeiReq);
                
                // 成功则返回失败设备信息，错误则返回错误信息
                return !JsonResponseUtil.isFail(importInfoRes.getRet()) ?
                        JsonResponseUtil.succ(ValidImeiConvertor.INSTANCE.importRes2Remote(importInfoRes.getData()))
                        : JsonResponseUtil.fail(importInfoRes.getMsg());
            case 2:
                // 设备续费
                ValidRefillImeiReqDto refillImeiReq = ValidImeiConvertor.INSTANCE.remote2RefillReq(reqDto);
                JsonResult<RefillInfoResDto> refillImeiRes = this.validRefillImei(refillImeiReq);
                
                // 成功则返回失败设备信息，错误则返回错误信息
                return !JsonResponseUtil.isFail(refillImeiRes.getRet()) ?
                        JsonResponseUtil.succ(ValidImeiConvertor.INSTANCE.refillRes2Remote(refillImeiRes.getData()))
                        : JsonResponseUtil.fail(refillImeiRes.getMsg());
            case 4:
                // 设备升级
                ValidUpgradeImeiReqDto upgradeImeiReq = ValidImeiConvertor.INSTANCE.remote2UpgradeReq(reqDto);
                JsonResult<UpgradeInfoResDto> upgradeImeiRes = this.validUpgradeImei(upgradeImeiReq);
                
                // 成功则返回失败设备信息，错误则返回错误信息
                return !JsonResponseUtil.isFail(upgradeImeiRes.getRet()) ?
                        JsonResponseUtil.succ(ValidImeiConvertor.INSTANCE.upgradeRes2Remote(upgradeImeiRes.getData()))
                        : JsonResponseUtil.fail(upgradeImeiRes.getMsg());
        }
        // 其他类型不做校验
        return JsonResponseUtil.succ(null);
    }
    
    @Override
    public void deleteRecord(Long batchId, Integer operateType) {
        if (operateType == null || batchId == null) {
            return;
        }
        if (operateType.equals(IMPORT_TYPE)) {
            carService.deleteCarImportBatch(batchId);
            return;
        }
        if (operateType.equals(RENEW_TYPE)) {
            carService.deleteCarRefillBatch(batchId);
            return;
        }
        if (operateType.equals(UPGRADE_TYPE)) {
            carService.deleteCarUpgradeBatch(batchId);
        }
    }


    @Override
    public Map<String,List<RemoteCarInfoApi>> findByCarNo(RemoteCarInfoApiVo carInfoApiVo) {
        Map<String, List<RemoteCarInfoApi>> result = Maps.newHashMap();
        Map<String, List<CarInfoApi>> byCarNo = carService.findByCarNo(cn.hutool.core.bean.BeanUtil.copyProperties(carInfoApiVo, CarInfoApiVo.class));
        for (String key : byCarNo.keySet()) {
            List<CarInfoApi> carInfoApis = byCarNo.get(key);
            result.put(key, cn.hutool.core.bean.BeanUtil.copyToList(carInfoApis, RemoteCarInfoApi.class));
        }
        return result;
    }

    @Override
    public JsonResult<com.swd.ljdw.api.pojo.location.third.CarDto> fillCarInfo(com.swd.ljdw.api.pojo.location.third.CarDto car) {
        CarDto carDto = cn.hutool.core.bean.BeanUtil.copyProperties(car, CarDto.class);
        carService.fillCarInfo(carDto, getTokenUser());
        com.swd.ljdw.api.pojo.location.third.CarDto result = cn.hutool.core.bean.BeanUtil.copyProperties(carDto, com.swd.ljdw.api.pojo.location.third.CarDto.class);
        return JsonResponseUtil.succ(result);
    }

    @Override
    public JsonResult<com.swd.ljdw.api.pojo.device.CarStatusDto> getCarStatusByImei(String imei, Integer mapOri) {
        return JsonResponseUtil.succ(carService.getCarStatusByImei(imei, mapOri));
    }

    /**
     * 发送车辆连表更新消息
     * @param carDto 车辆实例
     * @param operateType 操作类型： 1：插入， 2：更新， 3：删除
     */
    private void sendCarJoinMQ(List<CarDto> carDto, Integer operateType) {
        List<CarJoin> carJoins = new ArrayList<>();
        carDto.forEach(car ->{
            CarJoin carJoin = new CarJoin();
            BeanUtils.copyProperties(car, carJoin);
            if (carJoin.getEntId() == null) {
                carJoin.setEntId(car.getUserId());
            }
            LocalDateTime utcNowTime = DateTimeUtil.string2LocalDateTime(DateTimeUtil.getUTCNowTime());
            carJoin.setCustomExpireTime(DateTimeUtil.string2LocalDateTime(car.getCustomExpireTime()));
            if (INSERT.equals(operateType)) {
                carJoin.setCreateTime(utcNowTime);
            }
            carJoin.setUpdateTime(utcNowTime);
            carJoins.add(carJoin);
        });
        mqProducer.sendSyncCarJoinMsg(new SyncCarJoinMsg(
                ObjectUtil.equal(operateType, INSERT) ? carJoins : null,
                ObjectUtil.equal(operateType, UPDATE) ? carJoins : null,
                ObjectUtil.equal(operateType, DELETE) ? carJoins : null
        ));
    }

    @Override
    public JsonResult<List<RemoteS711LMileageVo>> getS711LCarMileages(RemoteS711LMileageDto mileageDto) {
        return JsonResponseUtil.succ(carService.getS711LCarMileages(mileageDto));
    }

    @Override
    public JsonResult<List<RemoteS722LCarInfoVO>> getS722LCarInfo(RemoteS722LCarDTO remoteS722LCarDTO) {
        return JsonResponseUtil.succ(carService.getS722LCarInfo(remoteS722LCarDTO));
    }

    @Override
    public JsonResult<List<com.swd.ljdw.api.pojo.device.api.CarAllStatus>> getComplexListApi(com.swd.ljdw.api.pojo.device.api.CarListReq req) {
        IPage<com.swd.ljdw.api.pojo.device.api.CarAllStatus> page = carService.getComplexListApi(req, req.getUser());
        return JsonResponseUtil.succ(page.getRecords(), Math.toIntExact(page.getTotal()), req.getPageIndex(), req.getPageSize());
    }

    @Override
    public JsonResult<com.swd.ljdw.api.pojo.device.api.CarDto> getByCarIdApi(Long carId) {
        CarDto car = carService.getByCarId(carId);
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        car.setPassword(null);
        return JsonResponseUtil.succ(CarConvertor.INSTANCE.carDtoToApiCarDto(car));
    }

    @Override
    public JsonResult<com.swd.ljdw.api.pojo.device.api.CarDto> getByImeiApi(String imei, TokenUser user) {
        CarDto car = carService.getByImei(imei);
        if (car == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS, user.getLang());
        }

        carService.fillCarInfo(car, user);
        CarStatusDto carStatus = null;
        try {
            carStatus = carStatusService.getCarStatusByImei(car.getImei(), MapConstant.MAP_ORI);
        } catch (Exception e) {
            log.warn("查询车辆状态异常，imei={},exception={}", imei, e.getMessage());
        }
        car.setCarStatus(carStatus);

        return JsonResponseUtil.succ(CarConvertor.INSTANCE.carDtoToApiCarDto(car));
    }

    @Override
    public JsonResult<Void> updateApi(com.swd.ljdw.api.pojo.device.api.CarDto car) {
        CarDto carDB = carService.getByCarIdServiceTime(car.getCarId());
        if (carDB == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        CarDto carDto = CarConvertor.INSTANCE.apiCarDtoToCarDto(car);
        editCarDB(carDto, carDB);
        /** 服务时间 */
        if (carDto.getCustomExpireTime() != null
                && (carDB.getCustomExpireTime() == null || DateTimeUtil.diffDays(carDto.getCustomExpireTime(), carDB.getCustomExpireTime()) != 0)) {
            String oldCustomExpireTime = carDB.getCustomExpireTime();
            carDB.setCustomExpireTime(carDto.getCustomExpireTime());
            carService.updateWithCustomExpireTime(carDB, car.getUser(), oldCustomExpireTime);
        } else {
            carService.update(carDB);
            if (!StringUtil.isEmpty(carDB.getIccid())) {
                redisService.set(RedisUtil.getTerHashId(carDB.getImei()), RedisConstant.REDIS_TER_ICCID, carDB.getIccid());
            }
        }
        // 发送CarJoin
        sendCarJoinMQ(Collections.singletonList(carDB), UPDATE);
        return JsonResponseUtil.succ();
    }
    
    @Override
    public JsonResult<List<CarJoin>> getAllSyncCarJoinMsgFeign() {
        return JsonResponseUtil.succ(carService.getAllCarJoin());
    }
    
    @Override
    public JsonResult<List<Long>> queryAllCarIdsByEntIdAndActive(Long targetEntId, boolean isActive) {
        return JsonResponseUtil.succ(carService.queryAllCarIdsByEntIdAndActive(targetEntId, isActive));
    }

    @Override
    public JsonResult<List<RemoteCarDto>> getByUserIdPageApi(TokenUser user, Long userId, Integer rowCount, Integer pageNO, Boolean recursion, Integer mapType) {
        if (userId == null) {
            userId = user.getUserId();
        }
        EnterpriseDto enterprise = enterpriseService.getEnterpriseById(userId);
        RemoteCarPageDto carPageDto = carService.getCarsBySubFlagLimit(userId, null, (pageNO - 1) * rowCount, rowCount, null, recursion ? 1 : 0, enterprise.getParentLink());
        if (carPageDto.getTotal() == 0) {
            return JsonResponseUtil.succ(new ArrayList<>());
        }
        List<CarDto> carDtoList = BeanUtil.copyToList(carPageDto.getCarDtoList(), CarDto.class);
        //平装组名
        for (CarDto carDto : carDtoList) {
            if (carDto.getCarGroupId() != null) {
                CarGroupDto carGroupDto = carGroupService.getByCarGroupId(carDto.getCarGroupId());
                carDto.setName(Objects.nonNull(carGroupDto) ? carGroupDto.getName() : "");
            }

            if (carDto.getUserId() != null) {
                List<CarGroupDto> carGroupDtos = carGroupService.getByEntId(carDto.getUserId());
                if (!carGroupDtos.isEmpty()) {
                    carDto.setCarGroups(carGroupDtos);
                }
            }
        }


        //获取已经激活的设备id
        List<Long> activeCarIds = new ArrayList<>();
        for (CarDto carDto : carDtoList) {
            if (carDto.getActiveTime() == null) {
                continue;
            }
            activeCarIds.add(carDto.getCarId());
        }
        List<CarStatusDto> carStatus = carStatusService.getStatusByCarIds(activeCarIds, mapType);
        Map<Long, CarStatusDto> carStatusMap = new HashMap<>(carStatus.size()+1);
        for (CarStatusDto cs : carStatus) {
            carStatusMap.put(cs.getCarId(), cs);
        }
        //平装数据
        for (CarDto carDto : carDtoList) {
            CarStatusDto cs = carStatusMap.get(carDto.getCarId());
            if (cs != null) {
                carDto.setCarStatus(cs);
            }
        }

        JsonResult<List<RemoteCarDto>> result = JsonResponseUtil.succ(BeanUtil.copyToList(carDtoList, RemoteCarDto.class));
        result.setTotal(carPageDto.getTotal());

        return result;
    }
    
    @Override
    public JsonResult<Boolean> addImageAndBoundDevice(Long carId, String imageId, Integer deviceImageType) {
        Boolean isSucc = carService.addImageAndBoundDevice(carId, imageId, deviceImageType);
        return JsonResponseUtil.succ(isSucc);
    }
    
    @Override
    public JsonResult<Integer> getActiveImeisCountFeign() {
        return JsonResponseUtil.succ(carService.getActiveImeisCount());
    }
    
    @Override
    public JsonResult<List<String>> getActiveImeisByPageFeign(@RequestBody Map<String, Object> page) {
        return JsonResponseUtil.succ(carService.getActiveImeisByPage(page));
    }

    @Override
    @GetMapping("/listCarUserBatchByImei")
    public JsonResult<List<RemoteCarUserDTO>> listCarUserBatchByImei (@RequestBody RemoteCarUserReqDto reqDto) {

        return JsonResponseUtil.succ(carService.listCarUserBatchByImei(reqDto.getImeiList()));
    }

    @Override
    @GetMapping("/queryByUserIdAndGroupIdPageCount")
    public JsonResult<Integer> queryByUserIdAndGroupIdPageCount(@RequestParam("objectId") Long objectId,
                                                                @RequestParam("objectType") Integer objectType,
                                                                @RequestParam("carGroupId") Long carGroupId) {
        return JsonResponseUtil.succ(carService.queryByUserIdAndGroupIdPageCount(objectId, objectType, carGroupId));
    }

    @GetMapping("/clearClientDevice")
    public JsonResult<Void> clearClientDevice() {
        carService.clearClientDevice();
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/getVideoCountStat")
    public JsonResult<RemoteVideoCountStatResDto> getVideoCountStat(@RequestBody RemoteVideoCountStatReqDto reqDto) {
        return JsonResponseUtil.succ(carService.getVideoCountStatDto(reqDto));
    }

    @Override
    @PostMapping("/getCarIdsByMachineTypesCount")
    public Integer getCarIdsByMachineTypesCount(@RequestBody RemoteMachineTypesReqDto machineTypesReqDto) {
        return carService.getCarIdsByMachineTypesCount(machineTypesReqDto.getMachineTypes());
    }

    @Override
    @PostMapping("/getCarIdsByMachineTypes")
    public List<RemoteCarResDto> getCarIdsByMachineTypes(@RequestBody RemoteMachineTypesReqDto machineTypesReqDto) {
        return carService.getCarIdsByMachineTypes(machineTypesReqDto.getMachineTypes(), machineTypesReqDto.getOffset(), machineTypesReqDto.getPageSize());
    }
    @Override
    public JsonResult<List<CountDeviceByParentLinkListResDto>> countDeviceByParentLinkListApi(CountDeviceByParentLinkListReqDto countDeviceByParentLinkListReqDto) {
        return JsonResponseUtil.succ(carService.countDeviceByParentLinkListApi(countDeviceByParentLinkListReqDto));
    }

    /**
     * 刷新车辆版本缓存
     * @param imeis imei号列表
     * @return JsonResult
     */
    @PostMapping("/refreshCarVersion")
    public JsonResult<Void> refreshCarVersionCache(@RequestBody List<String > imeis) {
        TokenUser tokenUser = getTokenUser();
        carService.refreshCarVersionCache(imeis,tokenUser);
        return JsonResponseUtil.succ();
    }


    @Override
    @GetMapping("/getCarsByUserIdMachineTypeId")
    public JsonResult<List<RemoteCarResDto>> getCarsByUserIdMachineTypeId(@RequestParam("allChildId") List<Long> allChildId,
                                                                          @RequestParam("machineTypeId")Integer machineTypeId) {
        List<CarDto> cars = carService.getCarsByUserIdMachineTypeId(allChildId, machineTypeId);
        return JsonResponseUtil.succ(BeanUtil.copyToList(cars, RemoteCarResDto.class));
    }

    @Override
    public JsonResult<List<RemoteCarStaDto>> queryStopCarPageApi(Long userId, Boolean recursion, Integer startTime, Integer endTime, Integer rowCount, Integer pageNO){
        JsonResult<List<CarSta>> listJsonResult = this.queryStopCarPage(userId, recursion, startTime, endTime, rowCount, pageNO);
        return JsonResponseUtil.succ(BeanUtil.copyToList(listJsonResult.getData(), RemoteCarStaDto.class), listJsonResult.getTotal());
    }

    @Override
    public JsonResult<List<com.swd.ljdw.api.pojo.location.third.CarDto>> getNotUseByUserIdsPageApi(Long userId, Boolean recursion, Integer rowCount, Integer pageNO){
        JsonResult<List<CarDto>> notUseByUserIdsPage = this.getNotUseByUserIdsPage(userId, recursion, rowCount, pageNO);
        return JsonResponseUtil.succ(BeanUtil.copyToList(notUseByUserIdsPage.getData(), com.swd.ljdw.api.pojo.location.third.CarDto.class), notUseByUserIdsPage.getTotal());
    }
}
