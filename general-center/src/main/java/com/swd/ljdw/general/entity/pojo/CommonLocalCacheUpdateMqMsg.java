package com.swd.ljdw.general.entity.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Mq消息
 * @author Leon
 * 2017年9月27日 下午7:59:16
 */
@Data
public class CommonLocalCacheUpdateMqMsg<T> {
	/**消息id*/
	private Integer msgId;
	/**流水号*/
	private String serNo;
	/**操作的表*/
	private OperateTable operateTable;
	/**操作类型*/
	private OperateEnum operateType;
	/**数据*/
	private T data;
	/** 下发时间戳 */
	private Long sendTime = System.currentTimeMillis();

	public CommonLocalCacheUpdateMqMsg() {
		super();
	}

	public CommonLocalCacheUpdateMqMsg(Integer msgId, String serNo, OperateEnum operateType, T data) {
		super();
		this.msgId = msgId;
		this.serNo = serNo;
		this.operateType = operateType;
		this.data = data;
	}

	public enum OperateEnum {
		//新增
		INSERT,
		// 修改
		UPDATE,
		// 删除
		DELETE
	}

	@AllArgsConstructor
	public enum OperateTable {
		//新增
		LANGUAGE_TRANS("tlanguagetrans"),
		// 修改
		MACHINE_TYPE("tmachinetype");

		private String tableName;
	}



	
}
