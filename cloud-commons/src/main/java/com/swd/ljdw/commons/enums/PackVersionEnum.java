package com.swd.ljdw.commons.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 版本类型枚举
 */
@Getter
@AllArgsConstructor
public enum PackVersionEnum {

    STANDARD(1, "标准版"),
    BASIC(2, "基础版"),
    PROFESSIONAL(3, "专业版"),
    VIDEO(4, "视频Pro版");

    private final Integer id;
    private final String desc;

    /**
     * 通过id获取枚举实例
     */
    public static PackVersionEnum getById(Integer id) {
        for (PackVersionEnum value : values()) {
            if (value.getId().equals(id)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 通过id获取描述
     */
    public static String getDescById(Integer id) {
        PackVersionEnum en = getById(id);
        return en != null ? en.getDesc() : "未知版本";
    }

    /**
     * 通过描述获取ID
     * @param desc 版本描述
     * @return 对应的ID，未找到返回null
     */
    public static Integer getIdByDesc(String desc) {
        if (desc == null) {
            return null;
        }
        for (PackVersionEnum value : values()) {
            if (value.getDesc().equals(desc)) {
                return value.getId();
            }
        }
        return null;
    }

    /**
     * 通过描述获取枚举实例
     * @param desc 版本描述
     * @return 对应的枚举实例，未找到返回null
     */
    public static PackVersionEnum getByDesc(String desc) {
        if (desc == null) {
            return null;
        }
        for (PackVersionEnum value : values()) {
            if (value.getDesc().equals(desc)) {
                return value;
            }
        }
        return null;
    }
}