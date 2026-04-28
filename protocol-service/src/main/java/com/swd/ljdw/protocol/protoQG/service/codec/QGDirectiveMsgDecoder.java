package com.swd.ljdw.protocol.protoQG.service.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.protoQG.common.PackageConstant;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2021/12/21
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class QGDirectiveMsgDecoder extends ByteToMessageDecoder {

    private static final int DOWN_FLOW_ID_START_INDEX = PackageConstant.BODY_START_INDEX;
    private static final int DOWN_FLOW_ID_LENGTH = 2;
    private static final int DOWN_FLOW_ID_END_INDEX = DOWN_FLOW_ID_START_INDEX + DOWN_FLOW_ID_LENGTH;

    private static final int RET_DATA_START_INDEX = DOWN_FLOW_ID_END_INDEX;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        log.info(">>>>>>>>>[终端回复],orgin={}", HexStringUtils.splitHexString(in));
        CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
        cmdReplyMsg.setDownFlowId(Objects.toString(in.getShort(DOWN_FLOW_ID_START_INDEX)));
        cmdReplyMsg.setImei(ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get());
        cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
        int length = in.getShort(PackageConstant.LENGTH_FIELD_START_INDEX);
        length = length - DOWN_FLOW_ID_LENGTH;
        byte[] retDataByteArr = ByteBufUtil.getBytes(in, RET_DATA_START_INDEX, length);
        cmdReplyMsg.setControlRspData(new String(retDataByteArr));
        out.add(cmdReplyMsg);
        in.skipBytes(in.readableBytes());
    }
}
