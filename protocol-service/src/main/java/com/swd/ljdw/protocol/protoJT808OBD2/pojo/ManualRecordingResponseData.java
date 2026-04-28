package com.swd.ljdw.protocol.protoJT808OBD2.pojo;

import lombok.Data;

@Data
public class ManualRecordingResponseData {
    /**
     * 总分包个数 BYTE
     */
    private Integer packNum;
    /**
     * 包序号 BYTE
     */
    private Integer serialNumber;
    /**
     * SessionId BYTE[8] 对应的平台下发的 SessionId
     */
    private Long sessionId;
    /**
     * 录音时间 BCD[6] YY-MM-DD-hh-mm-ss(终端本地时间) 例 0x180226120030表示 18 年 2 月 26 日 12 点 00 分 30 秒
     */
    private String voiceTime;
    /**
     * 录音文件
     */
    private byte[] voiceContent;

    /** imei */
    private String imei;
}
