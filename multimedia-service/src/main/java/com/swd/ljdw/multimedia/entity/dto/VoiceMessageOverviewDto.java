package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

import java.util.List;

/**
 * @Description 录音消息概览
 * @Author ZCone
 * @Since 2022/7/27 10:01
 */
@Data
public class VoiceMessageOverviewDto {
    private List<Long> carIds;
    private List<String> imeis;
}
