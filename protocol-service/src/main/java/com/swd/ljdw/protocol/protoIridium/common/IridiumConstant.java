package com.swd.ljdw.protocol.protoIridium.common;

/**
 * @author ch
 */
public class IridiumConstant {

    /**
     * 协议id 索引
     */
    public static final int PROTOCOL_ID_INDEX = 0;
    /**
     * 协议id 长度
     */
    public static final int PROTOCOL_ID_LENGTH = 1;
    /**
     * MO 总长度索引
     */
    public static final int MO_TOTAL_LENGTH_INDEX = PROTOCOL_ID_INDEX + PROTOCOL_ID_LENGTH;
    /**
     * MO 总长度长度
     */
    public static final int MO_TOTAL_LENGTH_LENGTH = 2;

    /**
     * MO 头部IEI索引
     */
    public static final int MO_HEADER_IEI_INDEX = MO_TOTAL_LENGTH_INDEX + MO_TOTAL_LENGTH_LENGTH;
    /**
     * MO 头部IEI长度
     */
    public static final int MO_HEADER_IEI_LENGTH = 1;

    /**
     * MO 元素长度索引
     */
    public static final int MO_ELEMENT_LENGTH_INDEX = MO_HEADER_IEI_INDEX + MO_HEADER_IEI_LENGTH;
    /**
     * MO 元素长度索引
     */
    public static final int MO_ELEMENT_LENGTH_LENGTH = 2;

    /**
     * 呼叫数据记录索引
     */
    public static final int CALL_DATA_RECORD_INDEX = MO_ELEMENT_LENGTH_INDEX + MO_ELEMENT_LENGTH_LENGTH;

    /**
     * 呼叫数据记录长度
     */
    public static final int CALL_DATA_RECORD_LENGTH = 4;

    /**
     * 呼叫数据记录索引
     */
    public static final int IMEI_INDEX = CALL_DATA_RECORD_INDEX + CALL_DATA_RECORD_LENGTH;

    /**
     * 呼叫数据记录长度
     */
    public static final int IMEI_LENGTH = 15;

    /**
     * Session Status索引
     */
    public static final int Session_Status_INDEX = IMEI_INDEX + IMEI_LENGTH;

    /**
     * Session Status长度
     */
    public static final int Session_Status_LENGTH = 1;

    /**
     * MOMSN索引
     */
    public static final int MOMSN_INDEX = Session_Status_INDEX + Session_Status_LENGTH;

    /**
     * MOMSN长度
     */
    public static final int MOMSN_LENGTH = 2;

    /**
     * MOMSN索引
     */
    public static final int MOTMSN_INDEX = MOMSN_INDEX + MOMSN_LENGTH;

    /**
     * MOMSN长度
     */
    public static final int MTMSN_LENGTH = 2;

    /**
     * TIME_OF_SESSION_INDEX 索引
     */
    public static final int TIME_OF_SESSION_INDEX = MOTMSN_INDEX + MTMSN_LENGTH;

    /**
     * TIME_OF_SESSION_LENGTH 长度
     */
    public static final int TIME_OF_SESSION_LENGTH = 4;

    // ================lridium locate information===================

    /**
     * MO定位信息IEI索引
     */
    public static final int MO_LOCATION_INFORMATION_IEI_INDEX = TIME_OF_SESSION_INDEX + TIME_OF_SESSION_LENGTH;
    /**
     * MO定位信息IEI长度
     */
    public static final int MO_LOCATION_INFORMATION_IEI_LENGTH = 1;

    /**
     * MO定位信息元素长度索引
     */
    public static final int MO_LOCATION_INFORMATION_LENGTH_INDEX = MO_LOCATION_INFORMATION_IEI_INDEX
            + MO_LOCATION_INFORMATION_IEI_LENGTH;
    /**
     * MO定位信息元素长度长度
     */
    public static final int MO_LOCATION_INFORMATION_LENGTH_LENGTH = 2;

    /**
     * MO定位信息索引
     */
    public static final int MO_LOCATION_INFORMATION_DIR_INDEX = MO_LOCATION_INFORMATION_LENGTH_INDEX
            + MO_LOCATION_INFORMATION_LENGTH_LENGTH;
    /**
     * MO定位信息长度
     */
    public static final int MO_LOCATION_INFORMATION_DIR_LENGTH = 1;

    /* ----------------- MO 定位字段 (按协议顺序) ----------------- */
    /**
     * 纬度度数索引 (1 byte)
     */
    public static final int MO_LOCATION_LATITUDE_DEGREE_INDEX = MO_LOCATION_INFORMATION_DIR_INDEX
            + MO_LOCATION_INFORMATION_DIR_LENGTH;
    public static final int MO_LOCATION_LATITUDE_DEGREE_LENGTH = 1;

    /**
     * 纬度值索引 (2 bytes)
     */
    public static final int MO_LOCATION_LATITUDE_INDEX = MO_LOCATION_LATITUDE_DEGREE_INDEX
            + MO_LOCATION_LATITUDE_DEGREE_LENGTH;
    public static final int MO_LOCATION_LATITUDE_LENGTH = 2;

    /**
     * 经度度数索引 (1 byte)
     */
    public static final int MO_LOCATION_LONGITUDE_DEGREE_INDEX = MO_LOCATION_LATITUDE_INDEX
            + MO_LOCATION_LATITUDE_LENGTH;
    public static final int MO_LOCATION_LONGITUDE_DEGREE_LENGTH = 1;

    /**
     * 经度值索引 (2 bytes)
     */
    public static final int MO_LOCATION_LONGITUDE_INDEX = MO_LOCATION_LONGITUDE_DEGREE_INDEX
            + MO_LOCATION_LONGITUDE_DEGREE_LENGTH;
    public static final int MO_LOCATION_LONGITUDE_LENGTH = 2;

    /**
     * CEP Radius (定位精度) 索引 (4 bytes, unsigned integer)
     */
    public static final int MO_LOCATION_CEP_RADIUS_INDEX = MO_LOCATION_LONGITUDE_INDEX + MO_LOCATION_LONGITUDE_LENGTH;
    public static final int MO_LOCATION_CEP_RADIUS_LENGTH = 4;

    /* ----------------- MO Payload 字段 ----------------- */
    /**
     * MO Payload IEI 索引 (1 byte)
     */
    public static final int MO_PAYLOAD_IEI_INDEX = MO_LOCATION_CEP_RADIUS_INDEX + MO_LOCATION_CEP_RADIUS_LENGTH;
    public static final int MO_PAYLOAD_IEI_LENGTH = 1;

    /**
     * MO Payload 长度字段索引 (2 bytes)
     */
    public static final int MO_PAYLOAD_LENGTH_INDEX = MO_PAYLOAD_IEI_INDEX + MO_PAYLOAD_IEI_LENGTH;
    public static final int MO_PAYLOAD_LENGTH_FIELD_SIZE = 2;

    /**
     * MO Payload 起始索引
     */
    public static final int MO_PAYLOAD_INDEX = MO_PAYLOAD_LENGTH_INDEX + MO_PAYLOAD_LENGTH_FIELD_SIZE;
    /**
     * MO Payload 最大长度 (协议表中最大 1960)
     */
    public static final int MO_PAYLOAD_MAX_LENGTH = 1960;

}
