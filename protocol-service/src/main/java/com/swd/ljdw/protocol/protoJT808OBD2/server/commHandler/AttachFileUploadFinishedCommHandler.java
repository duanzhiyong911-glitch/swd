package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.AttachFileUploadFinishedMsg;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.AttachFileInfoMsg;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.SupplementInfo;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * @author LSY
 * @since 2022/11/9
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class AttachFileUploadFinishedCommHandler extends AbstractCommHandler<AttachFileInfoMsg> {
    private static final byte SUCCESS = 0x00;
    private static final byte SUPPLEMENT = 0x01;

    private static final Integer START_RANGE = 0;

    @Autowired
    private RedisService redisService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private TerminalService terminalService;

    @Override
    protected Object process(ChannelHandlerContext ctx, AttachFileInfoMsg msg) throws Exception {
        log.info("文件上传完成信息={}", JSON.toJSONString(msg));
        try {
            String fileName = msg.getFileName();
            Long fileSize = msg.getFileSize();
            PlatformFlagContext.set(terminalService.getPlatformFlagByFileName(fileName));
            List<SupplementInfo> supplementInfoList = getSupplementList(fileName, fileSize);
            boolean success = CollectionUtils.isEmpty(supplementInfoList);
            if (success) {
                // 如不需要补传，发送消息给consumer更新文件记录
                String attachBatchId = fileName.substring(fileName.lastIndexOf("_") + 1, fileName.indexOf("."));
                AttachFileUploadFinishedMsg attachFileUploadFinishedMsg = new AttachFileUploadFinishedMsg();
                attachFileUploadFinishedMsg.setFileName(fileName);
                attachFileUploadFinishedMsg.setFileType(msg.getFileType());
                attachFileUploadFinishedMsg.setAttachBatchId(attachBatchId);
                mqProducer.sendFileUploadFinishedMsg(attachFileUploadFinishedMsg);
            }

            byte[] fileNameByteArr = fileName.getBytes(StandardCharsets.UTF_8);
            ByteBuf byteBuf = Unpooled.buffer()
                    .writeByte(fileNameByteArr.length)
                    .writeBytes(fileNameByteArr)
                    .writeByte(msg.getFileType())
                    .writeByte(success ? SUCCESS : SUPPLEMENT)
                    .writeByte(supplementInfoList.size());
            supplementInfoList.forEach(
                    supplementInfo ->
                            byteBuf.writeInt(Math.toIntExact(supplementInfo.getOffset()))
                                    .writeInt(Math.toIntExact(supplementInfo.getLength()))
            );
            Channel channel = ctx.channel();
            channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.ATTACH_FILE_UPLOAD_FINISHED_REPLY_COMM));
            channel.attr(PackageConstant.MSG_PROPERTIES_ATTR_KEY).set(Unpooled.copyShort(byteBuf.readableBytes()));
            return byteBuf;
        } finally {
            PlatformFlagContext.reset();
        }
    }

    private List<SupplementInfo> getSupplementList(String fileName, Long fileSize) {
        List<SupplementInfo> supplementInfoList = new ArrayList<>();
        TreeMap<Long, Long> rangeMap = getRangeMap(fileName);
        long currentEndRange = START_RANGE;
        for (Map.Entry<Long, Long> entry : rangeMap.entrySet()) {
            if (currentEndRange < entry.getKey()){
                SupplementInfo supplementInfo = new SupplementInfo();
                supplementInfo.setOffset(currentEndRange);
                supplementInfo.setLength(entry.getKey() - currentEndRange);
                supplementInfoList.add(supplementInfo);
            }
            currentEndRange = entry.getValue();
        }
        if (currentEndRange < fileSize) {
            SupplementInfo supplementInfo = new SupplementInfo();
            supplementInfo.setOffset(currentEndRange);
            supplementInfo.setLength(fileSize - currentEndRange);
            supplementInfoList.add(supplementInfo);
        }
        return supplementInfoList;
    }

    private TreeMap<Long, Long> getRangeMap(String fileName) {
        // 文件名作为文件id  文件名格式：<文件类型>_<通道号>_<报警类型>_<序号>_<报警编号>.<后缀名>
        String fileId = fileName.substring(0,fileName.indexOf("."));
        TreeMap<Long, Long> rangeMap = new TreeMap<>();
        Map<String, String> range = redisService.getAll(RedisConstant.ATTACH_FILE_HASH_KEY_PREFIX + fileId);
        if (!CollectionUtils.isEmpty(range)) {
            range.forEach((key, value) -> rangeMap.put(Long.valueOf(key), Long.valueOf(value)));
        }
        return rangeMap;
    }
}
