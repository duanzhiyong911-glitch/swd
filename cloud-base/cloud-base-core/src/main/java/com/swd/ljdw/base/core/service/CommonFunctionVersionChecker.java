package com.swd.ljdw.base.core.service;

import com.google.common.collect.Maps;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.constant.CommonHandler;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.AspectJoinPointUtils;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.function.FunctionCarDto;
import com.swd.ljdw.commons.pojo.function.FunctionInformationCard;
import com.swd.ljdw.commons.util.CarUtils;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.RedisUtil;
import com.swd.ljdw.commons.util.UserUtils;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.aspectj.lang.JoinPoint;

import java.text.SimpleDateFormat;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 通用功能版本校验器
 */
@Data
public abstract class CommonFunctionVersionChecker {

    public static Map<CommonHandler, CommonFunctionVersionChecker> checkers = Maps.newHashMap();

//    public abstract void check(JoinPoint joinPoint , TokenUser user, FunctionVersionCheck versionCheck, String uri);

    public final void check(JoinPoint joinPoint , TokenUser user, FunctionVersionCheck versionCheck, String uri){
        long requiredFunctionId = versionCheck.functionId();
        Long carId = resolveCarId(joinPoint, versionCheck, user);
        validateCarId(carId);

        String versionId = getVersionId(carId);
        String nowTime = DateTimeUtil.getNowTime();

        if (StringUtils.isNotBlank(versionId)) {
            handleWithVersionCache(carId, versionId, requiredFunctionId, nowTime, user);
        } else {
            handleWithoutVersionCache(carId, nowTime, user);
        }
    }

    private Long resolveCarId(JoinPoint joinPoint, FunctionVersionCheck versionCheck, TokenUser user) {
        Long carId = null;
        ColumnKeyType columnKeyType = versionCheck.columnKeyType();
        if (versionCheck.dependColumn()) {
            String dependFieldsValue = AspectJoinPointUtils.getFieldsValue(joinPoint, versionCheck, versionCheck.dependColumnKey());
            if (StringUtils.isNotBlank(dependFieldsValue) && !dependFieldsValue.equals(versionCheck.dependColumnValue())) {
                return null;
            }
            if (StringUtils.isNotBlank(dependFieldsValue) && dependFieldsValue.equals(versionCheck.dependColumnValue())) {
                String fieldsValue = AspectJoinPointUtils.getFieldsValue(joinPoint, versionCheck, versionCheck.columnKey());
                return NumberUtils.toLong(fieldsValue, 0L);
            }
        } else {
            String fieldsValue = AspectJoinPointUtils.getFieldsValue(joinPoint, versionCheck, versionCheck.columnKey());
            if (ColumnKeyType.CARID.equals(columnKeyType)) {
                carId = NumberUtils.toLong(fieldsValue, 0L);
            } else {
                String carIdString = getCarIdFromRedis(fieldsValue);
                carId = NumberUtils.toLong(carIdString, 0L);
            }
        }

        if (versionCheck.includeSingleDevice() && UserUtils.singleDevice(user)) {
            carId = user.getUserId();
        }
        return carId;
    }

    // 校验 carId 合法性
    private void validateCarId(Long carId) {
        if (Objects.isNull(carId) || carId <= 0L) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
    }

    // 处理有版本缓存的情况
    private void handleWithVersionCache(Long carId, String versionId, long requiredFunctionId, String nowTime, TokenUser user) {
        String customExpireTime = getCustomExpireTimeByCarId(carId);
        boolean life = CarUtils.isLife(customExpireTime, nowTime);
        if (life) {
            String versionKey = RedisUtil.getVersionKey(NumberUtils.toLong(versionId, 0L));
            Set<String> functionIdSet = getFunctionSetFromRedis(versionKey);
            if (CollectionUtils.isEmpty(functionIdSet) || !functionIdSet.contains(String.valueOf(requiredFunctionId))) {
                FunctionInformationCard informationCard = this.getCommonInformationCard(user.getEntId(), ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(), ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode());
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
        } else {
            FunctionInformationCard informationCard = this.getCommonInformationCard(user.getEntId(), ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(), ErrorTranslateCode.VERSION_CONTRL_EXPIRED_PC.getTransCode());
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }
    }

    // 处理无版本缓存的情况
    private void handleWithoutVersionCache(Long carId, String nowTime, TokenUser user) {
        FunctionCarDto carResDto = getCarById(carId);
        boolean life = CarUtils.isLife(carResDto.getCustomExpireTime(), nowTime);
        if (!life) {
            FunctionInformationCard informationCard = this.getCommonInformationCard(user.getEntId(), ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(), ErrorTranslateCode.VERSION_CONTRL_EXPIRED_PC.getTransCode());
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }
        long liveTime = DateTimeUtil.diffSeconds(carResDto.getServiceTimeOrigin(), nowTime);
        if (liveTime > 0) {
            this.setDeviceVersionCache(carId, carResDto.getVersionId().toString(), liveTime);
        }
    }

    protected abstract String getCustomExpireTimeByCarId(Long carId);

    protected abstract FunctionCarDto getCarById(Long carId);

    protected abstract boolean setDeviceVersionCache (Long carId, String versionId, long liveTime);

    protected abstract String getVersionId(Long carId);

    protected abstract Set<String> getFunctionSetFromRedis(String versionKey);

    protected abstract FunctionInformationCard getCommonInformationCard(Long entId, String transCode1, String transCode2);

    protected abstract String getCarIdFromRedis(String imei);

}
