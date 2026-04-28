package com.swd.ljdw.protocol.pojo;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.util.Arrays;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月19日 下午2:31:48
*/
@Data
public class Multimedia {
	/**
	 * 指令流水号
	 */
	private String SerialNo;
	/** 设备imei **/
	private String imei;
	/** 多媒体Id >0 */
	private Integer multimediaId;
	/** 多媒体类型 0：图像；1：音频；2：视频；*/
	private Short multimediaType;
	/** 多媒体格式编码 0：JPEG；1：TIF；2：MP3；3：WAV；4：WMV；其他保留*/
	private Short multimediaFormatEncoding;
	/** 事件项编码 0：平台下发指令；1：定时动作；2：抢劫报警触发；3：碰撞侧翻报警触发；其他保留*/
	private Short eventEncoding;
	/** 通道ID 摄像头通道*/
	private Short channelId;
	/** 位置信息汇报 */
	private Position position;
	/** 多媒体数据包 */
	@JSONField(serialize = false)
	private byte[] multimediaContent;
	/** 多媒体数据包序号 */
	private Integer serialNum;
	/** 多媒体数据包总数 */
	private Integer totalPackage;
	/** 接收时间 */
	private String recTime;

	public enum MultimediaType {
		/** 图片 */
		PICTURE(0),
		/** 录音 */
		VOICE(1),
		/** 视频 */
		VIDEO(2);

		private final int value;

		MultimediaType(int value) {
			this.value = value;
		}

		public int getValue() {
			return value;
		}

		public static boolean matchByValue(int value, MultimediaType multimediaType) {
			return multimediaType.getValue() == value;
		}
	}

	public enum MultimediaFormatEncoding {
		/** jpeg */
		JPEG((short) 0, "jpeg"),
		/** tif */
		TIF((short) 1, "tif"),
		/** mp3 */
		MP3((short) 2, "mp3"),
		/** wav */
		WAV((short) 3, "wav"),
		/** wmv */
		WMV((short) 4, "wmv");

		private final short code;
		private final String ext;

		MultimediaFormatEncoding(short code, String ext) {
			this.code = code;
			this.ext = ext;
		}

		public short getCode() {
			return code;
		}

		public String getExt() {
			return ext;
		}

		public static String getExtByCode(short code) {
			for (MultimediaFormatEncoding encoding : MultimediaFormatEncoding.values()) {
				if (encoding.getCode() == code) {
					return encoding.getExt();
				}
			}
			return "";
		}
	}

	@Override
	public String toString() {
		return "Multimedia{" +
				"imei='" + imei + '\'' +
				", multimediaId=" + multimediaId +
				", multimediaType=" + multimediaType +
				", multimediaFormatEncoding=" + multimediaFormatEncoding +
				", eventEncoding=" + eventEncoding +
				", channelId=" + channelId +
				", position=" + position +
				", multimediaContent=" + Arrays.toString(multimediaContent) +
				'}';
	}
}
