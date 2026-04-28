package com.swd.ljdw.protocol.protoTK102.common;

import java.util.function.Supplier;

/**
 * @author LSY
 * @since 2021/11/16
 */
public class PackageConstant {
    public static final String START_SYMBOL = "(";
    public static final String END_SYMBOL = ")";
    public static final String HAND_SHAKE_OBJECT = "HSO";
    public static final int HEX_RADIX = 16;

    /** imei前缀 */
    public static final String IMEI_PREFIX = "8650";

    public static final Supplier<IndexOutOfBoundsException> DECODE_EXCEPTION = () -> new IndexOutOfBoundsException("协议解析异常");

    /** trackerId开始下标 */
    public static final int TRACKER_ID_START_INDEX = 2;
    /** trackerId长度 */
    public static final int TRACKER_ID_LENGTH = 11;
    /** trackerId结束下标 */
    public static final int TRACKER_ID_END_INDEX = TRACKER_ID_START_INDEX + TRACKER_ID_LENGTH;

    /** Login message */
    public static final String LOGIN_COMM = "BP05";
    /** Device login response message */
    public static final String LOGIN_RESP = "AP05";

    /** Handshake signal Message+ battery voltage */
    public static final String HANDSHAKE_COMM = "BP00";
    /** Answer handshake signal message */
    public static final String HANDSHAKE_RESP = "AP01";

    /** LBS, without response */
    public static final String LBS_COMM = "BZ00";
    /** Supplements LBS, without response */
    public static final String SUPLBS_COMM = "BZ01";

    /** Isochronous and continues feedback message, without response */
    public static final String GPS_COMM = "BR00";

    /** Compensation Data Return messages, without response */
    public static final String COMPENSATION_COMM = "BR01";

    /** Alarm message */
    public static final String ALARM_COMM = "BO01";
    /** Answer Alarm Message */
    public static final String ALARM_RESP= "AS01";

    /** Alarm for data offset and messages return, without response */
    public static final String ALARM_EX_COMM = "BO02";
}
