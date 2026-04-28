package com.swd.ljdw.commons.util;

import cn.hutool.core.util.NumberUtil;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.pojo.MileageConvertDTO;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * @Description MileageUtil
 * @Author wangyi
 * @Date 2024-11-08
 */
public class MileageUtil {

    public static final BigDecimal KM_TO_MI_DIVIDE = new BigDecimal("1.609344");
    public static final BigDecimal M_TO_KM_DIVIDE = new BigDecimal("1000");
    public static final BigDecimal M_TO_MI_DIVIDE = KM_TO_MI_DIVIDE.multiply(M_TO_KM_DIVIDE);
    public static final Integer SCALE = 2;

    public static SpeedConvertDTO getSpeedByPerfence(String speed, String mileageUnit) {
        if (StringUtils.isBlank(speed) || StringUtils.isBlank(mileageUnit)) {
            return new SpeedConvertDTO(null, MileageConstant.KILOMETER_PER_HOUR);
        }
        BigDecimal speedDecimal = new BigDecimal(speed);
        SpeedConvertDTO speedConvertDTO = new SpeedConvertDTO(speedDecimal, MileageConstant.KILOMETER_PER_HOUR);
        
        if (!mileageUnit.equals(MileageConstant.PREFENCE_KM)) {
            BigDecimal calSpeed = NumberUtil.div(speedDecimal, 1.609344, 2);
            speedConvertDTO.setSpeed(calSpeed);
            speedConvertDTO.setUnit(MileageConstant.MILE_PER_HOUR);
            speedConvertDTO.setSpeedStr();
        }
        return speedConvertDTO;
    }
    
    public static MileageConvertDTO getMileageByPerfence(String mileage, String mileageUnit) {
        if (StringUtils.isBlank(mileage) || StringUtils.isBlank(mileageUnit)) {
            return new MileageConvertDTO(null, MileageConstant.KILOMETRE);
        }
        BigDecimal mileageDecimal = new BigDecimal(mileage);
        MileageConvertDTO mileageConvertDTO = new MileageConvertDTO(mileageDecimal, MileageConstant.KILOMETRE);
        
        if (!mileageUnit.equals(MileageConstant.PREFENCE_KM)) {
            BigDecimal calMileage = NumberUtil.div(mileageDecimal, 1.609344, 2, RoundingMode.HALF_UP);
            mileageConvertDTO.setUnit(MileageConstant.MILE);
            if (NumberUtil.equals(calMileage, MileageConstant.ZERO)){
                // 如果公里转英里结果是0.00，那就转成英尺ft
                calMileage = NumberUtil.mul(mileageDecimal, 3280.839D);
                mileageConvertDTO.setUnit(MileageConstant.FOOT);
            }
            mileageConvertDTO.setMileage(calMileage);
            mileageConvertDTO.setMileageStr();
        }
        return mileageConvertDTO;
    }

    public static BigDecimal m2km(BigDecimal meter) {
        return Objects.isNull(meter) ? null : meter.divide(M_TO_KM_DIVIDE, SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal m2mi(BigDecimal meter) {
        return Objects.isNull(meter) ? null : meter.divide(M_TO_MI_DIVIDE, SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal km2mi(BigDecimal mileage) {
        return Objects.isNull(mileage) ? null : mileage.divide(KM_TO_MI_DIVIDE, SCALE, RoundingMode.HALF_UP);
    }
}
