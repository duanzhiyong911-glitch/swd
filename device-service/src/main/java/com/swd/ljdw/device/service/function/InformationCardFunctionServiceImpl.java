package com.swd.ljdw.device.service.function;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.base.core.constant.CommonHandler;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.service.CommonFunctionVersionChecker;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.function.FunctionCarDto;
import com.swd.ljdw.commons.pojo.function.FunctionInformationCard;
import com.swd.ljdw.commons.util.RedisUtil;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class InformationCardFunctionServiceImpl extends CommonFunctionVersionChecker {

    public InformationCardFunctionServiceImpl(){
        super();
        checkers.put(CommonHandler.INFORMATION_CARD, this);
    }

    @Autowired
    private RedisService redisService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private CarService carService;

    @Override
    protected String getVersionId(Long carId) {
        return redisService.get(RedisUtil.getDeviceVersionKey(carId));
    }

    @Override
    protected String getCarIdFromRedis(String imei) {
        return redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_ID);
    }

    @Override
    protected Set<String> getFunctionSetFromRedis(String versionKey) {
        return redisService.members(versionKey);
    }

    @Override
    protected FunctionInformationCard getCommonInformationCard(Long entId, String transCode1, String transCode2) {
        InformationCard informationCard = remoteEnterpriseService.getServiceInformation(entId, transCode1, transCode2).getData();
        return BeanUtil.copyProperties(informationCard, FunctionInformationCard.class);
    }

    @Override
    protected String getCustomExpireTimeByCarId(Long carId) {
        return carService.getCustomExpireTimeByCarId(carId);
    }

    @Override
    protected FunctionCarDto getCarById(Long carId) {
        CarDto carResDto = carService.getByCarId(carId);
        if (carResDto == null) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
        }
        return BeanUtil.copyProperties(carResDto, FunctionCarDto.class);
    }

    @Override
    protected boolean setDeviceVersionCache(Long carId, String versionId, long liveTime) {
       return redisService.setNx(RedisConstant.DEVICE_VERSION_KEY+carId, versionId, liveTime , TimeUnit.SECONDS);
    }


    //    @Override
//    public void check(JoinPoint joinPoint, TokenUser user, FunctionVersionCheck versionCheck, String uri) {
//        long requiredFunctionId = versionCheck.functionId();
//        Long carId = null;
//        ColumnKeyType columnKeyType = versionCheck.columnKeyType();
//        if (versionCheck.dependColumn()){
//            // 依赖于其他字段
//            String dependFieldsValue = AspectJoinPointUtils.getFieldsValue(joinPoint, versionCheck, versionCheck.dependColumnKey());
//            if (StringUtils.isNotBlank(dependFieldsValue) && !dependFieldsValue.equals(versionCheck.dependColumnValue())) {
//                return;
//            }
//            if (StringUtils.isNotBlank(dependFieldsValue) && dependFieldsValue.equals(versionCheck.dependColumnValue())){
//                String fieldsValue = AspectJoinPointUtils.getFieldsValue(joinPoint, versionCheck, versionCheck.columnKey());
//                carId  = NumberUtils.toLong(fieldsValue, 0L);
//            }
//        } else {
//            // 不依赖于其他字段做判断
//            String fieldsValue = AspectJoinPointUtils.getFieldsValue(joinPoint, versionCheck, versionCheck.columnKey());
//            if (ColumnKeyType.CARID.equals(columnKeyType)){
//                carId  = NumberUtils.toLong(fieldsValue, 0L);
//            } else {
//                String carIdString = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + fieldsValue, RedisConstant.REDIS_TER_ID);
//                carId = NumberUtils.toLong(carIdString, 0L);
//            }
//        }
//        if (versionCheck.includeSingleDevice() && UserUtils.singleDevice(user)){
//            carId = user.getUserId();
//        }
//        if (Objects.isNull(carId) || carId <= 0L){
//            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
//        }
//        // 根据carId获取版本，版本如果没有，则去查询是否已经过期的付费版本，有则过期提示，没有则不支持该功能
//        String versionId = redisService.get(RedisUtil.getDeviceVersionKey(carId));
//        String nowTime = DateTimeUtil.getNowTime();
//        if (StringUtils.isNotBlank(versionId)){
//            // 版本并未过期，查看用户到期时间是否过期
//            String customExpireTime = carService.getCustomExpireTimeByCarId(carId);
//            boolean isLife = StringUtils.isBlank(customExpireTime) || DateTimeUtil.compare_date(new SimpleDateFormat(DateTimeUtil.YMD_FORMAT), nowTime, customExpireTime);
//            if (isLife){
//                String versionKey = RedisUtil.getVersionKey(NumberUtils.toLong(versionId, 0L));
//                Set<String> functionIdSet = redisService.members(versionKey);
//                if (CollectionUtils.isEmpty(functionIdSet) || !functionIdSet.contains(String.valueOf(requiredFunctionId))){
//                    InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
//                            user.getEntId(),
//                            ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
//                            ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
//                    ).getData();
//                    throw new BaseException("10070", "40005", "版本管控", informationCard);
//                }
//            } else {
//                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
//                        user.getEntId(),
//                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
//                        ErrorTranslateCode.VERSION_CONTRL_EXPIRED_PC.getTransCode()
//                ).getData();
//                throw new BaseException("10070", "40005", "版本管控", informationCard);
//            }
//        } else {
//            CarDto carResDto = carService.getByCarId(carId);
//            if (Objects.isNull(carResDto)){
//                throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
//            }
//            boolean isLife = StringUtils.isBlank(carResDto.getCustomExpireTime()) || DateTimeUtil.compare_date(new SimpleDateFormat(DateTimeUtil.YMD_FORMAT), nowTime, carResDto.getCustomExpireTime());
//
//            if (!isLife){
//                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
//                        user.getEntId(),
//                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
//                        ErrorTranslateCode.VERSION_CONTRL_EXPIRED_PC.getTransCode()
//                ).getData();
//                throw new BaseException("10070", "40005", "版本管控", informationCard);
//            }
//            long liveTime = DateTimeUtil.diffSeconds(carResDto.getServiceTimeOrigin(), nowTime);
//            if (liveTime > 0){
//                redisService.setNx(RedisConstant.DEVICE_VERSION_KEY+carId, carResDto.getVersionId().toString(), liveTime , TimeUnit.SECONDS);
//            }
//        }
//    }
}
