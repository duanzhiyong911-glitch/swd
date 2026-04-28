package com.swd.ljdw.general.service.mq.remote.common;

import lombok.Data;

import java.util.List;

/**
 * 公共响应传输DTO
 */
@Data
public class ResponseDTO {
    private boolean success;
    private String errMessage;
    /**
     * 原始响应数据
     */
    private String rawOutput;
    /**
     * 无效设备token
     */
    private List<String> invalidToken;
}
