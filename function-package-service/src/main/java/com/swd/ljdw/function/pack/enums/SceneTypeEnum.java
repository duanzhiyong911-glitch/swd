package com.swd.ljdw.function.pack.enums;

/**
 * @author Jaffer
 * 应用场景类型，
 */

public enum SceneTypeEnum {
    /**
     * 1：手机、2：人员、3：牛羊、4：车载无线(带录音)、5：车载有线带录音、6：车载有限无录音、7：宠物、8：车载无线无录音
     */
    UNKNOWN(0),
    PHONE(1),
    HUMAN(2),
    FLOCKS_AND_HERDS(3),
    IN_VEHICLE_WIRELESS(4),
    IN_VEHICLE_WIRED_WITH_VIDEO(5),
    IN_VEHICLE_WIRED(6),

    PET(7),

    IN_VEHICLE_WIRELESS_WITHOUT_VIDEO(8);

    private final Integer sceneType;
    SceneTypeEnum(Integer sceneType) {
        this.sceneType = sceneType;
    }

    public Integer getSceneType() {
        return sceneType;
    }
}
