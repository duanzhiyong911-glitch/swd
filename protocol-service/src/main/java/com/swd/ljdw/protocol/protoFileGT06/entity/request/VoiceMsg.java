/**
 * 
 */
package com.swd.ljdw.protocol.protoFileGT06.entity.request;

import com.swd.ljdw.protocol.protoFileGT06.entity.PackageData;
import lombok.Data;

/**录音消息
 *  @author gsb
 *
 * @date 2020年3月18日  
 */
@Data
public class VoiceMsg {
	
	private String imei;
	/**录音id*/
	private int voiceSeqId;
	/**总包数*/
	private int packageCount;
	/**包长度*/
	private int pkgLength;
	/**录音内容*/
	private byte[] voiceContent;
	/**录音开始时间*/
	private String voiceStartTime;
	/**录音扩展信息*/
	private String voiceExtObj;

	private PackageData packageData;

	/**
	 * 文件类型，0是普通录音，1是高清录音
	 */
	private Integer voiceQuality;

}
