package com.swd.ljdw.api.pojo.multimedia;

import lombok.Data;

import java.util.List;

@Data
public class RemoteVoiceMessageReqDto {

    private List<Long> carIds;

    private Long carId;

}
