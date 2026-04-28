package com.swd.ljdw.protocol.pojo;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 网关控制
 * @author Leon
 * 2017年9月27日 下午7:55:59
 */
@Data
public class TerControl {
	/**IMEI*/
	private String imei;
	/**控制类型*/
	private Integer controlType;
	/**参数名称*/
	private String controlName;
	/**控制参数 格式："SOUND,0,0,0" 如视频则是："VIDEO,逻辑通道号,报警标志,音视频资源类型,码流类型,任务执行条件"*/
	private String controlParam;
	/**控制结果*/
	private Integer controlRet;
	/**返回结果*/
	private String controlRespData;
	/**下行的流水号*/
	private String dowmSer;
	
	/**
	 * 是否是web指令
	 */
	private Boolean webCmd;
	/** 开始时间 **/
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date startTime;
	/** 结束时间 **/
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date endTime;
	/** 存储器类型 0：主存储器或灾备存储器 1：主存储器 2：灾备存储器 **/
	private Short memorizerType;
	/** 回放方式 0:正常回放 1:快进回放 2:关键帧快退回放 3:关键帧播放 4:单帧上传**/
	private Short playBackWay;
	/** 快进或快退倍数 0:无效 1:1倍 2:2倍 3:4倍 4:8倍 5:16倍  **/
	private Short fastForwardOrRewindMultiplier;


	/**
	 * 对接RTVS视频服务的msgId
	 */
	private String msgIdForRTVS;


	/**
	 * 对接RTVS视频服务的消息体数据
	 */
	private String msgContentForRTVS;
	/** 补发指令 */
	private Boolean reissueInstructions;
	/** 补发次数 */
	private Integer reissueCnt;

	/** 重试次数 */
	private Integer reTryCnt = 3;

	private Integer textType;

}
