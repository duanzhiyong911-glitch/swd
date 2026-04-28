package com.swd.ljdw.alarm.util;

import com.swd.ljdw.alarm.entity.dto.res.CarPathPlanAlarmPopUpVo;
import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.alarm.service.CarPathPlanAlarmSwitchService;
import com.swd.ljdw.api.pojo.alarm.CarPathPlanAlarmVo;
import com.swd.ljdw.commons.constant.SeparatorConstant;
import com.swd.ljdw.commons.enums.AlarmTypeTranslate;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 解析position.alarm
 * */
@Component
public class AlarmUtil {

    @Autowired
    private CarPathPlanAlarmSwitchService carPathPlanAlarmSwitchService;

    /**
     * key：alarmType
     * value:alarmValue
     * */
    public static Map<Integer, String> parse(String alarm){
        if(StringUtil.isEmpty(alarm)){
            return null;
        }
        String[] alarmTypeTmp = alarm.split(SeparatorConstant.COLON);
        Map<Integer,String> alarmMap = new HashMap<>(alarmTypeTmp.length);
        for (String tmp : alarmTypeTmp) {
            if(StringUtil.isEmpty(tmp)){
                continue;
            }
            String[] split = tmp.split(SeparatorConstant.COMMA);
            if(split.length == 1){
                alarmMap.put(Integer.valueOf(split[0]), "");
            }else {
                alarmMap.put(Integer.valueOf(split[0]), split[1]);
            }
        }
        return alarmMap;
    }

    public List<CarPathPlanAlarmPopUpVo> convertPathPlan(String alarm){
        List<CarPathPlanAlarmPopUpVo> result = new ArrayList<>();

        Map<Integer, String> alarmTypes = parse(alarm);
        if(alarmTypes == null){
            return result;
        }

        for (Integer alarmType : alarmTypes.keySet()) {
            if(!Objects.equals(alarmType, AlarmTypeTranslate.PATH_PLANNING_DEVIATION_ALARM.getType())
               && !Objects.equals(alarmType, AlarmTypeTranslate.PATH_PLANNING_OVERSPEED_ALARM.getType())){
                continue;
            }

            CarPathPlanAlarmVo query = carPathPlanAlarmSwitchService.query(Long.parseLong(alarmTypes.get(alarmType)));
            if(query!=null){
                CarPathPlanAlarmPopUpVo carPathPlanAlarmPopUpVo = new CarPathPlanAlarmPopUpVo();
                carPathPlanAlarmPopUpVo.setAlarmType(alarmType);
                carPathPlanAlarmPopUpVo.setPathPlanAlarmId(query.getId());
                carPathPlanAlarmPopUpVo.setPathPlanId(query.getPathPlanId());
                carPathPlanAlarmPopUpVo.setPathPlanName(query.getName());
                result.add(carPathPlanAlarmPopUpVo);
            }
        }
        return result;
    }


    /**
     * 校准告警
     * @param list
     */
    public static void calibrationAlarmType(List<CarAlarm> list){
        if(list==null|| list.size()<=0){
            return;
        }
        for (CarAlarm carAlarm:list){
             Integer alarmType=carAlarm.getAlarmType();
             switch (alarmType){
                 case 8:
                     carAlarm.setAlarmType(AlarmTypeTranslate.LOW_BATTERY_ALARM.getType());
                     break;
                 case 11:
                     carAlarm.setAlarmType(AlarmTypeTranslate.DISASSEMBLE_ALARM.getType());
                     break;
                 case 13:
                     carAlarm.setAlarmType(AlarmTypeTranslate.DISASSEMBLE_ALARM.getType());
                     break;
                 case 17:
                     carAlarm.setAlarmType(AlarmTypeTranslate.GEO_FENCE_IN_ALARMNEW.getType());
                     break;
                 case 18:
                     carAlarm.setAlarmType(AlarmTypeTranslate.GEO_FENCE_IN_ALARMNEW.getType());
                     break;
                 case 22:
                     carAlarm.setAlarmType(AlarmTypeTranslate.GEO_FENCE_IN_ALARMNEW.getType());
                     break;
                 case 26:
                     carAlarm.setAlarmType(AlarmTypeTranslate.GEO_FENCE_IN_ALARMNEW.getType());
                     break;
                 case 6:
                     carAlarm.setAlarmType(AlarmTypeTranslate.GEO_FENCE_OUT_ALARMNEW.getType());
                     break;
                 case 19:
                     carAlarm.setAlarmType(AlarmTypeTranslate.GEO_FENCE_OUT_ALARMNEW.getType());
                     break;
                 case 23:
                     carAlarm.setAlarmType(AlarmTypeTranslate.GEO_FENCE_OUT_ALARMNEW.getType());
                     break;
                 case 27:
                     carAlarm.setAlarmType(AlarmTypeTranslate.GEO_FENCE_OUT_ALARMNEW.getType());
                     break;
             }
        }
    }

    @Data
    public static class AlarmData{
        private Integer alarmType;
        private String alarmValue;
    }

}
