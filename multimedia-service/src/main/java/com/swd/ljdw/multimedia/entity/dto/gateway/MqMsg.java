package com.swd.ljdw.multimedia.entity.dto.gateway;

import lombok.Data;

/**
 * Mq消息
 *
 * @author Leon
 * 2017年9月27日 下午7:59:16
 */
@Data
public class MqMsg {
    /**
     * 消息id
     */
    private Integer MsgId;
    /**
     * 流水号
     */
    private String serNo;
    /**
     * 消息回复时exchange
     */
    private String backExChange;
    /**
     * 消息回复时路由key
     */
    private String backRouteKey;
    /**
     * 数据
     */
    private Object data;
    /**
     * 0：未发送 1：已失效 2：已下发 3：执行成功 4：执行失败 5：已发送无应答
     */
    private Integer state;
    /**
     * 下发时间戳
     */
    private Long sendTime = System.currentTimeMillis();

    public MqMsg() {
        super();
    }

    public MqMsg(Integer msgId, String serNo, String backExChange, String backRouteKey, Object data) {
        super();
        MsgId = msgId;
        this.serNo = serNo;
        this.backExChange = backExChange;
        this.backRouteKey = backRouteKey;
        this.data = data;
    }

    public MqMsg(Integer msgId, String serNo, String backExChange, String backRouteKey, Object data, Integer state) {
        super();
        MsgId = msgId;
        this.serNo = serNo;
        this.backExChange = backExChange;
        this.backRouteKey = backRouteKey;
        this.data = data;
        this.state = state;
    }
}
