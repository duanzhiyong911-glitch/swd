package com.swd.ljdw.device.util;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.pojo.CarStatus;

import java.util.HashMap;
import java.util.Map;

/**
 * 车辆状态解析工具类
 *
 * @author Leon
 * 2019年3月4日 下午7:29:05
 */
public class CarStatusUtil {

    public static final String lifeLongFreeTime = "2099-09-09 00:00:00";
    public static final String comparelifeLongFreeTime = "2099-01-01 00:00:00";

    /**
     * 获取指定名称扩展字段
     *
     * @param key
     * @param carStatus
     * @return
     */
    public static String getExt(String key, CarStatus carStatus) {
        String exData = carStatus.getExData();
        return parseExData(key, exData);
    }

    public static String parseExData(String key, String exData) {
        String value = null;
        if (exData != null && exData.length() > 0) {
            Map<String, String> kv = new HashMap<String, String>();

            String[] extArray = exData.split(";");
            if (extArray.length > 0) {
                for (String ext : extArray) {
                    String[] extKV = ext.split("=");
                    if (extKV.length == 2) {
                        kv.put(extKV[0], extKV[1]);
                    }
                }
            }

            value = kv.get(key);
        }

        return value;
    }

    /**
     * 是否包含状态
     *
     * @param code
     * @param carStatus
     * @return
     */
    public static Boolean getStatus(Integer code, CarStatus carStatus) {
        String statusString = carStatus.getStatus();
        if (statusString != null && statusString.length() > 0) {
            String[] statusArray = statusString.split(":");
            if (statusArray.length > 0) {
                Map<Integer, Integer> codeMap = new HashMap<Integer, Integer>();
                for (String status : statusArray) {
                    if (status.length() > 0) {
                        codeMap.put(Integer.parseInt(status), Integer.parseInt(status));
                    }
                }

                return codeMap.containsKey(code);
            }
        }

        return false;
    }

    /**
     * 设备是否欠费，可按较小时间处理，也可按平台到期处理，统一进行切换
     *
     * @param carDto
     * @return
     */
    public static int isExpired(CarDto carDto) {
        return isExpiredBySmallerTime(carDto);
    }

    private static int isExpiredBySmallerTime(CarDto carDto) {
        String smallerTime = getExpireTimeBySmallerTime(carDto);
        /** 平台日期超过7天更新为到期状态 */
        if (DateTimeUtil.diffDays(DateTimeUtil.getNowTime(), smallerTime) > PlatformConstant.EXPIRE_DELAY_DAYS) {
            //过期
            return 1;
        } else if (DateTimeUtil.diffDays(DateTimeUtil.getNowTime(), smallerTime) > 0 &&
                DateTimeUtil.diffDays(DateTimeUtil.getNowTime(), smallerTime) <= PlatformConstant.EXPIRE_DELAY_DAYS) {
            //缓冲期
            return 2;
        }
        return 0;
    }

    public static void setServiceState(CarDto carDto) {
        carDto.setServiceState(isExpired(carDto));
    }

    private static String getExpireTimeBySmallerTime(CarDto car) {
        if(car.getServiceTime()==null) {
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
        String serviceTime = car.getServiceTime();
        if(car.getCustomExpireTime()!=null) {
            serviceTime = car.getCustomExpireTime();
        }
        String smallerDate = serviceTime;
        Long interval = DateTimeUtil.diffDays(car.getServiceTime(), serviceTime);
        if (interval < 0) {
            smallerDate = car.getServiceTime();
        }
        return smallerDate;
    }
}
