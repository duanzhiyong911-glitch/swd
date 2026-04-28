package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.constant.LocationEumDef;
import com.swd.ljdw.alarm.service.Charging;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;

/**
 * @Description 充电工厂
 * @Author ZCone
 * @Since 2023/5/24 11:50
 */
@Component
public class ChargingFactory {

    @Autowired
    private ChargingStart chargingStart;

    @Autowired
    private ChargingEnd chargingEnd;

    private static final HashMap<String, Charging> CHARGING_MAP = new HashMap<>();

    @PostConstruct
    private void chargingMap() {
        CHARGING_MAP.put(LocationEumDef.EXT_CHARGING_STATUS_AC_CHARGING, chargingStart);
        CHARGING_MAP.put(LocationEumDef.EXT_CHARGING_STATUS_DC_CHARGING, chargingStart);

        CHARGING_MAP.put(LocationEumDef.EXT_CHARGING_STATUS_INVALID, chargingEnd);
        CHARGING_MAP.put(LocationEumDef.EXT_CHARGING_STATUS_INIT, chargingEnd);
        CHARGING_MAP.put(LocationEumDef.EXT_CHARGING_STATUS_NOT_CHARGING, chargingEnd);
        CHARGING_MAP.put(LocationEumDef.EXT_CHARGING_STATUS_CHARGE_COMPLETE, chargingEnd);
    }

    public static Charging chargingStatusHandle(String chargingStatus) {
        return CHARGING_MAP.get(chargingStatus);
    }

}
