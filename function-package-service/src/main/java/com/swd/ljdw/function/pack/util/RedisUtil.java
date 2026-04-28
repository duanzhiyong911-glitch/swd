package com.swd.ljdw.function.pack.util;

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
     * 格式：carStat.userId
     */
    public static String getCarStatKey(Long userId) {
        return String.format("%s.%s", RedisConstant.CAR_STAT, userId);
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

    public static String getPackageGiftKey(Long entId) {
        return String.format("%s.%s", RedisConstant.SERVICEPROVIDER_GIFTPACKAGE, entId);
    }

    public static String getClientActivityKey(Long userId) {
        return String.format("%s.%s", RedisConstant.ACTIVITY, userId);
    }

    /**
     * C端统计次数-活动点击
     * 格式：client:statCount:activityPoint:[activityId]
     */
    public static String getActivityPointKey(Long activityId) {
        return String.format("%s:%s:%s", RedisConstant.CLIENT_STAT_COUNT, RedisConstant.ACTIVITY_POINT, activityId);
    }

    /**
     * C端统计次数-H5页面点击
     * 格式：client:statCount:H5Point
     */
    public static String getH5PointKey() {
        return String.format("%s:%s", RedisConstant.CLIENT_STAT_COUNT, RedisConstant.H5_POINT);
    }

    /**
     * C端统计次数-首页-亲友守护点击
     * 格式：client:statCount:homePageRelativeProtectionPoint
     */
    public static String getHomePageRelativeProtectionPointKey() {
        return String.format("%s:%s", RedisConstant.CLIENT_STAT_COUNT, RedisConstant.HOME_PAGE_RELATIVE_PROTECTION_POINT);
    }

    /**
     * C端统计次数-我的-亲友守护点击
     * 格式：client:statCount:myselfPageRelativeProtectionPoint
     */
    public static String getMyselfPageRelativeProtectionPointKey() {
        return String.format("%s:%s", RedisConstant.CLIENT_STAT_COUNT, RedisConstant.MYSELF_PAGE_RELATIVE_PROTECTION_POINT);
    }

    /**
     * C端统计次数-邀请次数
     * 格式：client:statCount:invitationCount
     */
    public static String getInvitationCountKey() {
        return String.format("%s:%s", RedisConstant.CLIENT_STAT_COUNT, RedisConstant.INVITATION_COUNT);
    }

    /**
     * C端统计次数-邀请好友按钮点击
     * 格式：client:statCount:inviteFriendPoint
     */
    public static String getInviteFriendPointKey() {
        return String.format("%s:%s", RedisConstant.CLIENT_STAT_COUNT, RedisConstant.INVITE_FRIEND_POINT);
    }

    /**
     * C端统计次数-接受邀请次数
     * 格式：client:statCount:acceptInvitationCount
     */
    public static String getAcceptInvitationCountKey() {
        return String.format("%s:%s", RedisConstant.CLIENT_STAT_COUNT, RedisConstant.ACCEPT_INVITATION_COUNT);
    }

    /**
     * C端统计次数-老用户-购买次数
     * 格式：client:statCount:oldCustomerPayCount
     */
    public static String getOldCustomerPayCountKey() {
        return String.format("%s:%s", RedisConstant.CLIENT_STAT_COUNT, RedisConstant.OLD_CUSTOMER_PAY_COUNT);
    }

    /**
     * C端统计次数-老用户-购买金额
     * 格式：client:statCount:oldCustomerPayTotalAmount
     */
    public static String getOldCustomerPayTotalAmountKey() {
        return String.format("%s:%s", RedisConstant.CLIENT_STAT_COUNT, RedisConstant.OLD_CUSTOMER_PAY_TOTAL_AMOUNT);
    }

    /**
     * C端统计次数-受邀用户-购买次数
     * 格式：client:statCount:invitedCustomerPayCount
     */
    public static String getInvitedCustomerPayCountKey() {
        return String.format("%s:%s", RedisConstant.CLIENT_STAT_COUNT, RedisConstant.INVITED_CUSTOMER_PAY_COUNT);
    }

    /**
     * C端统计次数-受邀用户-购买总额
     * 格式：client:statCount:invitedCustomerPayTotalAmount
     */
    public static String getInvitedCustomerPayTotalAmountKey() {
        return String.format("%s:%s", RedisConstant.CLIENT_STAT_COUNT, RedisConstant.INVITED_CUSTOMER_PAY_TOTAL_AMOUNT);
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
}
