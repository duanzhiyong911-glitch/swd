package com.swd.ljdw.multimedia.entity.dto.req;

import com.swd.ljdw.multimedia.entity.dto.MediaCallBackDeviceListDto;
import lombok.Data;

import java.util.List;

@Data
public class MediaCallbackReqDto {


    /**
     * 区分每条请求
     */
    private String traceId;


    private List<MediaCallBackDeviceListDto> callbackData;


}
