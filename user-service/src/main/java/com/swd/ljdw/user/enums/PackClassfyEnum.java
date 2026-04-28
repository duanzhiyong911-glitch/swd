package com.swd.ljdw.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 套餐一级分类，套餐一级分类，100：设备服务类、101：软件服务类、102：设备激活类
 *
 * @author icxx
 * @version 1.0
 * @since 2023 -12-26 09:52:35
 */
@AllArgsConstructor
@Getter
public enum PackClassfyEnum {
    /**
     * Device service pack classfy enum.
     */
    DEVICE_SERVICE(100, "设备服务类"),
    /**
     * Software service pack classfy enum.
     */
    SOFTWARE_SERVICE(101, "软件服务类"),
    /**
     * Device active pack classfy enum.
     */
    DEVICE_ACTIVE(102, "设备激活类"),

    OTHER(-99, "其他");

    /**
     * The Type.
     */
    private Integer type;

    /**
     * The Description.
     */
    private String name;


}
