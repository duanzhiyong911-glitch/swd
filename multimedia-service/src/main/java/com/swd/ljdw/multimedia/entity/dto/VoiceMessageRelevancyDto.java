package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;


@Data
public class VoiceMessageRelevancyDto implements Serializable {


    private String id;

    private Long fkId;

    private Integer fkIdType;

    private String imei;

    private List<String> imeiArray;

    private String createTime;
}
