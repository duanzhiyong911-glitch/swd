package com.swd.ljdw.location.entity.pojo.openApi;

import lombok.Data;

/**
 * @description: 台湾锐猛经销商 数据推送响应参数
 * @author: yanliang
 * @create: 2025-04-17 15:49
 **/

@Data
public class TwRmResponseVo {

	/**
	 * 上传结果
	 */
	 private String Result;

	/**
	 * 上传响应信息
	 */
	private String Message;

	/**
	 * 消息类型
	 */
	private String MessageType;

	/**
	 *
	 */
	 private int Total;

	/**
	 * 状态 1成功 0失败
	 */
	private int Status;

	/**
	 * 异常信息
	 */
	 private String Exception;

	/**
	 * 错误信息
	 */
	private String Errors;


	 private Object PagingInfo;

}
