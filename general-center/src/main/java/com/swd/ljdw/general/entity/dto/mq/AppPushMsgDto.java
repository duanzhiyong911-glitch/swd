package com.swd.ljdw.general.entity.dto.mq;

import lombok.Data;

import java.util.Map;

/**
 * @author LSY
 * @since 2023/10/31
 */
@Data
public class AppPushMsgDto {
    private Integer clientType;
    private String registrationId;
    private String alertContent;
    private String msgTitle;
    private String msgContent;
    private String extrasParams;
    private Map<String, Object> extrasParamMap;
    private Integer ring;
    private Boolean disturb;
    private Integer pushType;
}
