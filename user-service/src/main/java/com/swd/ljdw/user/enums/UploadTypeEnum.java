package com.swd.ljdw.user.enums;

import lombok.Getter;

/**
 * 上传类型枚举类
 *
 * @author 20438
 */
@Getter
public enum UploadTypeEnum {

    /**
     * SSL证书
     */
    SSL_CERT(1, "SSL_CERT", "SSL证书"),

    /**
     * SSL私钥
     */
    SSL_PRIVATE_KEY(2, "SSL_PRIVATE_KEY", "SSL私钥"),

    /**
     * PC端图片
     */
    PC_IMAGE(3, "PC_IMAGE", "PC端图片"),

    /**
     * APP端图片
     */
    APP_IMAGE(4, "APP_IMAGE", "APP端图片");

    private final Integer type;
    private final String name;
    private final String desc;

    UploadTypeEnum(Integer type, String name, String desc) {
        this.type = type;
        this.name = name;
        this.desc = desc;
    }

    /**
     * 根据type获取name
     *
     * @param type 类型编码
     * @return 对应的名字
     */
    public static String getNameFromType(Integer type) {
        for (UploadTypeEnum uploadType : values()) {
            if (uploadType.getType().equals(type)) {
                return uploadType.name;
            }
        }
        return null;
    }
}
