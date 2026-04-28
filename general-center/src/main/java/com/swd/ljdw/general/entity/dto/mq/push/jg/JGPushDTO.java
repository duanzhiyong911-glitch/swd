package com.swd.ljdw.general.entity.dto.mq.push.jg;

import com.swd.ljdw.general.entity.dto.mq.push.PushDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class JGPushDTO extends PushDTO {
    private Integer clientType;
    private String registrationId;
    private String notification_title;
    private String msg_title;
    private String msg_content;
    private String extrasparam;
    private Integer ring;
    private Boolean disturb;

    private Integer fkIdType;
    private Long fkId;

}
