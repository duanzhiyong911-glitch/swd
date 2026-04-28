package com.swd.ljdw.general.service.mq.remote.vivo.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VivoMessagePushRequestDTO extends BaseVivoRequestDTO {
    private String title;
    private String body;
}
