package com.swd.ljdw.commons.util;

import cn.hutool.core.util.NumberUtil;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.pojo.MileageConvertDTO;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author lrk
 * @date 2025/5/20
 */
public class MileageConvertUtils {

    public static String getSpeedUnit(String userMileageUnit) {
        // 默认速度为km/h
        String speedUnit = MileageConstant.KILOMETER_PER_HOUR;
        if (StringUtils.isBlank(userMileageUnit)) {
            return speedUnit;
        }
        // 如果里程是英里则设置速度为mph
        if (MileageConstant.MILE.equals(userMileageUnit)) {
            speedUnit = MileageConstant.MILE_PER_HOUR;
        }
        return speedUnit;
    }

    public static MileageConvertDTO m2KmOrMi(String userMileageUnit, BigDecimal mileage) {
        MileageConvertDTO mileageConvertDTO;
        // 用户里程单位设置是公里
        if (MileageConstant.KILOMETRE.equals(userMileageUnit)) {
            mileageConvertDTO = m2Km(mileage);
        } else {
            // 用户里程单位设置是英里
            mileageConvertDTO = m2Mi(mileage);
        }
        return mileageConvertDTO;
    }

    public static MileageConvertDTO m2FtByPerfence(String userMileageUnit, BigDecimal mileage) {
        MileageConvertDTO mileageConvertDTO = new MileageConvertDTO();
        // 将米转换为英尺并保留两位小数
        if (MileageConstant.MILE.equals(userMileageUnit)) {
            mileageConvertDTO.setMileage(mileage.multiply(BigDecimal.valueOf(3.2808399)).setScale(2, RoundingMode.HALF_UP));
            mileageConvertDTO.setUnit("ft");
        } else {
            mileageConvertDTO.setMileage(mileage.setScale(2, RoundingMode.HALF_UP));
            mileageConvertDTO.setUnit("m");
        }
        mileageConvertDTO.setMileageStr();
        return mileageConvertDTO;
    }

    public static MileageConvertDTO m2Km(BigDecimal mileage) {
        MileageConvertDTO mileageConvertDTO = new MileageConvertDTO();
        // 将米转换为公里并保留两位小数
        BigDecimal calMileage = NumberUtil.div(mileage, 1000, 2);
        mileageConvertDTO.setUnit(MileageConstant.KILOMETRE);
        if (NumberUtil.equals(calMileage, MileageConstant.ZERO)) {
            // 如果米转公里结果是0.00，那就保留米
            calMileage = mileage;
            mileageConvertDTO.setUnit(MileageConstant.METRE);
        }
        mileageConvertDTO.setMileage(calMileage);
        mileageConvertDTO.setMileageStr();
        return mileageConvertDTO;
    }

    public static MileageConvertDTO m2Mi(BigDecimal mileage) {
        MileageConvertDTO mileageConvertDTO = new MileageConvertDTO();
        // 用户里程单位设置是英里
        BigDecimal calMileage = NumberUtil.div(mileage, 1609.344, 2);
        mileageConvertDTO.setUnit(MileageConstant.MILE);
        if (NumberUtil.equals(calMileage, MileageConstant.ZERO)) {
            // 如果米转英里结果是0.00，那就转成英尺ft
            calMileage = NumberUtil.mul(mileage, 3.280839D);
            mileageConvertDTO.setUnit(MileageConstant.FOOT);
        }
        mileageConvertDTO.setMileage(calMileage);
        mileageConvertDTO.setMileageStr();
        return mileageConvertDTO;
    }

    public static MileageConvertDTO km2MiByPerfence(String userMileageUnit, BigDecimal mileage) {
        MileageConvertDTO mileageConvertDTO = new MileageConvertDTO();
        BigDecimal calMileage = mileage;
        mileageConvertDTO.setUnit(MileageConstant.KILOMETRE);
        // 用户里程单位设置是英里
        if (MileageConstant.MILE.equals(userMileageUnit)) {
            calMileage = NumberUtil.div(mileage, 1.609344, 2);
            mileageConvertDTO.setUnit(MileageConstant.MILE);
            if (NumberUtil.equals(calMileage, MileageConstant.ZERO)) {
                // 如果公里转英里结果是0.00，那就转成英尺ft
                calMileage = NumberUtil.mul(mileage, 3280.839D);
                mileageConvertDTO.setUnit(MileageConstant.FOOT);
            }
        }
        mileageConvertDTO.setMileage(calMileage);
        mileageConvertDTO.setMileageStr();
        return mileageConvertDTO;
    }

    public static MileageConvertDTO km2Mi(BigDecimal mileage) {
        MileageConvertDTO mileageConvertDTO = new MileageConvertDTO();
        BigDecimal calMileage = NumberUtil.div(mileage, 1.609344, 2);
        mileageConvertDTO.setUnit(MileageConstant.MILE);
        if (NumberUtil.equals(calMileage, MileageConstant.ZERO)) {
            // 如果公里转英里结果是0.00，那就转成英尺ft
            calMileage = NumberUtil.mul(mileage, 3280.839D);
            mileageConvertDTO.setUnit(MileageConstant.FOOT);
        }
        mileageConvertDTO.setMileage(calMileage);
        mileageConvertDTO.setMileageStr();
        return mileageConvertDTO;
    }

    public static SpeedConvertDTO kmh2Mph(BigDecimal speed) {
        SpeedConvertDTO speedConvertDTO = new SpeedConvertDTO();
        BigDecimal calSpeed = NumberUtil.div(speed, 1.609344, 2);
        speedConvertDTO.setSpeed(calSpeed);
        speedConvertDTO.setUnit(MileageConstant.MILE_PER_HOUR);
        speedConvertDTO.setSpeedStr();
        return speedConvertDTO;
    }

    public static MileageConvertDTO mi2km(BigDecimal mileage) {
        MileageConvertDTO mileageConvertDTO = new MileageConvertDTO();
        BigDecimal calMileage = NumberUtil.mul(mileage, 1.609344);
        mileageConvertDTO.setUnit(MileageConstant.KILOMETRE);
        mileageConvertDTO.setMileage(calMileage);
        mileageConvertDTO.setMileageStr();
        return mileageConvertDTO;
    }

}
