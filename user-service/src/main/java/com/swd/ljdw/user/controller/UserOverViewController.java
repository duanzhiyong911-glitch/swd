package com.swd.ljdw.user.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.swd.ljdw.api.feign.alarm.RemoteMachineAlarmService;
import com.swd.ljdw.api.feign.location.RemotePositionArchiveService;
import com.swd.ljdw.api.pojo.alarm.GetAlarmCountByCarIdsDto;
import com.swd.ljdw.api.pojo.device.DeviceOverviewVo;
import com.swd.ljdw.api.pojo.device.RemoteExpireCarCountOverviewResDto;
import com.swd.ljdw.api.pojo.location.business.OverViewMileageReqDto;
import com.swd.ljdw.api.pojo.location.mileage.DataStatisticDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.dto.mid.MachineTypeStaDto;
import com.swd.ljdw.user.entity.dto.res.AppUserOverviewResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.EnterpriseTreeResDto;
import com.swd.ljdw.user.entity.pojo.MachineType;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.business.MachineTypeSta;
import com.swd.ljdw.user.entity.pojo.query.AlarmReqVO;
import com.swd.ljdw.user.entity.vo.CustomerOverviewVo;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.service.tree.TreeRestructionService;
import com.swd.ljdw.user.util.HttpClientUtil;
import com.swd.ljdw.user.util.StringUtil;
//import com.zzc.treecache.pojo.inner.Group;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.text.NumberFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 用户
 * @author Leon
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "用户概览")
@Slf4j
@RestController
@RequestMapping("/user/overview")
public class UserOverViewController extends AbstractController {
    @Autowired
    private UserService userService;

    @Autowired
    private AuthService authService;

    @Autowired
    private TreeRestructionService treeService;

    @Autowired
    private CarService carService;

    @Autowired
    private RemoteMachineAlarmService remoteMachineAlarmService;

    @Autowired
    private RemotePositionArchiveService remotePositionArchiveService;

    @Autowired
    private EnterpriseService enterpriseService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private MachineTypeService machineTypeService;

    @Autowired
    private ThreadPoolTaskExecutor commonUserThreadPool;

    @Autowired
    private RedisService redisService;

    @ApiOperation("客户概览数据")
    @ApiImplicitParam(name = "targetEntId", value = "指定客户（默认登录用户所属组织）", dataType = "long", dataTypeClass = Long.class)
    @GetMapping("/base/sub")
    public JsonResult<CustomerOverviewVo> getBaseSub(Long targetEntId) {
        TokenUser user = getTokenUser();
        if (Objects.nonNull(targetEntId)) {
            authService.checkEntAuth(user, targetEntId);
        }
        return JsonResponseUtil.succ(enterpriseService.getBaseSub(user, targetEntId));
    }

    @ApiOperation("获取客户设备的概览信息")
    @ApiImplicitParam(name = "targetEntId", value = "指定客户（默认登录用户所属组织）", dataType = "long", dataTypeClass = Long.class)
    @GetMapping("/base/device")
    public JsonResult<DeviceOverviewVo> getBaseDevice(Long targetEntId) {
        TokenUser user = getTokenUser();
        if (Objects.nonNull(targetEntId)) {
            authService.checkEntAuth(user, targetEntId);
        }
        return JsonResponseUtil.succ(deviceService.getDeviceOverview(user, targetEntId));
    }

    /**
     * 数据概览
     * @author: saiuna
     * @Date: 2021/1/19  18:09
     */
//    @ApiOperation("数据概览")
//    @ApiImplicitParam(name = "params" , value = "预警请求VO", dataType = "AlarmReqVO", dataTypeClass = AlarmReqVO.class)
//    @GetMapping("/base/data")
//    public JsonResult getBaseData(AlarmReqVO params) {
//        User user = getUser();
//        Long userId = user.getUserId();
//        Integer userType = user.getUserType();
//        if (StringUtil.isBlank(params.getStartTime()) || StringUtil.isBlank(params.getEndTime())) {
//            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
//        }
//        Long diffDays = DateTimeUtil.diffDays(params.getEndTime(), params.getStartTime());
//        if(diffDays<0||diffDays>31) {
//            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
//        }
//
//        params.setUserId(userId);
//        params.setUserType(userType);
//        List<Long> carIds = new ArrayList<>();
//        List<String> imeis = new ArrayList<>();
//        List<CarDto> carDtos = new ArrayList<>();
//        if (!user.getUserType().equals(UserConstant.ACCOUNT_CAR)) {
//            carDtos = carService.getActiveImeiAndCarIdByUser(userId);
//        } else {
//            CarDto carDto = carService.getByCarId(userId);
//            if (carDto != null) {
//                imeis.add(carDto.getImei());
//                carIds.add(carDto.getCarId());
//            }
//        }
//
//        //当月告警数量
//        Integer alarmCount = 0;
//        Double mileage = 0D;
////        Integer overSpeedCount=0;
//        //暂定 限制在300以内
//        if (carDtos.size() > 0 && carDtos.size() <= 300) {
//
//            carDtos.forEach(item ->{
//                carIds.add(item.getCarId());
//                imeis.add(item.getImei());
//            });
//
//            GetAlarmCountByCarIdsDto dto = new GetAlarmCountByCarIdsDto();
//            dto.setCarIds(carIds);
//            dto.setStartTime(params.getStartTime());
//            dto.setEndTime(params.getEndTime());
//            alarmCount = remoteMachineAlarmService.getAlarmCountByCarIds(dto).getData();
//            //CommonBaseReq baseReq = new CommonBaseReq(params.getStartTime(), params.getEndTime(), userId, userType);
//            //设备总数-总里程
//            OverViewMileageReqDto overViewMileageReqDto = new OverViewMileageReqDto();
//            overViewMileageReqDto.setUserId(userId);
//            overViewMileageReqDto.setUserType(userType);
//            overViewMileageReqDto.setStartTime(params.getStartTime());
//            overViewMileageReqDto.setEndTime(params.getEndTime());
//            overViewMileageReqDto.setImeis(imeis);
//            JsonResult<DataStatisticDto> overViewMieageByUser = remotePositionArchiveService.getOverViewMieageByUser(overViewMileageReqDto);
//            DataStatisticDto data = overViewMieageByUser.getData();
//            mileage = data.getTotalMileage();
//        }
//
//        if (carIds.size() > 300) {
//            alarmCount = -1;
//            mileage = -1D;
//        }
//
////        //包含下级
////        Group group = treeService.getGroupInfo(userId);
////        //设备总数
////        int deviceCount =  group != null ? group.totalNode : 0;
//
//        int deviceCount = 0;
//        if (UserConstant.ACCOUNT_CAR.equals(user.getUserType())) {
//            deviceCount = 1;
//        } else {
//            /** 设置设备总数和库存总数 */
//            //包含下级
//            Group group = treeService.getGroupInfo(user.getUserId());
//            if (group != null) {
//                deviceCount = group.nodes.length;
//            }
//        }
//
//        Map<String, Object> result = new HashMap<>();
//        result.put("alarmCount", alarmCount);
////        result.put("overSpeedCount",overSpeedCount);
//        result.put("mileage", mileage);
//        result.put("deviceCount", deviceCount);
//        return JsonResponseUtil.succ(result);
//    }

    /**
     * 经销商APP页面数据概览（针对APP）
     */
    @ApiOperation("经销商APP页面数据概览（针对APP）")
    @GetMapping("/base/appData")
    public JsonResult<AppUserOverviewResDto> getBaseDataToApp(HttpServletRequest request) {
        TokenUser user = getTokenUser();
        if (Objects.equals(user.getUserType(), UserConstant.USER_TYPE_CAR)) {
            log.warn("{}调用/user/overview/base/appData接口，不支持单车用户", HttpClientUtil.getClientName(request));
            return JsonResponseUtil.succ();
        }
        Long entId = user.getEntId();
        String appHomePageKey = String.format(RedisConstant.APP_HOME_PAGE_DEVICE_STATIC, entId);
        String value = redisService.get(appHomePageKey);
        if (StringUtils.isNoneBlank(value)){
            return JsonResponseUtil.succ(JSON.parseObject(value, AppUserOverviewResDto.class));
        }
        // 获取包含下级的所有客户，不包含自己
        CompletableFuture<Integer> subCountFuture = CompletableFuture.supplyAsync(
                () -> userService.getAllSubCount(user), commonUserThreadPool);
        // 获取客户数量
        Integer subCount = 0;

        // 过期数量和即将过期数量
        CompletableFuture<RemoteExpireCarCountOverviewResDto> expiringCountFuture = CompletableFuture.supplyAsync(
                () -> carService.getExpireCarCount(user), commonUserThreadPool);

        String key = RedisConstant.getSassEntTreeKey(user.getEntId());
        String hmget = redisService.get(key, user.getEntId().toString());

        List<CompletableFuture> completableFutureList = Lists.newArrayList();
        completableFutureList.add(subCountFuture);
        completableFutureList.add(expiringCountFuture);
        CompletableFuture<Integer> allCountFuture = null;
        if (StringUtils.isBlank(hmget)){
            // 统计所有下级设备数量
            allCountFuture = CompletableFuture.supplyAsync(
                    () -> carService.getAllCount(user), commonUserThreadPool);
            completableFutureList.add(allCountFuture);
        }
        CompletableFuture<Void> allSteps = CompletableFuture.allOf(completableFutureList.toArray(new CompletableFuture[0]));

        Integer allCount = 0;
        RemoteExpireCarCountOverviewResDto remoteExpireCarCountOverviewResDto = null;
        try {
            // 等待所有步骤完成
            allSteps.get();
            // 获取每个步骤的结果
            subCount = subCountFuture.get();
            remoteExpireCarCountOverviewResDto = expiringCountFuture.get();
            if (StringUtils.isBlank(hmget)){
                allCount = allCountFuture.get();
            } else {
                EnterpriseTreeResDto enterpriseTreeResDto = JSON.parseObject(hmget, EnterpriseTreeResDto.class);
                allCount = enterpriseTreeResDto.getAllDeviceCount();
            }
        } catch (Exception e) {
            log.error("getBaseDataToApp error", e);
            return JsonResponseUtil.fail(SourceErrorType.SERVICE);
        }
        AppUserOverviewResDto appUserOverviewResDto = new AppUserOverviewResDto(subCount,
                remoteExpireCarCountOverviewResDto.getExpiredCount(),
                remoteExpireCarCountOverviewResDto.getExpiringCount(),
                allCount
        );
        redisService.setNx(appHomePageKey, JSON.toJSONString(appUserOverviewResDto),RedisConstant.REDIS_EXPIRE_45_MIN, TimeUnit.MINUTES);
        return JsonResponseUtil.succ();
    }

    /**
     * 获取设备类型统计-默认不包含下级
     * @Date: 2021/2/23  9:34
     */
    @ApiOperation("获取设备类型统计-默认不包含下级")
    @ApiImplicitParam(name = "isSub", value = "是否包含下级（默认不包含）", required = false, dataType = "boolean", dataTypeClass = Boolean.class)
    @GetMapping("/machineTypeSta")
    @Deprecated
    public JsonResult getMachineTypeSta(@RequestParam(defaultValue = "false") Boolean isSub) {
        TokenUser user = getTokenUser();
        List<MachineTypeSta> machineTypeStas = new ArrayList<>();
        List<MachineType> machineTypeList = machineTypeService.getAll();
        Map<Integer, String> machineType2Name = machineTypeList.stream().collect(Collectors.toMap(
                MachineType::getMachineTypeId,
                MachineType::getMachineTypeName,
                (oldVal, newVal) -> oldVal
        ));

        //单车用户
        if (UserUtils.singleDevice(user)) {
            CarDto carDto = carService.getByCarId(user.getUserId());
            if (carDto == null) {
                throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST_ERROR);
            }
            Integer machineType = carDto.getMachineType();
            machineTypeStas.add(MachineTypeSta.builder().machineType(machineType).machineTypeName(machineType2Name.get(machineType)).scount(1).build());
            return JsonResponseUtil.succ(machineTypeStas);
        }

        // 非单设备用户尝试读取缓存
        Map<String, Object> cacheMap = getMachineTypeCountCache(user.getEntId(), isSub);
        if (MapUtils.isNotEmpty(cacheMap)) {
            return JsonResponseUtil.succ(cacheMap);
        }

        Map<String, Object> resultMap = new HashMap<>();
        try {
            List<Long> entIds = new ArrayList<>();
            if (!isSub) {
                entIds.add(user.getEntId());
            }
            List<MachineTypeStaDto> resultList = carService.getMachineTypeSta(entIds, isSub);
            List<MachineTypeStaDto> list=resultList.stream().skip(0).limit(5).collect(Collectors.toList());
            int sum_getScount = resultList.stream().skip(5).limit(resultList.size()).mapToInt(MachineTypeStaDto::getScount).sum();
            MachineTypeStaDto machineTypeSta=new MachineTypeStaDto();
            machineTypeSta.setMachineType(0);
            machineTypeSta.setMachineTypeName("其他");
            machineTypeSta.setScount(sum_getScount);
            list.add(machineTypeSta);
            int sum=list.stream().mapToInt((x)->x.getScount()).sum();
            for (MachineTypeStaDto machineTypeSta1: list) {
                machineTypeSta1.setMachineTypeName(machineType2Name.get(machineTypeSta1.getMachineType()));
                machineTypeSta1.setPercent(calculatePercentage(machineTypeSta1.getScount(),sum));
            }
            for (MachineTypeStaDto machineTypeSta1: resultList) {
                machineTypeSta1.setMachineTypeName(machineType2Name.get(machineTypeSta1.getMachineType()));
                machineTypeSta1.setPercent(calculatePercentage(machineTypeSta1.getScount(),sum));
            }
            resultMap.put("list",list);
            resultMap.put("resultList", JSONObject.parseArray(JSONObject.toJSONString(resultList, SerializerFeature.DisableCircularReferenceDetect), Object.class));
            addMachineTypeCountCache(user.getEntId(), isSub, resultMap);
        } catch (Exception e) {
            log.error("group by 超时  ", e);
            return JsonResponseUtil.succ(Collections.emptyList());
        }
        return JsonResponseUtil.succ(resultMap);
    }

    private void addMachineTypeCountCache(Long entId, Boolean isSub, Map<String, Object> resultMap) {
        String key = RedisConstant.getMachineTypeCountCacheKey(entId, isSub);
        redisService.setNx(key, JSONObject.toJSONString(resultMap), 35, TimeUnit.MINUTES);
    }

    private Map<String, Object> getMachineTypeCountCache(Long entId, Boolean isSub) {
        String key = RedisConstant.getMachineTypeCountCacheKey(entId, isSub);
        String value = redisService.get(key);
        if (StringUtils.isNotBlank(value)) {
            return JSONObject.parseObject(value, HashMap.class);
        }
        return Collections.emptyMap();
    }


    public static Double calculatePercentage(int num1, int sum) {
        NumberFormat numberFormat = NumberFormat.getInstance();
        numberFormat.setMaximumFractionDigits(2);
        if (sum==0){
            return 0.00;
        }
        String result = numberFormat.format((float) num1 / (float) sum * 100);
        return Double.valueOf(result);
    }



}