package com.swd.ljdw.protocol.protoJT808OBD2.pojo;

import lombok.Data;

@Data
public class FtpUploadMsg {
    // imei
    private String imei;
    // 应答流水号
    private String answerNo;
    // 上传结果（0：成功，1：失败）
    private Integer result;
}
