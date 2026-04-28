package com.swd.ljdw.commons.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author lrk
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailPushDto {

    /**
     * 邮件标题
     */
    private String subject;

    /**
     * 邮件内容
     */
    private String context;

    /**
     * 发送地址，支持多个，用","分割
     */
    private String recipients;

    /**
     * 邮件推送渠道
     */
    private String channel;

    /**
     * 邮件类型
     */
    private Integer messageType;

    /**
     * 其他参数
     */
    private Map<String, Object> extParam;

}
