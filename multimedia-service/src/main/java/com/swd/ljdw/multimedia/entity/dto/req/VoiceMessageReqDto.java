package com.swd.ljdw.multimedia.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 *
 * @author: saiuna
 * @Date: 2020/11/23  15:09
 */
public class VoiceMessageReqDto extends UserReqDto {
    /**车辆编号*/
    @ApiModelProperty(value = "车辆编号", required = true)
    private Long carId;

    /**录音消息编号*/
    @ApiModelProperty(value = "录音消息编号列表")
    private List<Long> messageIds;

    /** 录音文件 集合 */
    @ApiModelProperty(value = "录音消息编号列表")
    private List<String> voiceIds;

    public Long getCarId() {
        return carId;
    }

    public void setCarId(Long carId) {
        this.carId = carId;
    }

    public List<Long> getMessageIds() {
        return messageIds;
    }

    public void setMessageIds(List<Long> messageIds) {
        this.messageIds = messageIds;
    }

    public List<String> getVoiceIds() {
        return voiceIds;
    }

    public void setVoiceIds(List<String> voiceIds) {
        this.voiceIds = voiceIds;
    }
}
