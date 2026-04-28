package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.AttachBatchMsg;
import com.swd.ljdw.protocol.util.BCD8421Operater;
import com.swd.ljdw.protocol.util.HexStringUtils;
import com.swd.ljdw.protocol.util.NumberUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * @author LSY
 * @since 2022/11/9
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class AttachBatchMsgDecoder extends ByteToMessageDecoder {
    /** 终端 ID */
    private static final int TERMINAL_ID_INDEX = 0;
    private static final int TERMINAL_ID_LENGTH = 7;
    /** 报警标识号 */
    private static final int ALARM_IDENTITY_INDEX = TERMINAL_ID_INDEX + TERMINAL_ID_LENGTH;
    private static final int ALARM_IDENTITY_LENGTH = 16;
    /** 报警编号 */
    private static final int PLATFORM_ALARM_ID_INDEX = ALARM_IDENTITY_INDEX + ALARM_IDENTITY_LENGTH;
    private static final int PLATFORM_ALARM_ID_LENGTH = 32;
    /** 信息类型 */
    private static final int MSG_TYPE_INDEX = PLATFORM_ALARM_ID_INDEX + PLATFORM_ALARM_ID_LENGTH;
    private static final int MSG_TYPE_LENGTH = 1;
    /** 附件数量 */
    private static final int ATTACH_FILE_NUM_INDEX = MSG_TYPE_INDEX + MSG_TYPE_LENGTH;
    private static final int ATTACH_FILE_NUM_LENGTH = 1;
    /** 附件信息列表 */
    private static final int ATTACH_FILE_INFO_LIST_INDEX = ATTACH_FILE_NUM_INDEX + ATTACH_FILE_NUM_LENGTH;

    /** 文件大小字段长度 */
    private static final int FILE_SIZE_LENGTH = 4;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        byte[] imeiByteArr = ByteBufUtil.getBytes(in, PackageConstant.PHONE_NUM_INDEX, PackageConstant.PHONE_NUM_LENGTH);
        String phoneNum = NumberUtils.addZeroForNum(Long.valueOf(BCD8421Operater.bcdString(imeiByteArr)),12);
        String imei = PacketUtil.phoneToImei(phoneNum);
        log.info(">>>>>>>>>[附件信息上报],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        out.add(parse(ctx,in));
        in.skipBytes(in.readableBytes());
    }

    private AttachBatchMsg parse(ChannelHandlerContext ctx, ByteBuf in) {
        byte[] imeiByteArr = ByteBufUtil.getBytes(in, PackageConstant.PHONE_NUM_INDEX, PackageConstant.PHONE_NUM_LENGTH);
        String phoneNum = NumberUtils.addZeroForNum(Long.valueOf(BCD8421Operater.bcdString(imeiByteArr)),12);
        String imei = PacketUtil.phoneToImei(phoneNum);
        ByteBuf body = PacketUtil.getMsgBody(in);
        String terminalId = body.toString(TERMINAL_ID_INDEX, TERMINAL_ID_LENGTH, StandardCharsets.UTF_8);
        String alarmIdentity = ByteBufUtil.hexDump(body, ALARM_IDENTITY_INDEX, ALARM_IDENTITY_LENGTH);
        String platformAlarmId = body.toString(PLATFORM_ALARM_ID_INDEX, PLATFORM_ALARM_ID_LENGTH, StandardCharsets.UTF_8);
        short msgByte = body.getUnsignedByte(MSG_TYPE_INDEX);
        short attachFileNum = body.getUnsignedByte(ATTACH_FILE_NUM_INDEX);
        List<AttachBatchMsg.AttachFileInfo> attachFileInfoList = parseAttachFileInfoList(body, attachFileNum);

        AttachBatchMsg attachBatchMsg = new AttachBatchMsg();
        attachBatchMsg.setTerminalId(terminalId);
        attachBatchMsg.setAlarmIdentity(alarmIdentity);
        attachBatchMsg.setPlatformAlarmId(platformAlarmId);
        attachBatchMsg.setMsgByte(msgByte);
        attachBatchMsg.setAttachFileNum(attachFileNum);
        attachBatchMsg.setAttachFileInfoList(attachFileInfoList);
        attachBatchMsg.setImei(imei);
        return attachBatchMsg;
    }

    private List<AttachBatchMsg.AttachFileInfo> parseAttachFileInfoList(ByteBuf body, short attachFileNum) {
        List<AttachBatchMsg.AttachFileInfo> attachFileInfoList = new ArrayList<>(attachFileNum);
        int startIndex = ATTACH_FILE_INFO_LIST_INDEX;
        while (attachFileNum-- > 0 ) {
            short fileNameLength = body.getUnsignedByte(startIndex++);
            String fileName = body.toString(startIndex, fileNameLength, StandardCharsets.UTF_8);
            startIndex += fileNameLength;
            long fileSize = body.getUnsignedInt(startIndex);
            startIndex += FILE_SIZE_LENGTH;
            AttachBatchMsg.AttachFileInfo attachFileInfo = new AttachBatchMsg.AttachFileInfo();
            attachFileInfo.setFileName(fileName);
            attachFileInfo.setFileSize(fileSize);
            attachFileInfoList.add(attachFileInfo);
        }
        return attachFileInfoList;
    }
}
