package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.AttachDataMsg;
import com.swd.ljdw.protocol.protoJT808OBD2.server.AttachDataAdapter;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;

import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author LSY
 * @since 2022/11/10
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class AttachDataCommHandler extends AbstractCommHandler<AttachDataMsg> {
    public static final String HANDLER_NAME = "attachDataCommHandler";

    private static final String REDIS_KEY_DELIMITER = ":";

    private static final Integer FILE_DATA_CACHE_SECONDS = 30;

    @Autowired
    private RedisService redisService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private TerminalService terminalService;

    private static final Integer FILE_SET_CACHE_SECONDS = RedisConstant.ATTACH_FILE_UPLOAD_FLAG_INVALID_CACHE_SECONDS;

    @Override
    protected Object process(ChannelHandlerContext ctx, AttachDataMsg msg) throws Exception {
        log.info("文件数据上传={}", JSON.toJSONString(msg));

        // TODO 确认数据是通过redis还是Mq发送
        // 文件数据存redis
        String fileName = msg.getFileName();
        Long offset = msg.getOffset();
        Long length = msg.getLength();
        // 文件名作为文件id  文件名格式：<文件类型>_<通道号>_<报警类型>_<序号>_<报警编号>.<后缀名>
        String fileId = fileName.substring(0,fileName.indexOf("."));
        String key = String.join(REDIS_KEY_DELIMITER, RedisConstant.ATTACH_FILE_DATA_KEY_PREFIX, fileId, Objects.toString(msg.getOffset()), Objects.toString(msg.getLength()));
        try {
            PlatformFlagContext.set(terminalService.getPlatformFlagByFileName(fileName));
            redisService.add(key, JSONObject.toJSONString(msg.getData()), FILE_DATA_CACHE_SECONDS);
            // 发送消息给consumer保存文件数据到临时文件
            msg.setData(null);
            mqProducer.sendFileDataMsg(msg);
            // 发送MQ成功记录文件分片范围
            String fileHashKey = RedisConstant.ATTACH_FILE_HASH_KEY_PREFIX + fileId;
            try {
                redisService.set(fileHashKey, Objects.toString(offset), Objects.toString(offset + length));
            } finally {
                redisService.expire(fileHashKey, FILE_SET_CACHE_SECONDS);
            }
        } finally {
            PlatformFlagContext.reset();
        }
        ctx.channel().attr(AttachDataAdapter.FINISHED_ATTR_KEY).set(Boolean.TRUE);
        return null;
    }
}
