package com.swd.ljdw.function.pack.enums;

import java.util.HashMap;
import java.util.Objects;

/**
 * @ClassName CustomPackageTypeEnum
 * @Author wuyz
 * @Date 2023/4/20 10:22
 **/
public enum CustomPackageTypeEnum {
    /** 套餐类型枚举 */
    BASIC_SERVICE(1,"基础服务类","50074"),
    FREE_OF_CHARGE(2,"免费赠送类","50075"),
    PLATFORM_SERVICE(3,"平台服务类","50076"),
    DEVICE_ACTIVATION(4,"设备激活类","50077"),
    ANTI_THEFT_RECORDING(5,"防盗录音服务","50078"),
    HIGH_DEFINITION_RECORDING(6,"高清录音服务","50079"),
    TRAJECTORY_SERVICE(7,"轨迹服务","50080"),
    OTHER(8,"其他类","50081"),
    PHONE_POSITION(9,"手机定位服务类","50082"),
    DATA_RECOVERY(10, "数据恢复类","50083"),
    FREE_TRIAL(11, "免费试用类","50116"),
    ADD_FRIENDS_COUNT(12, "好友增加人数","50117"),
    VOICE_SEARCH(13, "录音查询类","50211"),
    ;

    private Integer code;

    private String packageType;

    private String transCode;

    public static HashMap<Integer,String> map = new HashMap();
    static {
        map.put(1,"基础服务类");
        map.put(2,"免费赠送类");
        map.put(3,"平台服务类");
        map.put(4,"设备激活类");
        map.put(5,"防盗录音服务");
        map.put(6,"高清录音服务");
        map.put(7,"轨迹服务");
        map.put(8,"其他类");
        map.put(9, "手机定位服务类");
        map.put(10,"数据恢复类");
        map.put(11,"免费试用类");
        map.put(12,"好友增加人数");
        map.put(13,"录音查询类");
    }

    CustomPackageTypeEnum(Integer code, String packageType, String transCode) {
        this.code = code;
        this.packageType = packageType;
        this.transCode = transCode;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getPackageType() {
        return packageType;
    }

    public void setPackageType(String packageType) {
        this.packageType = packageType;
    }

    public String getTransCode() {
        return transCode;
    }

    public void setTransCode(String transCode) {
        this.transCode = transCode;
    }

    public static String getTransCode(Integer code) {
        for (CustomPackageTypeEnum customPackageTypeEnum : CustomPackageTypeEnum.values()) {
            if (Objects.equals(code, customPackageTypeEnum.getCode())) {
                return customPackageTypeEnum.getTransCode();
            }
        }
        return null;
    }

}
