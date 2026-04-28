package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.MileageConvertDTO;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;

import java.math.BigDecimal;

/**
 * @author ZhangQin
 * @description 里程转换服务类
 * @date 2023/9/26
 */

public interface MileageConvertService {

    /**
     * 获取里程偏好设置
     *
     * @param userId
     * @param fkIdType
     * @return
     */
    String getMileagePerfence(Long userId, Integer fkIdType);

    /**
     * 米转公里
     * @param mileage
     * @return
     */
    MileageConvertDTO m2Km(BigDecimal mileage);

    /**
     * 米转英里
     * @param mileage
     * @return
     */
    MileageConvertDTO m2Mi(BigDecimal mileage);


    /**
     * 公里转英里
     * @param mileage
     * @return
     */
    MileageConvertDTO km2Mi(BigDecimal mileage);

    /**
     * 公里/小时 km/h 转 英里/小时 mph
     * @param speed
     * @return
     */
    SpeedConvertDTO kmh2Mph(BigDecimal speed);
}
