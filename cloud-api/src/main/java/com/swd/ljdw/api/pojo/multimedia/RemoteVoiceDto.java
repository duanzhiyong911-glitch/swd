package com.swd.ljdw.api.pojo.multimedia;

import lombok.Data;

import java.util.List;

@Data
public class RemoteVoiceDto {

    private String imei;

    private List<String> imeis;

}
