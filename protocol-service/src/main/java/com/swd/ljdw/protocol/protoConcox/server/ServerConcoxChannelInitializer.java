package com.swd.ljdw.protocol.protoConcox.server;

import com.swd.ljdw.protocol.common.channelHandler.*;
import com.swd.ljdw.protocol.common.channelHandler.codec.AttrFieldAppendEncoder;
import com.swd.ljdw.protocol.common.channelHandler.codec.ByteBufFieldAppendEncoder;
import com.swd.ljdw.protocol.common.channelHandler.codec.CalFieldAppendEncoder;
import com.swd.ljdw.protocol.common.channelHandler.codec.SymbolBasedFrameDecoder;
import com.swd.ljdw.protocol.common.channelHandler.event.*;
import com.swd.ljdw.protocol.common.channelHandler.exception.ExceptionHandler;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoConcox.common.PackageConstant;
import com.swd.ljdw.protocol.protoConcox.service.codec.ConcoxDirectiveMsgEncoder;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import io.netty.util.ReferenceCountUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author LSY
 * @since 2022/1/10
 */
@Component
public class ServerConcoxChannelInitializer extends ChannelInitializer<SocketChannel> {
    @Autowired
    private SessionHandler sessionHandler;
    @Autowired
    private UpdateStatusHandler updateStatusHandler;
    @Autowired
    private LoginEventHandler loginEventHandler;
    @Autowired
    private PositionEventHandler positionEventHandler;
    @Autowired
    private StatusEventHandler statusEventHandler;
    @Autowired
    private CmdReplyEventHandler cmdReplyEventHandler;
    @Autowired
    private VoiceEventHandler voiceEventHandler;
    @Autowired
    private ExceptionHandler exceptionHandler;

    @Autowired
    private ConcoxCommSelectInitializer concoxCommSelectInitializer;
    @Autowired
    private ConcoxDirectiveMsgEncoder concoxDirectiveMsgEncoder;
    @Autowired
    private PlatformFlagHandler platformFlagHandler;

    @Override
    protected void initChannel(SocketChannel ch) throws Exception {
        ChannelPipeline pipeline = ch.pipeline();
        pipeline.addLast(platformFlagHandler);
        pipeline.addLast(new LoggingHandler());
        pipeline.addLast("idleStateHandler",
                new IdleStateHandler(PacketShare.readerIdleTime, PacketShare.writerIdleTime, PacketShare.allIdleTime, TimeUnit.MINUTES));
        // 会话管理处理器
        pipeline.addLast(sessionHandler);

        // 分包粘包处理器
        pipeline.addLast(new SymbolBasedFrameDecoder.Builder()
                .setStartSymbols(PackageConstant.START_SYMBOLS)
                .setEndSymbols(PackageConstant.END_SYMBOLS)
                .build());

        // CRC16验证码校验处理器
        pipeline.addLast(new CRC16CheckerHandler(PackageConstant.CRC_FIELD_START_INDEX,PackageConstant.CRC_START_INDEX,PackageConstant.CRC_END_INDEX));

        // 属性保存处理器
        pipeline.addLast(new ByteBufAttrHandler(PackageConstant.START_CODE_START_INDEX, PackageConstant.START_CODE_END_INDEX, PackageConstant.START_CODE_ATTR_KEY),
                new AttrHandler<>(PackageConstant.START_CODE_START_INDEX, PackageConstant.START_CODE_END_INDEX, PackageConstant.IS_START_BY_7878_ATTR_KEY,
                        (startCode) -> Objects.equals(ByteBufUtil.hexDump(startCode), PackageConstant.START_SYMBOL_7878_HEXDUMP)),
                new ByteBufAttrHandler(PackageConstant.SN_START_INDEX, PackageConstant.SN_END_INDEX, PackageConstant.SN_ATTR_KEY));

        // 状态更新处理器
        pipeline.addLast(updateStatusHandler);

        // 出站消息编码
        pipeline.addLast(new ByteBufFieldAppendEncoder(false, PackageConstant.END_SYMBOL_BYTE_BUF),
                new AttrFieldAppendEncoder<>(PackageConstant.START_CODE_ATTR_KEY, ReferenceCountUtil::retain),
                new CalFieldAppendEncoder(false, CalFieldAppendEncoder.CAL_CRC_FIELD),
                new CalFieldAppendEncoder((byteBuf) -> Unpooled.copyShort(byteBuf.readableBytes() + CRC16CheckerHandler.CRC_LENGTH)) {
                    private static final int SKIP_LENGTH = 1;
                    /**
                     * 特殊处理不同开始标识，长度字段长度不同的情况
                     * @param ctx 上下文
                     * @param msg 出站消息
                     * @return 处理后的出站消息
                     */
                    @Override
                    protected ByteBuf getField(ChannelHandlerContext ctx, ByteBuf msg) {
                        ByteBuf fieldByteBuf = super.getField(ctx, msg);
                        boolean isStartBy7878 = ctx.channel().attr(PackageConstant.IS_START_BY_7878_ATTR_KEY).get();
                        if (isStartBy7878) {
                            fieldByteBuf.skipBytes(SKIP_LENGTH);
                        }
                        return fieldByteBuf;
                    }
                },
                new AttrFieldAppendEncoder<>(PackageConstant.COMM_ATTR_KEY, ReferenceCountUtil::retain),
                new AttrFieldAppendEncoder<>(false,PackageConstant.SN_ATTR_KEY, ReferenceCountUtil::retain));

        // 命令处理选择器
        pipeline.addLast(concoxCommSelectInitializer);

        pipeline.addLast(concoxDirectiveMsgEncoder);

        // 事件处理
        pipeline.addLast(loginEventHandler,
                positionEventHandler,
                statusEventHandler,
                cmdReplyEventHandler,
                voiceEventHandler);

        // 异常处理
        pipeline.addLast(exceptionHandler);
    }
}
