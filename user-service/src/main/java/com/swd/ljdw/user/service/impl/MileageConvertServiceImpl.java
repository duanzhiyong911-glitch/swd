package com.swd.ljdw.user.service.impl;

import cn.hutool.core.util.NumberUtil;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.constant.Preference;
import com.swd.ljdw.commons.pojo.MileageConvertDTO;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import com.swd.ljdw.user.entity.pojo.Userperfence;
import com.swd.ljdw.user.service.MileageConvertService;
import com.swd.ljdw.user.service.UserPerfenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @author ZhangQin
 * @description 里程转换服务类
 * @date 2023/9/26
 */
@Service
public class MileageConvertServiceImpl implements MileageConvertService {

    @Autowired
    private UserPerfenceService userPerfenceService;


    @Override
    public String getMileagePerfence(Long userId, Integer fkIdType) {
        // 查询用户里程偏好设置
        Userperfence userperfence = userPerfenceService.queryByUserIdAndPerfenceId(userId, fkIdType, Preference.Mileage.ID);
        if (null == userperfence){
            userperfence = new Userperfence();
            // 没有值默认设置公里
            userperfence.setPerfenceString(Preference.Mileage.KM);
        }
        // 获取单位 0.公里 1.英里
        if (Preference.Mileage.KM.equals(userperfence.getPerfenceString())){
            return MileageConstant.KILOMETRE;
        }else {
            return MileageConstant.MILE;
        }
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
}
