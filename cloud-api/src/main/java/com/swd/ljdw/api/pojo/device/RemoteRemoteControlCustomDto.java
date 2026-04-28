package com.swd.ljdw.api.pojo.device;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * @author zcone
 */
@Data
public class RemoteRemoteControlCustomDto {

    /**
     * 用户类型
     */
    @ApiModelProperty(value = "用户类型")
    private Integer userType;
    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    private Long userId;
    /**
     * 车辆id
     */
    @ApiModelProperty(value = "车辆id", required = true)
    private Long carId;
    /**
     * IMEI
     */
    @ApiModelProperty(value = "IMEI")
    private String imei;
    /**
     * 控制类型 (0查询指令；1设置指令；2控制指令；3录音, 4 :自定义)
     */
    @ApiModelProperty(value = "控制类型 (0查询指令；1设置指令；2控制指令；3录音, 4 :自定义, 5 :抓拍, 6:音视频)", required = true)
    private Integer controlType;
    /**
     * 参数名
     * 意指：指令内容，例如："SOUND,30,2#"，对应VoiceMessage中的msg字段
     */
    @ApiModelProperty(value = "参数名", required = true)
    private String paramName;
    /**
     * 参数值
     */
    @ApiModelProperty(value = "参数值")
    private String paramValue;
    //以JsonString格式保存map
    @ApiModelProperty(value = "以JsonString格式保存map")
    private String paramKv;
    /**
     * （-1：终端未回复）
     */
    @ApiModelProperty(value = "结果代码")
    private Integer resCode;
    /**
     * 指令流水号
     */
    @ApiModelProperty(value = "指令流水号")
    private String serNO;
    /**
     * 用户登录语言
     */
    @ApiModelProperty(value = "用户登录语言")
    private String lang;

    /**
     * 录音类型 0 手动录音， 1: 开启自动录音，  2： 关闭自动录音
     */
    @ApiModelProperty(value = "录音类型 0 手动录音， 1: 开启自动录音，  2： 关闭自动录音")
    private Integer voiceType;

    /**
     * 开始时间(用于发送获取视频列表指令)
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "开始时间(发送获取视频列表指令时必传) 格式：yyyy-MM-dd HH:mm:ss")
    private String startTime;

    /**
     * 结束时间(用于发送获取视频列表指令)
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "结束时间(发送获取视频列表指令时必传) 格式：yyyy-MM-dd HH:mm:ss")
    private String endTime;

    /**
     * 存储器类型 0：主存储器或灾备存储器 1：主存储器 2：灾备存储器
     **/
    @ApiModelProperty(value = "存储器类型 0：主存储器或灾备存储器 1：主存储器 2：灾备存储器")
    private Short memorizerType;
    /**
     * 回放方式 0:正常回放 1:快进回放 2:关键帧快退回放 3:关键帧播放 4:单帧上传
     **/
    @ApiModelProperty(value = "回放方式 0:正常回放 1:快进回放 2:关键帧快退回放 3:关键帧播放 4:单帧上传")
    private Short playBackWay;
    /**
     * 快进或快退倍数
     **/
    @ApiModelProperty(value = "快进或快退倍数")
    private Short fastForwardOrRewindMultiplier;

    /**
     * 对接RTVS视频服务的msgId
     */
    @ApiModelProperty(value = "对接RTVS视频服务的msgId")
    private String msgIdForRTVS;


    /**
     * 对接RTVS视频服务的消息体数据
     */
    @ApiModelProperty(value = "对接RTVS视频服务的消息体数据")
    private String msgContentForRTVS;

    @ApiModelProperty(value = "时区，单位：秒")
    private Integer timeZoneSecond;

    @ApiModelProperty(value = "指令是否重试 ")
    private Boolean reissueInstructions;

    /** 重试次数 */
    @ApiModelProperty(value = "指令重试次数")
    private Integer reTryCnt ;

    @ApiModelProperty(value = "密码")
    private String password;

}
