package com.swd.ljdw.device.util;

import com.swd.ljdw.commons.constant.RedisConstant;

/**
 * redis操作工具类
 *
 * @author Leon
 * 2017年5月18日 下午5:26:23
 */
public class RedisUtil {

    /**
     * 获取一级哈希key
     *
     * @param imei
     * @return
     */
    public static String getTerHashId(String imei) {
        return String.format("%s.%s", RedisConstant.REDIS_TER_HASH_ID_HEAD, imei);
    }

    public static String getTerHashId(Integer typeId, Long Id) {
        return String.format("%s.%d#%d", RedisConstant.REDIS_TABLE_APPPUSH, typeId, Id);
    }

    public static String getUserCarAlarmHashId(Integer userType, Long userId) {
        return String.format("%s.%d#%d", RedisConstant.REDIS_TABLE_USERCARALARM_SWITCHS, userType, userId);
    }

    public static String getRollCallCommandHashId(String imei) {
        return String.format("%s.%s", RedisConstant.REDIS_ROLL_CALL_COMMAND_HASH_ID_HEAD, imei);
    }


    /**
     * 获取voice 的锁key
	 * @param imei
     * @author: saiuna
     * @Date: 2020/11/25  14:27
     */
	public static String getVoiceLockKey(String imei) {
		return String.format("%s.%s", RedisConstant.REDIS_VOICE_LOCK, imei);
	}

    /**
     * 对外api-redis哈希key
     * 格式：scene.imei.公司
     */
	public static String getApiHashId(String imei, String company) {
	    return String.format("%s.%s.%s", RedisConstant.SCENE, imei, company);
    }

    /**
     * 对外api-接口限频url哈希
     * 格式：scene.公司.url
     */
    public static String getSceneUrlKey(String company, String url) {
	    return String.format("%s.%s.%s", RedisConstant.SCENE, company, url);
    }

    /**
     * 对外api-接口限频key
     * 格式：ip#scene.公司.url
     */
    public static String getApiFrequencyKey(String ip, Integer sceneUrlHash) {
        return String.format("%s#%s", ip, sceneUrlHash);
    }

    /**
     * 车辆统计key
     * 格式：carStat.deptId
     */
    public static String getCarStatKey(Long entId) {
        return String.format("%s.%s", RedisConstant.CAR_STAT, entId);
    }

    /**
     * 车辆统计key
     * 格式：car.status.stat.entId
     */
    public static String getCarStatusStatHashKey(Long entId) {
        return String.format("%s.%s", RedisConstant.CAR_STATUS_STAT, entId);
    }


    /**
     * 获取短信验证码对应的手机号码
     * 格式：phone:[phone]
     */
    public static String getSmsCodeKey(String phone) {
	    return String.format("%s:%s", RedisConstant.PHONE, phone);
    }

    /**
     * 获取短信验证码
     * 格式：smsUuid:[phone]:[uuid]
     */
    public static String getSmsUuidKey(String uuid, String phone) {
        return String.format("%s:%s:%s", RedisConstant.SMS_UUID, phone, uuid);
    }

    /**
     * 获取短信验证码次数
     * 格式：smsSendCount:[yyyyMMdd]:[phone]
     */
    public static String getSmsCodeCountKey(String yearMonthDay, String phone) {
        return String.format("%s:%s:%s", RedisConstant.SMS_SEND_COUNT, yearMonthDay, phone);
    }

    /**
     * 绑定设备关联用户，用于告警开关和推送
     * 格式：toC:userCarBound:[carId]
     */
    public static String getUserBoundCarKey(Long carId) {
        return String.format("%s:%s", RedisConstant.USER_BOUND_CAR, carId);
    }

    /**
     * C端设备信息
     * 格式：client:[carId] [field] [value]
     */
    public static String getClientCarId(Long carId) {
        return String.format("%s:%s", RedisConstant.CLIENT_HASH_ID_HEAD, carId);
    }

    public static String getEmailCodeKey(String email) {
        return String.format("%s:%s", RedisConstant.EMAIL, email);
    }

    public static String getEmailUuidKey(String email, String uuid) {
        return String.format("%s:%s:%s", RedisConstant.EMAIL_UUID, email , uuid);
    }

    public static String getMachineTypeKey(int buzType) {
        return String.format("%s:%s", RedisConstant.REDIS_TABLE_MACHINETYPE, buzType);
    }
}
