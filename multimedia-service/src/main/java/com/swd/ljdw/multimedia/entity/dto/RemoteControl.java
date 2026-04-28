package com.swd.ljdw.multimedia.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 远程控制
 * @author Leon
 * 2017年9月27日 下午2:46:09
 */
@ApiModel("远程控制指令实体类")
@Data
public class RemoteControl {

	@ApiModelProperty(value = "归属id类型", example = "1")
	private Integer fkIdType;

	@ApiModelProperty(value = "归属id", example = "123456")
	private Long fkId;

	@ApiModelProperty(value = "用户类型", example = "1")
	private Integer userType;

	@ApiModelProperty(value = "用户id", example = "123456")
	private Long userId;

	@ApiModelProperty(value = "车辆id", example = "789")
	private Long carId;

	@ApiModelProperty(value = "IMEI号", example = "123456789012345")
	private String imei;

	@ApiModelProperty(value = "控制类型 (0查询指令；1设置指令；2控制指令；3录音, 4 :自定义, 5:抓拍, 6:音视频指令)", example = "2")
	private Integer controlType;

	@ApiModelProperty(value = "指令内容，例如：\"SOUND,30,2#\"，对应VoiceMessage中的msg字段", example = "SOUND,30,2#")
	private String paramName;

	@ApiModelProperty(value = "参数值", example = "30")
	private String paramValue;

	@ApiModelProperty(value = "以JsonString格式保存map")
	private String paramKv;

	@ApiModelProperty(value = "结果代码（-1：终端未回复）", example = "-1")
	private Integer resCode = -1;

	@ApiModelProperty(value = "指令流水号", example = "1234567890")
	private String serNO;

	@ApiModelProperty(value = "用户登录语言", example = "zh_CN")
	private String lang;

	@ApiModelProperty(value = "录音类型 0 手动录音， 1: 开启自动录音，  2： 关闭自动录音", example = "0")
	private Integer voiceType;

	@ApiModelProperty(value = "开始时间(用于发送获取视频列表指令)", example = "2022-05-01 00:00:00")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date startTime;

	@ApiModelProperty(value = "结束时间(用于发送获取视频列表指令)", example = "2022-05-02 00:00:00")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date endTime;

	@ApiModelProperty(value = "存储器类型 0：主存储器或灾备存储器 1：主存储器 2：灾备存储器", example = "0")
	private Short memorizerType;

	@ApiModelProperty(value = "回放方式 0:正常回放 1:快进回放 2:关键帧快退回放 3:关键帧播放 4:单帧上传", example = "0")
	private Short playBackWay;

	@ApiModelProperty(value = "快进或快退倍数", example = "2")
	private Short fastForwardOrRewindMultiplier;

	@ApiModelProperty(value = "对接RTVS视频服务的msgId", example = "123456")
	private String msgIdForRTVS;

	@ApiModelProperty(value = "对接RTVS视频服务的消息体数据")
	private String msgContentForRTVS;

	@ApiModelProperty(value = "是否需要补发指令")
	private Boolean reissueInstructions;

	@ApiModelProperty
	private Integer textType;

	/** 重试次数 */
	@ApiModelProperty(value = "指令重试次数")
	private Integer reTryCnt ;

}
