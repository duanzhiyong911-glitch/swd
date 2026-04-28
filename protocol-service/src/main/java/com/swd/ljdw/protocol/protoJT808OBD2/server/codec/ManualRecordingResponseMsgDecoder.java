package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class ManualRecordingResponseMsgDecoder extends ByteToMessageDecoder {

    @Autowired
    private TerminalService terminalService;
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[手动录音应答],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        Terminal typeByImei = terminalService.getTypeByImei(imei);
        // 手动录音应答
        CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
        int resId = 1;
        long downFlowId = 0;
        // 特殊情况，获取消息体内容不根据消息体长度获取
        if (MachineTypeEnum.G431.equalByMachineId(typeByImei.getMachineTypeId())
                || MachineTypeEnum.G481X.equalByMachineId(typeByImei.getMachineTypeId())
                || MachineTypeEnum.G481Z.equalByMachineId(typeByImei.getMachineTypeId())
                || MachineTypeEnum.G481D.equalByMachineId(typeByImei.getMachineTypeId())
                || MachineTypeEnum.G432.equalByMachineId(typeByImei.getMachineTypeId())){
            // 特殊情况，按协议获取取指定位内容
            resId = BitOperator.byteToInteger(ByteBufUtil.getBytes(in, 13, 1));
            downFlowId = BitOperator.bytes2Long(ByteBufUtil.getBytes(in, 14, 8));
        } else {
            // 按协议中消息头的消息体长度获取消息体内容
            ByteBuf msgBody = PacketUtil.getMsgBody(in);
            resId = BitOperator.byteToInteger(ByteBufUtil.getBytes(msgBody, 0, 1));
            downFlowId = BitOperator.bytes2Long(ByteBufUtil.getBytes(msgBody, 1, 8));
        }

        if (resId == 0){
            cmdReplyMsg.setImei(imei);
            cmdReplyMsg.setDownFlowId(String.valueOf(downFlowId));
            cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
            cmdReplyMsg.setControlRspData("OK");
        }else {
            cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_FAIL);
            cmdReplyMsg.setControlRspData("设备繁忙，请稍后重试。");
        }
        out.add(cmdReplyMsg);
        in.skipBytes(in.readableBytes());
    }
}
