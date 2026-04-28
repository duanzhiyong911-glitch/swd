package com.swd.ljdw.commons.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum PushTopicEnum {
    /**
     *
     */
    LJDW_ANDROID(1,"com.seeworld.immediateposition","Android立即定位"), //国内国外
    LJDW_IOS(2, "com.seeworld.www", "ios立即定位"),
    ZAI_ZHE_ER(7, "com.seeworld.gps", "在这儿"), //安卓
    HERE(14, "com.seeworld.here", "here"), //安卓
//    HERE_P2(15, "net.petsafe.petsafetracker", "P2定制"),
//    ELITE_GPS(40, "com.holdcom.autoparts.elite", "EliteGPS"),
//    SYSTRACK(41, "com.srl.systracklite", "systrack"),
//    AUTOFAST(42, "com.mayol.autofast", "autofast"),
//    IMPERIAL_GPS(43, "com.gps.imperialtech", "ImperialGPS"),
//    JUSTRACK(44, "com.justrack.www", "justrack"),
//    PATHFINDER(45, "com.pathfinder.www", "pathfinder"),
//    NANO_GPS(46, "com.nanogpstech.www", "NanoGPS"),
//    ZAPHGPS(48, "com.zaph.alecta", "zaphgps"),
//    LETZTALK(49, "com.letztalkvideo.aial", "letztalk"),
//    UNEQUAL(50, "com.unequal.banoo", "unequal"),
//    GTOP(52, "com.gtop.cambodia", "gtop"),
//    ECOFLYGPS(53, "com.ecoflygps.www", "ecoflygps"),
//    AUTOFENIX(54, "com.aftrcker.www", "autofenix"),
//    EAGLEEYEGPS(55, "com.eagleeyegps.www", "eagleeyegps"),
//    UTRACK(56,"com.utrack.www","Utrack"),
//    COOLPET(57, "com.seeworld.coolpet", "coolpet"),
//    HRFS_DASHCAM(58, "com.hrfsdashcam.www", "HRFSDashcam"),
//    OVERLEAP(59, "com.overleap.trailx", "overleap"),
    ;


    private Integer clientTypeId;
    private String topic;
    private String desc;

    PushTopicEnum(Integer clientTypeId, String topic, String desc) {
        this.clientTypeId = clientTypeId;
        this.topic = topic;
        this.desc = desc;
    }

    /**
     * 是否安卓
     */
    public static boolean isAndroid(Integer clientTypeId) {
        return Objects.equals(LJDW_ANDROID.clientTypeId, clientTypeId) || Objects.equals(ZAI_ZHE_ER.clientTypeId, clientTypeId) || Objects.equals(HERE.clientTypeId, clientTypeId);
    }

    /**
     * 是否ios
     */
    public static boolean isIos(Integer clientTypeId) {
        return Objects.equals(LJDW_IOS.clientTypeId, clientTypeId);
    }

    /**
     * 是否立即定位
     */
    public static boolean isLJDW(Integer clientTypeId) {
        return Objects.equals(LJDW_ANDROID.clientTypeId, clientTypeId) || Objects.equals(LJDW_IOS.clientTypeId, clientTypeId);
    }
}
