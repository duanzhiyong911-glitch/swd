package com.swd.ljdw.general.service;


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
     * @param userId
     * @return
     */
    String getMileagePerfence(Long userId);

    /**
     * 根据用户里程设置获取速度单位，默认公里每小时km/h
     * @param userId
     * @return 公里每小时km/h 或 英里每小时mph
     */
    String getSpeedUnit(Long userId);

    /**
     * 米转公里or英里，如果结果为0.00会向下转成米or英尺
     * @param userId
     * @param mileage
     * @return
     */
    MileageConvertDTO m2KmOrMi(Long userId, BigDecimal mileage);
    
    MileageConvertDTO m2KmOrMi(String userPerfence, BigDecimal mileage);
    
    /**
     * 根据用户偏好设置，将米转成英尺
     * @param userPerfence
     * @param mileage
     * @return
     */
    MileageConvertDTO m2FtByPerfence(String userPerfence, BigDecimal mileage);
    
    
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
     * 公里转英里，如果用户偏好是公里则返回公里
     * @param userId
     * @param mileage
     * @return
     */
    MileageConvertDTO km2MiByPerfence(Long userId, BigDecimal mileage);
    
    MileageConvertDTO km2MiByPerfence(String mileageUnit, BigDecimal mileage);
    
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
    
    MileageConvertDTO mi2km(BigDecimal mileage);
}
