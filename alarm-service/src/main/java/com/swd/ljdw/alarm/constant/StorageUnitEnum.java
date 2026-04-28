package com.swd.ljdw.alarm.constant;

/**
 * @author admin
 */

public enum StorageUnitEnum {
    /**
     * 主存储器1
     */
    LOCATION1(0,"主存储器1"),
    LOCATION2(1,"主存储器2"),
    LOCATION3(2,"主存储器3"),
    LOCATION4(3,"主存储器4"),
    LOCATION5(4,"主存储器5"),
    LOCATION6(5,"主存储器6"),
    LOCATION7(6,"主存储器7"),
    LOCATION8(7,"主存储器8"),
    LOCATION9(8,"主存储器9"),
    LOCATION10(9,"主存储器10"),
    LOCATION11(10,"主存储器11"),
    LOCATION12(11,"主存储器12"),
    LOCATION13(12,"灾备存储器1"),
    LOCATION14(13,"灾备存储器2"),
    LOCATION15(14,"灾备存储器3"),
    LOCATION16(15,"灾备存储器4");

    /**
     * 存储器位置id
     */
    private Integer locationId;
    /**
     * 存储器名称
     */
    private String locationName;

    StorageUnitEnum(Integer locationId, String locationName) {
        this.locationId = locationId;
        this.locationName = locationName;
    }

    public static String getLocationName(Integer locationId){
        for (StorageUnitEnum value : StorageUnitEnum.values()) {
            if(value.locationId.equals(locationId)){
                return value.locationName;
            }
        }
        return "";
    }
}
