package com.swd.ljdw.location.service.function;

import com.google.common.collect.Maps;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.service.FunctionVersionChecker;
import com.swd.ljdw.base.core.util.AspectJoinPointUtils;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.CarUtils;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.RedisUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.location.feign.service.SassFunctionFeignService;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.service.SassFunctionService;
import com.swd.ljdw.location.util.ValidatorUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.aspectj.lang.JoinPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class QueryHistoryCheckerImpl implements FunctionVersionChecker {

    Map<Long, Integer> queryRangeMap = Maps.newHashMap();

    public QueryHistoryCheckerImpl(){
        super();
        checkers.put("/position/queryHistory", this);
        checkers.put("/fleet/position/queryHistory", this);
        queryRangeMap.put(1011L, 7);
        queryRangeMap.put(1012L, 30);
        queryRangeMap.put(1013L, 180);
    }

    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private RemoteCarService remoteCarService;

    @Override
    public void check(JoinPoint joinPoint, TokenUser user, FunctionVersionCheck versionCheck, String uri) {
        // 1. 解析 carId
        Long carId = resolveCarId(joinPoint, versionCheck, user);
        validateCarId(carId);

        // 2. 获取当前时间
        String nowTime = DateTimeUtil.getNowTime();

        // 3. 查询版本缓存或远程数据
        String versionId = getVersionIdFromCache(carId);

        // 4. 判断是否处于有效期内
        boolean isLife = isCarServiceValid(carId, nowTime, versionId);

        // 5. 处理功能权限和时间范围限制
        handleFunctionAndTimeRange(joinPoint, user, versionCheck, carId, versionId, isLife, nowTime);
    }

    private Long resolveCarId(JoinPoint joinPoint, FunctionVersionCheck versionCheck, TokenUser user) {
        if (versionCheck.includeSingleDevice() && UserUtils.singleDevice(user)){
            return user.getUserId();
        }
        String fieldsValue = AspectJoinPointUtils.getFieldsValue(joinPoint, versionCheck, versionCheck.columnKey());
        ColumnKeyType columnKeyType = versionCheck.columnKeyType();

        if (ColumnKeyType.CARID.equals(columnKeyType)) {
            return NumberUtils.toLong(fieldsValue, 0L);
        } else {
            String carIdString = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + fieldsValue, RedisConstant.REDIS_TER_ID);
            return NumberUtils.toLong(carIdString, 0L);
        }
    }

    private void validateCarId(Long carId) {
        if (Objects.isNull(carId) || carId <= 0L) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
        }
    }

    private String getVersionIdFromCache(Long carId) {
        return redisService.get(RedisUtil.getDeviceVersionKey(carId));
    }

    private boolean isCarServiceValid(Long carId, String nowTime, String versionId) {
        if (StringUtils.isNotBlank(versionId)) {
            String customExpireTime = remoteCarService.getCustomExpireTimeByCarId(carId).getData();
            return CarUtils.isLife(customExpireTime, nowTime);
        }

        RemoteCarResDto carResDto = remoteCarService.getByCarIdFeign(carId).getData();
        if (carResDto == null) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
        }

        boolean life = CarUtils.isLife(carResDto.getCustomExpireTime(), nowTime);

        long liveTime = DateTimeUtil.diffSeconds(carResDto.getServiceTimeOrigin(), nowTime);
        if (liveTime > 0) {
            redisService.setNx(RedisConstant.DEVICE_VERSION_KEY + carId, carResDto.getVersionId().toString(), liveTime, TimeUnit.SECONDS);
        }

        return life;
    }

    private void handleFunctionAndTimeRange(JoinPoint joinPoint, TokenUser user, FunctionVersionCheck versionCheck, Long carId, String versionId, boolean isLife, String nowTime) {
        if (!isLife) {
            throw buildExpiredException(user.getEntId());
        }

        long requiredFunctionId = versionCheck.functionId();
        String versionKey = RedisUtil.getVersionKey(NumberUtils.toLong(versionId, 0L));
        Set<String> functionIdSet = redisService.members(versionKey);

        if (CollectionUtils.isEmpty(functionIdSet) || !functionIdSet.contains(String.valueOf(requiredFunctionId))) {
            throw buildNoPermissionException(user.getEntId());
        }

        List<Long> historyFunctionIds = new ArrayList<>(queryRangeMap.keySet());
        long myMaxFunctionId = findMaxAvailableFunction(functionIdSet, historyFunctionIds);

        if (myMaxFunctionId == 0) {
            throw buildNoPermissionException(user.getEntId());
        }

        int tipTimeRange = queryRangeMap.getOrDefault(myMaxFunctionId, 7);

        String startTime = AspectJoinPointUtils.getFieldsValue(joinPoint, versionCheck, "startTime");
        String endTime = DateTimeUtil.getNowTime();

        validateTimeRange(startTime, endTime, tipTimeRange, user.getEntId());
    }

    private long findMaxAvailableFunction(Set<String> functionIdSet, List<Long> historyFunctionIds) {
        return functionIdSet.stream()
                .map(id -> NumberUtils.toLong(id, 0L))
                .filter(historyFunctionIds::contains)
                .max(Long::compare)
                .orElse(0L);
    }

    private void validateTimeRange(String startTime, String endTime, int tipTimeRange, Long entId) {
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);

        endTime = DateTimeUtil.getCorrectTime(endTime);
        startTime = DateTimeUtil.getCorrectTime(startTime);

        InformationCard infoCard = getInformationCard(entId, ErrorTranslateCode.VERSION_CONTRL_SEVEN_DAY_APP, ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC);
        infoCard.setAppRemark(String.format(infoCard.getAppRemark(), tipTimeRange));

        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, tipTimeRange, "10070", "40005", "版本管控", infoCard);
    }

    private BaseException buildNoPermissionException(Long entId) {
        InformationCard infoCard = getInformationCard(entId,
                ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP,
                ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC);
        return new BaseException("10070", "40005", "版本管控", infoCard);
    }

    private BaseException buildExpiredException(Long entId) {
        InformationCard infoCard = getInformationCard(entId,
                ErrorTranslateCode.VERSION_CONTRL_SEVEN_DAY_APP,
                ErrorTranslateCode.VERSION_CONTRL_SEVEN_DAY_EXPIRED_PC);
        // 默认提示天数
        infoCard.setAppRemark(String.format(infoCard.getAppRemark(), 7));
        return new BaseException("10070", "40005", "版本管控", infoCard);
    }

    private InformationCard getInformationCard(Long entId, ErrorTranslateCode appCode, ErrorTranslateCode pcCode) {
        return remoteEnterpriseService.getServiceInformation(entId, appCode.getTransCode(), pcCode.getTransCode()).getData();
    }



//    @Override
//    public void check(JoinPoint joinPoint , TokenUser user, FunctionVersionCheck versionCheck, String uri) {
//        long requiredFunctionId = versionCheck.functionId();
//        Long carId = null;
//        ColumnKeyType columnKeyType = versionCheck.columnKeyType();
//        // 不依赖于其他字段做判断
//        String fieldsValue = AspectJoinPointUtils.getFieldsValue(joinPoint, versionCheck, versionCheck.columnKey());
//        if (ColumnKeyType.CARID.equals(columnKeyType)){
//            carId  = NumberUtils.toLong(fieldsValue, 0L);
//        } else {
//            String carIdString = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + fieldsValue, RedisConstant.REDIS_TER_ID);
//            carId = NumberUtils.toLong(carIdString, 0L);
//        }
//        if (versionCheck.includeSingleDevice() && UserUtils.singleDevice(user)){
//            carId = user.getUserId();
//        }
//        if (Objects.isNull(carId) || carId <= 0L){
//            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
//        }
//        // 根据carId获取版本，版本如果没有，则去查询是否已经过期的付费版本，有则过期提示，没有则不支持该功能
//        String versionId = redisService.get(RedisUtil.getDeviceVersionKey(carId));
//        Integer tipTimeRange = 7;
//        String nowTime = DateTimeUtil.getNowTime();
//        if (StringUtils.isNotBlank(versionId)){
//            // 版本并未过期，查看用户到期时间是否过期
//            String customExpireTime = remoteCarService.getCustomExpireTimeByCarId(carId).getData();
//            boolean isLife = StringUtils.isBlank(customExpireTime) || DateTimeUtil.compare_date(new SimpleDateFormat(DateTimeUtil.YMD_FORMAT), nowTime, customExpireTime);
//            if (isLife){
//                long myMaxFunctionId = 0L;
//                String versionKey = RedisUtil.getVersionKey(NumberUtils.toLong(versionId, 0L));
//                Set<String> functionIdSet = redisService.members(versionKey);
//                if (CollectionUtils.isEmpty(functionIdSet) || !functionIdSet.contains(Long.toString(requiredFunctionId))){
//                    InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
//                            user.getEntId(),
//                            ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
//                            ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
//                    ).getData();
//                    throw new BaseException("10070", "40005", "版本管控", informationCard);
//                } else {
//                    List<Long> historyFunctionIds = new ArrayList<>(queryRangeMap.keySet());
//                    for (String functionIdStr : functionIdSet) {
//                        long functionId = NumberUtils.toLong(functionIdStr, 0L);
//                        if (historyFunctionIds.contains(functionId) && functionId > myMaxFunctionId){
//                            myMaxFunctionId = functionId;
//                        }
//                    }
//                    String startTime = AspectJoinPointUtils.getFieldsValue(joinPoint, versionCheck, "startTime");
//                    String endTime = DateTimeUtil.getNowTime();
//                    //校验
//                    Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
//                    Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
//                    tipTimeRange = queryRangeMap.get(myMaxFunctionId);
//                    endTime = DateTimeUtil.getCorrectTime(endTime);
//                    startTime = DateTimeUtil.getCorrectTime(startTime);
//
//                    InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
//                            user.getEntId(),
//                            ErrorTranslateCode.VERSION_CONTRL_SEVEN_DAY_APP.getTransCode(),
//                            ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
//                    ).getData();
//                    informationCard.setAppRemark(String.format(informationCard.getAppRemark(), tipTimeRange));
//                    ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, tipTimeRange,"10070","40005", "版本管控", informationCard);
//                }
//            } else {
//                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
//                        user.getEntId(),
//                        ErrorTranslateCode.VERSION_CONTRL_SEVEN_DAY_APP.getTransCode(),
//                        ErrorTranslateCode.VERSION_CONTRL_SEVEN_DAY_EXPIRED_PC.getTransCode()
//                ).getData();
//                informationCard.setAppRemark(String.format(informationCard.getAppRemark(), tipTimeRange));
//                throw new BaseException("10070", "40005", "版本管控", informationCard);
//            }
//        } else {
//            RemoteCarResDto carResDto = remoteCarService.getByCarIdFeign(carId).getData();
//            if (Objects.isNull(carResDto)){
//                throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
//            }
//            boolean isLife = StringUtils.isBlank(carResDto.getCustomExpireTime()) || DateTimeUtil.compare_date(new SimpleDateFormat(DateTimeUtil.YMD_FORMAT), nowTime, carResDto.getCustomExpireTime());
//            if (!isLife){
//                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
//                        user.getEntId(),
//                        ErrorTranslateCode.VERSION_CONTRL_SEVEN_DAY_APP.getTransCode(),
//                        ErrorTranslateCode.VERSION_CONTRL_SEVEN_DAY_EXPIRED_PC.getTransCode()
//                ).getData();
//                informationCard.setAppRemark(String.format(informationCard.getAppRemark(), tipTimeRange));
//                throw new BaseException("10070", "40005", "版本管控", informationCard);
//            }
//            long liveTime = DateTimeUtil.diffSeconds(carResDto.getServiceTimeOrigin(), nowTime);
//            if (liveTime > 0){
//                redisService.setNx(RedisConstant.DEVICE_VERSION_KEY+carId, carResDto.getVersionId().toString(), liveTime , TimeUnit.SECONDS);
//            }
//        }
//    }
}
