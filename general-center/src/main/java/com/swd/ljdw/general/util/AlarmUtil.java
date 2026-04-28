package com.swd.ljdw.general.util;


import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.general.constant.taobao.TaobaoEventTypeConstant;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * @Description 解析position.alarm
 * @Author ZCone
 * @Since 2022/5/25 16:29
 */
@Component
public class AlarmUtil {

    /**
     * key：alarmType
     * value:alarmValue
     */
    public static Map<Integer, String> parseAlarmData(String alarm) {
        if(StringUtil.isEmpty(alarm)){
            return null;
        }
        String[] alarmTypeTmp = alarm.split(":");
        Map<Integer,String> alarmMap = new HashMap<>(alarmTypeTmp.length);
        for (String tmp : alarmTypeTmp) {
            if(StringUtil.isEmpty(tmp)){
                continue;
            }
            String[] split = tmp.split(",");
            if(split.length == 1){
                alarmMap.put(Integer.valueOf(split[0]), "");
            }else {
                alarmMap.put(Integer.valueOf(split[0]), split[1]);
            }
        }
        return alarmMap;
    }

    public static String getEventType(String alarm) {
        Map<Integer, String> alarmTypes = parseAlarmData(alarm);
        if (alarmTypes == null) {
            return TaobaoEventTypeConstant.NONE;
        }
        Set<Integer> set = alarmTypes.keySet();
        for (Integer alarmType : set) {
            if (AlarmTypeConstant.fenceInMap.containsKey(alarmType)) {
                return TaobaoEventTypeConstant.IN_FENCE;
            } else if (AlarmTypeConstant.fenceOutMap.containsKey(alarmType)) {
                return TaobaoEventTypeConstant.OUT_FENCE;
            }
        }
        return TaobaoEventTypeConstant.NONE;
    }
}
