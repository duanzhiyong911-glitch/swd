package com.swd.ljdw.function.pack.constant;

import com.swd.ljdw.function.pack.util.RedisUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * @author zcone
 */
public class BuriedPointTypeConstant {
    /** 活动点击 */
    public static final Integer ACTIVITY_POINT = 1;
    /** H5页面点击 */
    public static final Integer H5_POINT = 2;
    /** 首页-亲友守护点击 */
    public static final Integer HOME_PAGE_RELATIVE_PROTECTION_POINT = 3;
    /** 我的-亲友守护点击 */
    public static final Integer MYSELF_PAGE_RELATIVE_PROTECTION_POINT = 4;
    /** 邀请次数 */
    public static final Integer INVITATION_COUNT = 5;
    /** 邀请好友按钮点击 */
    public static final Integer INVITE_FRIEND_POINT = 6;
    /** 接受邀请次数 */
    public static final Integer ACCEPT_INVITATION_COUNT = 7;
    /** 老用户-购买次数 */
    public static final Integer OLD_CUSTOMER_PAY_COUNT = 8;
    /** 老用户-购买总额 */
    public static final Integer OLD_CUSTOMER_PAY_TOTAL_AMOUNT = 9;
    /** 受邀用户-购买次数 */
    public static final Integer INVITED_CUSTOMER_PAY_COUNT = 10;
    /** 受邀用户-购买总额 */
    public static final Integer INVITED_CUSTOMER_PAY_TOTAL_AMOUNT = 11;

    @Getter
    @AllArgsConstructor
    public enum BuriedPointEnum {
        ACTIVITY_POINT(BuriedPointTypeConstant.ACTIVITY_POINT, RedisUtil.getActivityPointKey(ActivityConstant.WARM_UP_ACTIVITY_ID)),
        H5_POINT(BuriedPointTypeConstant.H5_POINT, RedisUtil.getH5PointKey()),
        HOME_PAGE_RELATIVE_PROTECTION_POINT(BuriedPointTypeConstant.HOME_PAGE_RELATIVE_PROTECTION_POINT, RedisUtil.getHomePageRelativeProtectionPointKey()),
        MYSELF_PAGE_RELATIVE_PROTECTION_POINT(BuriedPointTypeConstant.MYSELF_PAGE_RELATIVE_PROTECTION_POINT, RedisUtil.getMyselfPageRelativeProtectionPointKey()),
        INVITATION_COUNT(BuriedPointTypeConstant.INVITATION_COUNT, RedisUtil.getInvitationCountKey()),
        INVITE_FRIEND_POINT(BuriedPointTypeConstant.INVITE_FRIEND_POINT, RedisUtil.getInviteFriendPointKey()),
        ACCEPT_INVITATION_COUNT(BuriedPointTypeConstant.ACCEPT_INVITATION_COUNT, RedisUtil.getAcceptInvitationCountKey()),
        OLD_CUSTOMER_PAY_COUNT(BuriedPointTypeConstant.OLD_CUSTOMER_PAY_COUNT, RedisUtil.getOldCustomerPayCountKey()),
        OLD_CUSTOMER_PAY_TOTAL_AMOUNT(BuriedPointTypeConstant.OLD_CUSTOMER_PAY_TOTAL_AMOUNT, RedisUtil.getOldCustomerPayTotalAmountKey()),
        INVITED_CUSTOMER_PAY_COUNT(BuriedPointTypeConstant.INVITED_CUSTOMER_PAY_COUNT, RedisUtil.getInvitedCustomerPayCountKey()),
        INVITED_CUSTOMER_PAY_TOTAL_AMOUNT(BuriedPointTypeConstant.INVITED_CUSTOMER_PAY_TOTAL_AMOUNT, RedisUtil.getInvitedCustomerPayTotalAmountKey()),
        ;

        /** 埋点类型 */
        private Integer buriedPointType;
        /** 对应redisKey */
        private String redisKey;

    }

    public static String getTypeRelateRedisKey(Integer buriedPointType) {
        String redisKey = "";
        for (BuriedPointEnum buriedPointEnum : BuriedPointEnum.values()) {
            if (Objects.equals(buriedPointType, buriedPointEnum.getBuriedPointType())) {
                redisKey = buriedPointEnum.getRedisKey();
            }
        }
        return redisKey;
    }


}
