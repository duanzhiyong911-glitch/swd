package com.swd.ljdw.multimedia.entity.dto.gateway;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 网关控制
 *
 * @author Leon
 * 2017年9月27日 下午7:55:59
 */
@Data
public class TerControl {
    /**
     * IMEI
     */
    private String imei;
    /**
     * 控制类型
     */
    private Integer controlType;
    /**
     * 参数名称
     */
    private String controlName;
    /**
     * 控制参数
     */
    private String controlParam;
    /**
     * 控制结果
     */
    private Integer controlRet;
    /**
     * 返回结果
     */
    private String controlRespData;
    /**
     * 开始时间
     **/
    private Date startTime;
    /**
     * 结束时间
     **/
    private Date endTime;

    /**
     * 存储器类型 0：主存储器或灾备存储器 1：主存储器 2：灾备存储器
     **/
    private Short memorizerType;
    /**
     * 回放方式 0:正常回放 1:快进回放 2:关键帧快退回放 3:关键帧播放 4:单帧上传
     **/
    private Short playBackWay;
    /**
     * 快进或快退倍数
     **/
    private Short fastForwardOrRewindMultiplier;

    /**
     * 对接RTVS视频服务的msgId
     */
    private String msgIdForRTVS;


    /**
     * 对接RTVS视频服务的消息体数据
     */
    private String msgContentForRTVS;

    @ApiModelProperty(value = "是否需要补发指令")
    private Boolean reissueInstructions;

    private Integer textType;

}
