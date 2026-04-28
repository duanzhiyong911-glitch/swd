package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.pojo.AttachBatchInfoMsg;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.AttachBatchMsg;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author LSY
 * @since 2022/11/9
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class AttachBatchCommHandler extends AbstractCommHandler<AttachBatchMsg> {
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private TerminalService terminalService;

    @Override
    protected Object process(ChannelHandlerContext ctx, AttachBatchMsg msg) throws Exception {
        try {
            log.info("附件信息消息={}", JSON.toJSONString(msg));
            String imei = msg.getImei();
            PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
            // 发送消息给consumer创建批次记录、创建文件记录
            List<AttachBatchMsg.AttachFileInfo> attachFileInfoList = msg.getAttachFileInfoList();
            List<AttachBatchInfoMsg.AttachFileInfo> attachFileInfos = new ArrayList<>(attachFileInfoList.size());
            for (AttachBatchMsg.AttachFileInfo info : attachFileInfoList) {
                AttachBatchInfoMsg.AttachFileInfo attachFileInfo = new AttachBatchInfoMsg.AttachFileInfo();
                attachFileInfo.setFileName(info.getFileName());
                attachFileInfo.setFileSize(info.getFileSize());
                attachFileInfos.add(attachFileInfo);
                terminalService.setImeiByFileName(info.getFileName(), imei);
            }
            AttachBatchInfoMsg attachBatchInfoMsg = new AttachBatchInfoMsg();
            attachBatchInfoMsg.setAttachBatchId(msg.getPlatformAlarmId());
            attachBatchInfoMsg.setAttachFileInfoList(attachFileInfos);
            attachBatchInfoMsg.setImei(imei);
            mqProducer.sendFileBatchMsg(attachBatchInfoMsg);
            return PacketUtil.getPlatformReplyCommBody(ctx, PackageConstant.PLATFORM_REPLY_COMM_SUCCESS);
        } finally {
            PlatformFlagContext.reset();
        }
    }
}
