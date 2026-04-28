package com.swd.ljdw.api.pojo.multimedia;

import lombok.Data;

import java.io.Serializable;
import java.util.List;


@Data
public class RemoteVoiceMessageRelevancyDto implements Serializable {


    private String id;

    private Long fkId;

    private Integer fkIdType;

    private String imei;

    private List<String> imeiArray;

    private String createTime;
}
