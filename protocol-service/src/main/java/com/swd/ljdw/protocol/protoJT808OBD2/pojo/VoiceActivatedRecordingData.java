package com.swd.ljdw.protocol.protoJT808OBD2.pojo;

import lombok.Data;

@Data
public class VoiceActivatedRecordingData {
    /**
     * 总分包个数 BYTE
     */
    private Integer packNum;
    /**
     * 包序号 BYTE
     */
    private Integer serialNumber;

    /**
     * 录音编号
     */
    private Integer recordingNumber;

    /**
     * 录音数据
     */
    private byte[] recordingData;

    private String imei;
}
