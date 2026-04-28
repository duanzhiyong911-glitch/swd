package com.swd.ljdw.protocol.protoGT02.server.codec;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.protoGT02.common.PackageConstant;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * @author LSY
 * @since 2021/12/20
 */
@Slf4j
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class GT02ConfirmMsgHandler extends MessageToMessageDecoder<String> {

    private static final int CONFIRM_COMM_INDEX = PackageConstant.BODY_INDEX;
    private static final int DYNAMIC_DATA_START_INDEX = CONFIRM_COMM_INDEX + 1;

    private static final List<String> HAS_RESPONSE_DESC = Arrays.asList("S20");

    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(PackageConstant.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>[回复指令信息],imei={},orgin={}",imei, msg);

        String[] in = msg.split(PacketShare.COMMA);
        String confirmComm = in[CONFIRM_COMM_INDEX];
        int dynamicDataIndex = DYNAMIC_DATA_START_INDEX;
        String rspData = "";
        if (HAS_RESPONSE_DESC.contains(confirmComm)) {
            rspData = in[dynamicDataIndex++];
        }
        String downFlowId = in[dynamicDataIndex++];

        CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
        cmdReplyMsg.setImei(imei);
        cmdReplyMsg.setDownFlowId(downFlowId);
        cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
        cmdReplyMsg.setControlRspData(rspData);

        out.add(cmdReplyMsg);
    }
}
