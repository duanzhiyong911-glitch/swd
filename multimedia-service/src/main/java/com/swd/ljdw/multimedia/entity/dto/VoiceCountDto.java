package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

/**
 * @Description 录音数量
 * @Author ZCone
 * @Since 2022/7/27 10:01
 */
@Data
public class VoiceCountDto {
    private Long carId;
    private String imei;
    private Integer count;
}
