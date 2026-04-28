package com.swd.ljdw.multimedia.entity.dto.res;

import lombok.Data;

/**
 * 调用流媒体服务器返回基类
 */
@Data
public class MediaBaseResDto {


    /**
     * 状态码
     */
    private Integer resCode;


    /**
     * 请求id
     */
    private String traceId;


}
