package com.swd.ljdw.general.service.impl;

import cn.hutool.core.util.NumberUtil;
import com.swd.ljdw.api.feign.user.RemoteUserPerfenceService;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserperfenceDto;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.pojo.MileageConvertDTO;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import com.swd.ljdw.general.service.MileageConvertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author ZhangQin
 * @description 里程转换服务类
 * @date 2023/9/26
 */
@Service
public class MileageConvertServiceImpl implements MileageConvertService {

    @Autowired
    private RemoteUserPerfenceService userPerfenceService;


    @Override
    public String getMileagePerfence(Long userId) {
        // 查询用户里程偏好设置
        RemoteUserperfenceDto userperfence = userPerfenceService.queryByUserIdAndPerfenceId(userId, MileageConstant.MILEAGE_PREFENCE_ID).getData();
        if (null == userperfence){
            userperfence = new RemoteUserperfenceDto();
            // 没有值默认设置公里
            userperfence.setPerfenceString(MileageConstant.PREFENCE_KM);
        }
        // 获取单位 0.公里 1.英里
        if (MileageConstant.PREFENCE_KM.equals(userperfence.getPerfenceString())){
            return MileageConstant.KILOMETRE;
        }else {
            return MileageConstant.MILE;
        }
    }

    @Override
    public String getSpeedUnit(Long userId) {
        // 默认速度为km/h
        String speedUnit = MileageConstant.KILOMETER_PER_HOUR;
        // 获取用户里程设置
        String mileagePerfence = getMileagePerfence(userId);
        if (null == mileagePerfence){
            return speedUnit;
        }
        // 如果里程是英里则设置速度为mph
        if (MileageConstant.MILE.equals(mileagePerfence)){
            speedUnit = MileageConstant.MILE_PER_HOUR;
        }
        return speedUnit;
    }

    @Override
    public MileageConvertDTO m2KmOrMi(Long userId, BigDecimal mileage) {
        // 获取用户设置里程单位
        String mileageUnit = getMileagePerfence(userId);
        MileageConvertDTO mileageConvertDTO;
        // 用户里程单位设置是公里
        if (MileageConstant.KILOMETRE.equals(mileageUnit)){
            mileageConvertDTO = m2Km(mileage);
        }else {
            // 用户里程单位设置是英里
            mileageConvertDTO = m2Mi(mileage);
        }
        return mileageConvertDTO;
    }
    
    @Override
    public MileageConvertDTO m2KmOrMi(String userPerfence, BigDecimal mileage) {
        MileageConvertDTO mileageConvertDTO;
        // 用户里程单位设置是公里
        if (MileageConstant.KILOMETRE.equals(userPerfence)){
            mileageConvertDTO = m2Km(mileage);
        }else {
            // 用户里程单位设置是英里
            mileageConvertDTO = m2Mi(mileage);
        }
        return mileageConvertDTO;
    }
    
    @Override
    public MileageConvertDTO m2FtByPerfence(String userPerfence, BigDecimal mileage) {
        MileageConvertDTO mileageConvertDTO = new MileageConvertDTO();
        // 将米转换为英尺并保留两位小数
        if (MileageConstant.MILE.equals(userPerfence)) {
            mileageConvertDTO.setMileage(mileage.multiply(BigDecimal.valueOf(3.2808399)).setScale(2, RoundingMode.HALF_UP));
            mileageConvertDTO.setUnit("ft");
        } else {
            mileageConvertDTO.setMileage(mileage.setScale(2, RoundingMode.HALF_UP));
            mileageConvertDTO.setUnit("m");
        }
        mileageConvertDTO.setMileageStr();
        return mileageConvertDTO;
    }
    
    @Override
    public MileageConvertDTO m2Km(BigDecimal mileage) {
        MileageConvertDTO mileageConvertDTO = new MileageConvertDTO();
        // 将米转换为公里并保留两位小数
        BigDecimal calMileage = NumberUtil.div(mileage, 1000, 2);
        mileageConvertDTO.setUnit(MileageConstant.KILOMETRE);
        if (NumberUtil.equals(calMileage, MileageConstant.ZERO)){
            // 如果米转公里结果是0.00，那就保留米
            calMileage = mileage;
            mileageConvertDTO.setUnit(MileageConstant.METRE);
        }
        mileageConvertDTO.setMileage(calMileage);
        mileageConvertDTO.setMileageStr();
        return mileageConvertDTO;
    }

    @Override
    public MileageConvertDTO m2Mi(BigDecimal mileage) {
        MileageConvertDTO mileageConvertDTO = new MileageConvertDTO();
        // 用户里程单位设置是英里
        BigDecimal calMileage = NumberUtil.div(mileage, 1609.344, 2);
        mileageConvertDTO.setUnit(MileageConstant.MILE);
        if (NumberUtil.equals(calMileage, MileageConstant.ZERO)){
            // 如果米转英里结果是0.00，那就转成英尺ft
            calMileage = NumberUtil.mul(mileage, 3.280839D);
            mileageConvertDTO.setUnit(MileageConstant.FOOT);
        }
        mileageConvertDTO.setMileage(calMileage);
        mileageConvertDTO.setMileageStr();
        return mileageConvertDTO;
    }

    @Override
    public MileageConvertDTO km2MiByPerfence(Long userId, BigDecimal mileage) {
        // 获取用户设置里程单位
        String mileageUnit = getMileagePerfence(userId);
        MileageConvertDTO mileageConvertDTO = new MileageConvertDTO();
        BigDecimal calMileage = mileage;
        mileageConvertDTO.setUnit(MileageConstant.KILOMETRE);
        // 用户里程单位设置是英里
        if (MileageConstant.MILE.equals(mileageUnit)){
            calMileage = NumberUtil.div(mileage, 1.609344, 2);
            mileageConvertDTO.setUnit(MileageConstant.MILE);
            if (NumberUtil.equals(calMileage, MileageConstant.ZERO)){
                // 如果公里转英里结果是0.00，那就转成英尺ft
                calMileage = NumberUtil.mul(mileage, 3280.839D);
                mileageConvertDTO.setUnit(MileageConstant.FOOT);
            }
        }
        mileageConvertDTO.setMileage(calMileage);
        mileageConvertDTO.setMileageStr();
        return mileageConvertDTO;
    }
    
    @Override
    public MileageConvertDTO km2MiByPerfence(String mileageUnit, BigDecimal mileage) {
        MileageConvertDTO mileageConvertDTO = new MileageConvertDTO();
        BigDecimal calMileage = mileage;
        mileageConvertDTO.setUnit(MileageConstant.KILOMETRE);
        // 用户里程单位设置是英里
        if (MileageConstant.MILE.equals(mileageUnit)){
            calMileage = NumberUtil.div(mileage, 1.609344, 2);
            mileageConvertDTO.setUnit(MileageConstant.MILE);
        }
        mileageConvertDTO.setMileage(calMileage);
        mileageConvertDTO.setMileageStr();
        return mileageConvertDTO;
    }

    @Override
    public MileageConvertDTO km2Mi(BigDecimal mileage) {
        MileageConvertDTO mileageConvertDTO = new MileageConvertDTO();
        BigDecimal calMileage = NumberUtil.div(mileage, 1.609344, 2);
        mileageConvertDTO.setUnit(MileageConstant.MILE);
        if (NumberUtil.equals(calMileage, MileageConstant.ZERO)){
            // 如果公里转英里结果是0.00，那就转成英尺ft
            calMileage = NumberUtil.mul(mileage, 3280.839D);
            mileageConvertDTO.setUnit(MileageConstant.FOOT);
        }
        mileageConvertDTO.setMileage(calMileage);
        mileageConvertDTO.setMileageStr();
        return mileageConvertDTO;
    }

    @Override
    public SpeedConvertDTO kmh2Mph(BigDecimal speed) {
        SpeedConvertDTO speedConvertDTO = new SpeedConvertDTO();
        BigDecimal calSpeed = NumberUtil.div(speed, 1.609344, 2);
        speedConvertDTO.setSpeed(calSpeed);
        speedConvertDTO.setUnit(MileageConstant.MILE_PER_HOUR);
        speedConvertDTO.setSpeedStr();
        return speedConvertDTO;
    }
    
    @Override
    public MileageConvertDTO mi2km(BigDecimal mileage){
        MileageConvertDTO mileageConvertDTO = new MileageConvertDTO();
        BigDecimal calMileage = NumberUtil.mul(mileage, 1.609344);
        mileageConvertDTO.setUnit(MileageConstant.KILOMETRE);
        mileageConvertDTO.setMileage(calMileage);
        mileageConvertDTO.setMileageStr();
        return mileageConvertDTO;
    }
}
