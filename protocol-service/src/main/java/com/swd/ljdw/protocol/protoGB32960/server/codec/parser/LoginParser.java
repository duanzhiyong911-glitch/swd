package com.swd.ljdw.protocol.protoGB32960.server.codec.parser;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.protoGB32960.entity.VehicleLoginMsg;
import com.swd.ljdw.protocol.util.BitOperator;

import java.nio.charset.StandardCharsets;

public class LoginParser extends MsgDecoderBase {

    /**
     * 数据采取时间索引
     */
    private static final int DATA_TIME_INDEX = 0;
    /**
     * 数据采取时间长度
     */
    private static final int DATA_TIME_LENGTH = 6;

    /**
     * 登录流水号索引
     */
    private static final int LOGIN_SEQUENCE_INDEX = DATA_TIME_INDEX + DATA_TIME_LENGTH;

    /**
     * 登录流水号长度
     */
    private static final int LOGIN_SEQUENCE_LENGTH = 2;
    /**
     * ICCID 索引
     */
    private static final int ICCID_INDEX = LOGIN_SEQUENCE_INDEX + LOGIN_SEQUENCE_LENGTH;
    /**
     * ICCID 长度
     */
    private static final int ICCID_LENGTH = 20;
    /**
     * 可充电储能子系统数索引
     */
    private static final int ENERGY_STORAGE_SUB_SYSTEM_COUNT_INDEX = ICCID_INDEX + ICCID_LENGTH;
    /**
     * 可充电储能子系统数长度
     */
    private static final int ENERGY_STORAGE_SUB_SYSTEM_COUNT_LENGTH = 1;
    /**
     * 可充电储能系统编码索引
     */
    private static final int ENERGY_STORAGE_SUB_SYSTEM_CODE_INDEX = ENERGY_STORAGE_SUB_SYSTEM_COUNT_INDEX + ENERGY_STORAGE_SUB_SYSTEM_COUNT_LENGTH;
    /**
     * 可充电储能系统编码长度
     */
    private static final int ENERGY_STORAGE_SUB_SYSTEM_CODE_LENGTH = 1;

    /**
     * 可充电储能系统编码索引
     */
    private static final int ENERGY_STORAGE_SYSTEM_CODE_INDEX = ENERGY_STORAGE_SUB_SYSTEM_CODE_INDEX + ENERGY_STORAGE_SUB_SYSTEM_CODE_LENGTH;


    public static VehicleLoginMsg parse(byte[] data, String imei) {
        return VehicleLoginMsg.builder()
                .imei(imei)
                .loginTime(parseTimeFromBytes(data, DATA_TIME_INDEX))
                .loginSequence(BitOperator.parseIntFromBytes(data, LOGIN_SEQUENCE_INDEX, LOGIN_SEQUENCE_LENGTH))
                .iccid(new String(BitOperator.getByteRange(data, ICCID_INDEX, ICCID_LENGTH), StandardCharsets.US_ASCII))
                .build();
    }

}
