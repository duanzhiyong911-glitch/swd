package com.swd.ljdw.general.entity.dto.mq.push;

import lombok.Data;

@Data
public class PushVO {
    /**
     * 推送失败：0 推送成功：1 设备token无效：2
     */
    private Integer res;

    /**
     * 推送失败原因
     */
    private String msg;
}
