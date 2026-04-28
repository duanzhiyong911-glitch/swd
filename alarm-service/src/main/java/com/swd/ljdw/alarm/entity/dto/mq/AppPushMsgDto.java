package com.swd.ljdw.alarm.entity.dto.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author LSY
 * @since 2023/10/31
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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
