package com.swd.ljdw.protocol.constant;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MQConstant {
	public static final String DOT = ".";

	public static final Integer QUEUE_POSITION_MSGID = 100;
	public static final Integer QUEUE_BATCH_POSITION_MSGID = 101;
	public static final Integer QUEUE_MERGE_VOICE_ID = 200;
	public static final Integer QUEUE_VOICE_ID = 200;
	public static final Integer QUEUE_VOICE_CHUNK_ID = 201;
	public static final Integer QUEUE_VOICE_CHUNK_UPLOAD_FINISHED_ID = 202;
	public static final Integer QUEUE_MERGE_VOICE_EVENT_ID = 203;
	public static final Integer QUEUE_STATUS_ID = 300;
	public static final Integer QUEUE_CAR_INFO_ID = 301;
	public static final Integer QUEUE_P2_ID = 302;
	public static final Integer QUEUE_SCANNER_ID = 400;
	public static final Integer QUEUE_PICTURE_ID = 500;

	/** 远程控制回复 */
	public static final int MQ_MSG_ID_CONTROL_DOWN_RSP = -1001;
	/** 远程控制 */
	public static final int MQ_MSG_ID_CONTROL_TER = 1001;
	public static final int MQ_MSG_ID_DELAY_OFFLINE_TER = 1002;
	public static final int MQ_MSG_ID_GATEWAY_TRANSFER = 1003;
	public static final int MQ_MSG_ID_OFFLINE_CMD_TER = 1004;

	public static final Integer QUEUE_ACTIVE_MSGID = 2006;
	public static final Integer QUEUE_ONLINE_MSGID = 2007;
	public static final Integer QUEUE_OFFLINE_MSGID = 2008;

	public static final int MQ_MSG_ID_FILE_BATCH = 3001;
	public static final int MQ_MSG_ID_FILE_DATA = 3002;
	public static final int MQ_MSG_ID_FILE_UPLOAD_FINISHED = 3003;
	public static final int MQ_MSG_ID_FILE_CHUNK = 3004;
	public static final int MQ_MSG_ID_FILE_CHUNK_UPLOAD_FINISHED = 3005;
	public static final Integer MQ_MSG_ID_FILE_VIDEO_UPLOAD_FINISHED = 3006;
}
