package com.swd.ljdw.protocol.protoJT808OBD2.pojo;

import lombok.Data;

@Data
public class VideoOrderAck {


    /**
     * 返回值状态:0(初始)，1（成功）,2（设备不在线），3（失败），4（等待回应超时），5（等待回应中），6（作废）
     */
    private int Status = 0;

    /**
     * 录像列表
     */
    private JTVideoListInfo VideoList;

    /**
     * 错误消息
     */
    public String ErrMessage;

}
