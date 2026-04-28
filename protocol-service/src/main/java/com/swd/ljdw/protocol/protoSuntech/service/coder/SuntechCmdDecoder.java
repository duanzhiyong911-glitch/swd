package com.swd.ljdw.protocol.protoSuntech.service.coder;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.protoSuntech.common.PackageConstant;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;

/**
 * @author LSY
 * @since 2022/5/11
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class SuntechCmdDecoder extends MessageToMessageDecoder<String> {

    private static final int RES_INDEX = PackageConstant.HDR_INDEX + 1;
    private static final int DEV_ID_INDEX = RES_INDEX + 1;

    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {
        String[] split = PackageConstant.splitStrMsg(msg);
        String imei = PackageConstant.deviceIdToImei(split[DEV_ID_INDEX]);
        log.info(">>>>>>>>>[终端回复],imei={},orgin={}", imei, msg);

        CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
        cmdReplyMsg.setDownFlowId(Objects.toString(PackageConstant.DOWN_FLOW_ID));
        cmdReplyMsg.setImei(imei);
        cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
        cmdReplyMsg.setControlRspData(getRspData(split));
        out.add(cmdReplyMsg);
    }

    private String getRspData(String[] split) {
        StringJoiner stringJoiner = new StringJoiner(PacketShare.SEMICOLON);
        for (int index = 0; index < split.length; index++) {
            if (index <= DEV_ID_INDEX) {
                continue;
            }
            stringJoiner.add(split[index]);
        }
        return stringJoiner.toString();
    }
}
