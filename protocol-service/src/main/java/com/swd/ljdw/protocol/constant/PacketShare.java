package com.swd.ljdw.protocol.constant;

import io.netty.handler.logging.LoggingHandler;

import java.nio.charset.Charset;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class PacketShare {

	public static final int MAX_FRAME_LENGTH = 2048;

	public static final LoggingHandler LOGGING_HANDLER = new LoggingHandler();

	private static final String STR_GBK = "GBK";

	public static final Charset STRING_GBK = Charset.forName(STR_GBK);

	private static final String STR_UTF8 = "UTF-8";

	private static final String STR_ASCII = "ASCII";

	public static final Charset STRING_ASCII = Charset.forName(STR_ASCII);

	private static final String STR_GB2312 = "GB2312";

	public static final Charset STRING_GB2312 = Charset.forName(STR_GB2312);

	public static final Charset STRING_UTF8 = Charset.forName(STR_UTF8);

	public static final long ZERO_FLOW_ID = 0;

	public static final int FLOW_ID_256 = 256;

	private static final String STR_UNICODE ="UNICODE";

	public static final Charset STRING_UNICODE = Charset.forName(STR_UNICODE);

	//readerIdleTime, long writerIdleTime, long allIdleTime,分钟
	public static final long readerIdleTime = 40;

	public static final long writerIdleTime = 41;

	public static final long allIdleTime = 42;

	/** 东八区 */
	public static final ZoneOffset UTC8 = ZoneOffset.of("+8");

	/** 冒号 */
	public static final String COLON = ":";

	/** 逗号 */
	public static final String COMMA = ",";

	/** 竖线 */
	public static final String VERTICAL_BAR = "|";

	/** 等号 */
	public static final String EQUAL_SIGN = "=";

	/** 小数点 */
	public static final String DOT = ".";

	/** 分号 */
	public static final String SEMICOLON = ";";

	public static final int LON_LAT_SCALE = 6;

	public static final DateTimeFormatter FULL_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyMMddHHmmss");
	public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HHmmss");
}
