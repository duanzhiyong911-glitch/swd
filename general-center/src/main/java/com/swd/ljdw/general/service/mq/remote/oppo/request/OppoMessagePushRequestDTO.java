package com.swd.ljdw.general.service.mq.remote.oppo.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OppoMessagePushRequestDTO extends BaseOppoRequestDTO {
    private String title;
    private String body;
}
