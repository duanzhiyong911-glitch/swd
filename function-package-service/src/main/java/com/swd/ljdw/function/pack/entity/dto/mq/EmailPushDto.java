package com.swd.ljdw.function.pack.entity.dto.mq;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@AllArgsConstructor
public class EmailPushDto {

    /** 邮件标题 */
    private String subject;
    /** 邮件内容 */
    private String context;
    /** 发送地址，支持多个，用","分割 */
    private String recipients;
    /** 邮件推送渠道 */
    private String channel;

}

