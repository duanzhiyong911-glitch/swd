package com.swd.ljdw.device.entity.pojo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;


@Data
public class VoiceMessageRelevancy implements Serializable {


    private String id;

    private Long userId;


    private String imei;

    private List<String> imeiArray;

    private String createTime;
}
