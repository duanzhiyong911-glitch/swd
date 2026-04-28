package com.swd.ljdw.alarm.util;

import com.swd.ljdw.alarm.constant.UserCarAlarmSwitchConstant;
import com.swd.ljdw.alarm.entity.po.UserCarAlarmSwitch;
import org.apache.commons.lang3.BooleanUtils;

import java.util.Objects;

/**
 * @author lrk
 * @date 2025/10/21
 */
public class UserCarAlarmSwitchUtils {

    /**
     * 获取告警通知的客户端类型
     * <p>
     * 只判断对应报警类型是否有开启
     */
    public static Integer getClientType(UserCarAlarmSwitch userCarAlarmSwitch) {
        Boolean pc = userCarAlarmSwitch.getIsPcOpen();
        Boolean app = userCarAlarmSwitch.getIsOpen();
        // 可能有null的情况，为null是用户还没设置过，视作true处理
        if (BooleanUtils.isFalse(pc) && BooleanUtils.isFalse(app)) {
            return null;
        }
        if (BooleanUtils.isNotFalse(pc) && BooleanUtils.isNotFalse(app)) {
            return UserCarAlarmSwitchConstant.BOTH_CLIENT_TYPE;
        }
        if (BooleanUtils.isNotFalse(pc) && BooleanUtils.isFalse(app)) {
            return UserCarAlarmSwitchConstant.PC_CLIENT_TYPE;
        }
        if (BooleanUtils.isFalse(pc) && BooleanUtils.isNotFalse(app)) {
            return UserCarAlarmSwitchConstant.APP_CLIENT_TYPE;
        }
        return null;
    }

    public static boolean isContainsApp(Integer clientTypeResult) {
        if (Objects.equals(UserCarAlarmSwitchConstant.BOTH_CLIENT_TYPE, clientTypeResult)) {
            return true;
        }
        return Objects.equals(UserCarAlarmSwitchConstant.APP_CLIENT_TYPE, clientTypeResult);
    }

}
