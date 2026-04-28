package com.swd.ljdw.function.pack.enums;

import java.util.Objects;

/**
 * @author yanzu
 * @description 增值功能项枚举值
 * @create 2023-08-24 17:34
 **/
public enum AddedFunctionEnum {

    /**
     * 上传间隔
     */
    FUNC_LOCATION_DURATION(9L,"上传间隔"),
    /**
     * 轨迹查询时长
     */
    FUNC_TRACK_RANGE(14L,"轨迹查询时长"),
    /**
     * 防盗录音时长
     */
    FUNC_VOICE_BALANCE(20L,"防盗录音时长"),
    /**
     * 高清录音时长
     */
    FUNC_VOICE_HD_BALANCE(63L,"高清录音时长"),
    /**
     * 平台服务激活
     */
    FUNC_PACKAGE_ACTIVE(64L,"平台服务激活"),
    /**
     * 平台服务时长
     */
    FUNC_PACKAGE_ACTIVE_LONG(65L,"平台服务时长"),
    /**
     * 录音查询时长
     */
    FUNC_VOICE_VOICE_RANGE(70L,"录音查询时长"),
    ;

    /**
     * 功能id
     */
    private Long funcId;

    /**
     * 功能名称
     */
    private String name;

    public static String getFunctionName(Long funcId) {
        for (AddedFunctionEnum addedFunctionEnum : AddedFunctionEnum.values()) {
            if (Objects.equals(funcId, addedFunctionEnum.getFuncId())) {
                return addedFunctionEnum.getName();
            }
        }
        return null;
    }

    AddedFunctionEnum(Long funcId, String name) {
        this.funcId = funcId;
        this.name = name;
    }

    public Long getFuncId() {
        return funcId;
    }

    public void setFuncId(Long funcId) {
        this.funcId = funcId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
