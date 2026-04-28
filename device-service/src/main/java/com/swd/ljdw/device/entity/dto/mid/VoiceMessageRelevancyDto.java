package com.swd.ljdw.device.entity.dto.mid;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/30 20:01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VoiceMessageRelevancyDto implements Serializable {

    private String id;

    private Long fkId;

    private Integer fkIdType;


    private String imei;

    private List<String> imeiArray;

    private String createTime;
}
