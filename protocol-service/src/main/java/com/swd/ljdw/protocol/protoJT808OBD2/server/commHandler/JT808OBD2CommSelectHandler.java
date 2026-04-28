package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommSelectHandler;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.server.codec.*;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * @author LSY
 * @since 2022/8/16
 */
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class JT808OBD2CommSelectHandler extends AbstractCommSelectHandler {

    private static final int COMM_START_INDEX = 1;
    private static final Map<Integer, List<Class<? extends ChannelHandler>>> COMM_HANDLER_MAP = new HashMap<>();

    static {
        COMM_HANDLER_MAP.put(PackageConstant.REGISTER_COMM, Arrays.asList(RegistrationMsgDecoder.class, RegisterCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.AUTH_COMM, Arrays.asList(AuthenticateMsgDecoder.class, AuthenticateCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.LOG_OUT_COMM, Arrays.asList(SessionCheckHandler.class, LogOutMsgDecoder.class, LogOutCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.HEART_BEAT_COMM, Arrays.asList(SessionCheckHandler.class, HeartBeatMsgDecoder.class, HeartBeatCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.LOCATION_COMM, Arrays.asList(SessionCheckHandler.class, LocationMsgDecoder.class, LocationCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.GET_LOCATION_REPLY_COMM, Arrays.asList(SessionCheckHandler.class, GetLocationReplyMsgDecoder.class, GetLocationReplyCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.MULTI_LOCATION_COMM, Arrays.asList(SessionCheckHandler.class, MultiLocationMsgDecoder.class, MultiLocationCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.VER_REPORT_COMM, Arrays.asList(SessionCheckHandler.class, VerReportMsgDecoder.class, VerReportCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.DEVICE_REPLY_COMM, Arrays.asList(SessionCheckHandler.class, DeviceReplyMsgDecoder.class, DeviceReplyCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.UPLOAD_COMM, Arrays.asList(SessionCheckHandler.class, UploadMsgDecoder.class, UploadCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.CAPTURE_RESPONSE, Arrays.asList(SessionCheckHandler.class, CaptureResponseMsgDecoder.class, UploadCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.CAPTURE_RESPONSE_808, Arrays.asList(SessionCheckHandler.class, CaptureResponseMsgDecoder.class, UploadCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.UPLOAD_MULTIMEDIA_EVENT_INFORMATION, Arrays.asList(MultimediaMsgDecoder.class, MultimediaCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.UPLOAD_MULTIMEDIA_EVENT_INFORMATION_808, Arrays.asList(MultimediaMsgDecoder.class, MultimediaCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.UPLOAD_MULTIMEDIA_EVENT_INFORMATION_808_0800, Arrays.asList(SessionCheckHandler.class,CaptureReplyMsgDecoder.class, MultimediaCommReplyHandler.class));

        COMM_HANDLER_MAP.put(PackageConstant.VIDEO_LIST, Arrays.asList(VideoListMsgDecoder.class, VideoListCommHandler.class));

        COMM_HANDLER_MAP.put(PackageConstant.VIDEO_LIST_V6, Arrays.asList(VideoListMsgDecoder.class, VideoListCommHandler.class));

        COMM_HANDLER_MAP.put(PackageConstant.ATTACH_INFO_UPLOAD_COMM, Arrays.asList(AttachBatchMsgDecoder.class, AttachBatchCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.ATTACH_FILE_INFO_UPLOAD_COMM, Arrays.asList(AttachFileInfoMsgDecoder.class, AttachFileInfoCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.ATTACH_FILE_UPLOAD_FINISHED_COMM, Arrays.asList(AttachFileInfoMsgDecoder.class, AttachFileUploadFinishedCommHandler.class));

        COMM_HANDLER_MAP.put(PackageConstant.BSJ_PRIVATE_PROTOCOL_6006, Arrays.asList(SessionCheckHandler.class, SoftwareInfoMsgDecoder.class, DeviceReplyCommHandler.class));

        COMM_HANDLER_MAP.put(PackageConstant.MULTIMEDIA_UPLOAD_COMM, Arrays.asList(SessionCheckHandler.class, MultimediaUploadMsgDecoder.class, MultimediaUploadCommHandler.class));
        // 终端属性报文（上行）
        COMM_HANDLER_MAP.put(PackageConstant.TERMINAL_ATTRIBUTE_MESSAGE,Arrays.asList(SessionCheckHandler.class,TerminalAttributeMessageDecoder.class,TerminalAttributeMessageHandler.class));
        // 手动录音应答
        COMM_HANDLER_MAP.put(PackageConstant.CMD_VOICE_RESP,Arrays.asList(SessionCheckHandler.class,ManualRecordingResponseMsgDecoder.class,DeviceReplyCommHandler.class));
        // 手动录音数据
        COMM_HANDLER_MAP.put(PackageConstant.CMD_VOICE_DATA,Arrays.asList(SessionCheckHandler.class,ManualRecordingResponseDataDecoder.class,ManualRecordingResponseDataHandler.class));
        // 声控录音编号
        COMM_HANDLER_MAP.put(PackageConstant.VOICE_ACTIVATED_RECORDING_NUMBER,Arrays.asList(SessionCheckHandler.class, VoiceActivatedRecordingNumberDecoder.class, VoiceActivatedRecordingNumberHandler.class));
        // 声控录音数据（上行）
        COMM_HANDLER_MAP.put(PackageConstant.VOICE_ACTIVATED_RECORDING_DATA,Arrays.asList(SessionCheckHandler.class,VoiceActivatedRecordingDataDecoder.class,VoiceActivatedRecordingDataHandler.class));
        // Y402休眠电量更新
        COMM_HANDLER_MAP.put(PackageConstant.RESTING_CHARGE_UPDATE,Arrays.asList(SessionCheckHandler.class,RestingChargeDecoder.class,RestingChargeHandler.class));
        // 假关机心跳
        COMM_HANDLER_MAP.put(PackageConstant.FALSE_SHUTDOWN_MSG_ID_TERMINAL_HEART_BEAT, Arrays.asList(SessionCheckHandler.class,FalseShutdownDataDecoder.class));
        // 视频文件上传完成通知
        COMM_HANDLER_MAP.put(PackageConstant.FILE_UPLOAD_FINISHED_COMM, Arrays.asList(SessionCheckHandler.class, FtpUploadFinishedMsgDecoder.class, FtpUploadFinishedCommHandler.class));
       //驾驶员身份信息采集（只回复，不解析）
        COMM_HANDLER_MAP.put(PackageConstant.DRIVER_ID_COLLECTION_COMM, Arrays.asList(SessionCheckHandler.class, DriverIdCollectionMsgDecoder.class, DriverIdCollectionCommHandler.class));
        // 短信应答透传协议
        COMM_HANDLER_MAP.put(PackageConstant.SMS_REPLY_COMM, Arrays.asList(SessionCheckHandler.class, SmsReplyMsgDecoder.class, SmsReplyCommHandler.class));

    }

    @Override
    protected List<ChannelHandler> selectHandler(ChannelHandlerContext ctx, Object msg) {
        Integer commMsg = ((ByteBuf) msg).getUnsignedShort(COMM_START_INDEX);
        List<Class<? extends ChannelHandler>> classes = COMM_HANDLER_MAP.getOrDefault(commMsg, Collections.emptyList());
        LinkedList<ChannelHandler> handlerList = new LinkedList<>();
        for (Class<? extends ChannelHandler> clazz : classes) {
            // 由于添加到pipeline时是遍历添加到commSelectHandler后，所以需要倒序添加到列表
            handlerList.addFirst(applicationContext.getBean(clazz));
        }

        if (CollectionUtils.isEmpty(handlerList)) {
            handlerList.add(PASS_THROUGH_HANDLER);
        }
        return handlerList;
    }
}
