package com.swd.ljdw.commons.util;

import com.swd.ljdw.commons.constant.RedisConstant;

/**
 * @author LSY
 * @since 2024/3/15
 */
public class RedisUtil {

    /** saas-版本绑定的功能集 */
    public static final String VERSION_FUNS_KEY = "saas_funcIds_versionId_";
    /** saas-设备绑定的版本 */
    public static final String DEVICE_VERSION_KEY = "saas_versionId_deviceId_";

    public static String getEntCarAlarmHashId(Long entId) {
        return String.format("%s.%d", RedisConstant.REDIS_TABLE_USERCARALARM_SWITCHS_SAAS, entId);
    }


    /**
     * 设备绑定的版本     saas_versionId_deviceId_设备id
     * @param deviceId
     * @return
     */
    public static String getDeviceVersionKey(Long deviceId) {
        return String.format("%s%s", RedisConstant.DEVICE_VERSION_KEY, deviceId);
    }

    /**
     * 版本绑定的功能集  saas_funcIds_versionId_版本id
     * @param versionId
     * @return
     */
    public static String getVersionKey(Long versionId) {
        return String.format("%s%s", RedisConstant.VERSION_FUNS_KEY, versionId);
    }

    public static String getUserPreference(Long fkId, Integer fkIdType) {
        return String.format("%s.%s.%s", RedisConstant.REDIS_USER_PREFERENCE, fkId, fkIdType);
    }

    /**
     * 获取一级哈希key
     *
     * @param imei
     * @return
     */
    public static String getTerHashId(String imei) {
        return String.format("%s.%s", RedisConstant.REDIS_TER_HASH_ID_HEAD, imei);
    }
}
