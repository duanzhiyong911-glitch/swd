package com.swd.ljdw.protocol.protoGB32960.server.codec.parser;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.protoGB32960.entity.CustomCommandRespMsg;
import com.swd.ljdw.protocol.util.BitOperator;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * 自定义指令数据解析器
 *
 * @author ch
 * @since 2025/9/10
 */
public class CustomCommandRespDataParser extends MsgDecoderBase {
    /**
     * 信息体长度
     */
    public static final int INFO_BODY_LENGTH = 19;
    /**
     * 时间索引
     */
    private static final int TIME_INDEX = 0;
    /**
     * 时间长度
     */
    private static final int TIME_LENGTH = 6;
    /**
     * 流水号索引
     */
    private static final int FLOW_NUMBER_INDEX = TIME_INDEX + TIME_LENGTH;

    /**
     * 流水号长度
     */
    private static final int FLOW_NUMBER_LENGHT = 2;

    /**
     * 透传内容索引
     */
    private static final int TRANSPARENT_CONTENT_INDEX = FLOW_NUMBER_INDEX + FLOW_NUMBER_LENGHT;


    /**
     * 解析发动机数据
     *
     * @param data       数据字节数组
     * @return 发动机数据对象
     */
    public static CustomCommandRespMsg parse(byte[] data) {

        byte[] contentBytes = BitOperator.getByteRange(data, TRANSPARENT_CONTENT_INDEX, data.length - TRANSPARENT_CONTENT_INDEX);
        String transparentContent = new String(contentBytes, StandardCharsets.US_ASCII);

        return CustomCommandRespMsg.builder()
                .time(parseTimeFromBytes(data, TIME_INDEX))
                .sequenceNumber(BitOperator.parseIntFromBytes(data, FLOW_NUMBER_INDEX, FLOW_NUMBER_LENGHT))
                .transparentContent(transparentContent)
                .build();
    }
}
