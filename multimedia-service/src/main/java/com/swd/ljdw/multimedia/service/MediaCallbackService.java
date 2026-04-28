package com.swd.ljdw.multimedia.service;


import com.swd.ljdw.multimedia.entity.dto.req.MediaCallbackReqDto;
import com.swd.ljdw.multimedia.entity.dto.res.MediaBaseResDto;

/**
 * 调用流媒体服务器相关接口
 */
public interface MediaCallbackService {


    /**
     * 设备推流到服务器回调
     */
    MediaBaseResDto streamServerCallback(MediaCallbackReqDto mediaCallbackReqDto);

}
