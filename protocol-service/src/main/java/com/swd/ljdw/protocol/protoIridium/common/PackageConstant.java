package com.swd.ljdw.protocol.protoIridium.common;

import io.netty.util.AttributeKey;

/**
 * GB32960协议常量定义
 *
 * @author ch
 * @since 2025/9/10
 */
public class PackageConstant {

    /**
     * 报文上传指令
     **/
    public static final int MESSAGE_UPLOAD_COMMAND = 0x01;


    public static final String SATELLITE_MODULE_ID = "satelliteId";


    public static final String IMEI_KEY = "IMEI";
    public static final AttributeKey<String> IMEI_ATTR_KEY = AttributeKey.valueOf(IMEI_KEY);

}
