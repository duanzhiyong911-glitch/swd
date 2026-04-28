package com.swd.ljdw.device.util;

import cn.hutool.core.text.StrPool;
import com.swd.ljdw.device.entity.dto.mid.CarPathPlanAlarmDto;
import com.swd.ljdw.device.entity.pojo.vo.pathplan.CarPathPlanAlarmPopUpVo;
import com.swd.ljdw.device.enums.AlarmTypeEnum;
import com.swd.ljdw.device.feign.CarPathPlanAlarmSwitchService;
import lombok.Data;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.math.NumberUtils;
import org.apache.shiro.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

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
        String[] alarmTypeTmp = alarm.split(StrPool.COLON);
        Map<Integer,String> alarmMap = new HashMap<>(alarmTypeTmp.length);
        for (String tmp : alarmTypeTmp) {
            if(StringUtil.isEmpty(tmp)){
                continue;
            }
            String[] split = tmp.split(StrPool.COMMA);
            if(split.length == 1){
                alarmMap.put(Integer.valueOf(split[0]), StringUtils.EMPTY_STRING);
            }else {
                alarmMap.put(Integer.valueOf(split[0]), split[1]);
            }
        }
        return alarmMap;
    }

    public List<CarPathPlanAlarmPopUpVo> convertPathPlan(String alarm){
        List<CarPathPlanAlarmPopUpVo> result = new ArrayList<>();
        Map<Integer, String> alarmTypes = parse(alarm);
        if(MapUtils.isEmpty(alarmTypes)){
            return result;
        }
        List<Long> ids = alarmTypes.values().stream().map(type -> NumberUtils.toLong(type)).collect(Collectors.toList());
        //  添加批量接口
//        CarPathPlanAlarmDto result = carPathPlanAlarmSwitchService.query(Long.parseLong(alarmTypes.get(alarmType)));
        Map<Long, CarPathPlanAlarmDto> resultMap = carPathPlanAlarmSwitchService.queryByIds(ids);
        for (Integer alarmType : alarmTypes.keySet()) {
            if(!Objects.equals(alarmType, AlarmTypeEnum.PATH_PLANNING_DEVIATION_ALARM.getCode())
               && !Objects.equals(alarmType, AlarmTypeEnum.PATH_PLANNING_OVERSPEED_ALARM.getCode())){
                continue;
            }
            CarPathPlanAlarmDto query = resultMap.get(Long.parseLong(alarmTypes.get(alarmType)));
            if(query!=null){
                result.add(CarPathPlanAlarmPopUpVo.builder()
                        .alarmType(alarmType)
                        .pathPlanAlarmId(query.getId())
                        .pathPlanId(query.getPathPlanId())
                        .pathPlanName(query.getName()).build()
                );
            }
        }
        return result;
    }


    @Data
    public static class AlarmData{
        private Integer alarmType;
        private String alarmValue;
    }

}
