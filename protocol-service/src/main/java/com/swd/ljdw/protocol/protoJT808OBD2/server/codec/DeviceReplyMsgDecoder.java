package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.event.CmdReplyEventHandler;
import com.swd.ljdw.protocol.constant.*;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.HexStringUtils;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.util.AttributeKey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

import static com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant.*;

/**
 * @author LSY
 * @since 2022/9/16
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class DeviceReplyMsgDecoder extends ByteToMessageDecoder {
    @Autowired
    private RedisService redisService;
    @Autowired
    private TerminalService terminalService;

    private static final int DOWN_FLOW_ID_INDEX = 0;
    private static final int DOWN_FLOW_ID_LENGTH = 2;
    private static final int MSG_ID_INDEX = DOWN_FLOW_ID_INDEX + DOWN_FLOW_ID_LENGTH;
    private static final int MSG_ID_LENGTH = 2;
    private static final int RES_INDEX = MSG_ID_INDEX + MSG_ID_LENGTH;
    private static final int RES_LENGTH = 1;

    /**
     * 文本指令流水号
     */
    public static final String TEXT_DOWN_FLOW_ID = "textDownFlowId";
    public static final AttributeKey<String> DOWN_FLOW_ID_ATTR_KEY = AttributeKey.valueOf(TEXT_DOWN_FLOW_ID);
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[终端通用应答],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        out.add(parse(ctx, in));
        in.skipBytes(in.readableBytes());
    }

    private CmdReplyMsg parse(ChannelHandlerContext ctx, ByteBuf in) {
        CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        ByteBuf msgBody = PacketUtil.getMsgBody(in);
        int downFlowId = msgBody.getUnsignedShort(DOWN_FLOW_ID_INDEX);
        short res = msgBody.getUnsignedByte(RES_INDEX);
        String controlName = redisService.get(RedisConstant.OrderControl + imei + "." + downFlowId);
        Terminal typeByImei = terminalService.getTypeByImei(imei);
        //V6S设置上传间隔指令回复通用应答即视为设置成功
        boolean flag = true;
        if((MachineTypeEnum.V6S.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.INSTRUCTIONS_UPLOAD_INTERVAL_CONTROL))
                || (MachineTypeEnum.V5.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.FORMAT_THE_MEMORY_CARD))
                || (MachineTypeEnum.V6.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.FORMATTED_CARD))
                || (MachineTypeEnum.V7PRO.equalByMachineId(typeByImei.getMachineTypeId()))
                || (MachineTypeEnum.V8.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.FORMATTED_CARD))
                || (MachineTypeEnum.V8.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.TXT_AUDIO_MSG))
                || (MachineTypeEnum.V8PRO.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.FORMATTED_CARD))
                || (MachineTypeEnum.V8PRO.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.TXT_AUDIO_MSG))
                || (MachineTypeEnum.V5.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.V5_OPEN_WEL_AUDIO))
                || (MachineTypeEnum.V5.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.V5_CLOSE_WEL_AUDIO))
                || (MachineTypeEnum.V5.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.V5_CLOSE_AND_OPEN_AUDIO))
                || isCva1(typeByImei, controlName)
                || isCva2(typeByImei, controlName)
                || isV5Pro(typeByImei, controlName)
        ){
            log.info("imei: {} 指令：{} 未-过滤通用应答",imei,controlName);
            flag = false;
        }
        if((MachineTypeEnum.CVA1.equalByMachineId(typeByImei.getMachineTypeId()))){
            log.info("cva1 imei: {} 指令：{} 未-过滤通用应答",imei,controlName);
            flag = false;
        }

        if((MachineTypeEnum.CVA2.equalByMachineId(typeByImei.getMachineTypeId()))){
            log.info("cva2 imei: {} 指令：{} 未-过滤通用应答",imei,controlName);
            flag = false;
        }
        if((MachineTypeEnum.V5Pro.equalByMachineId(typeByImei.getMachineTypeId()))){
            log.info("V5Pro imei: {} 指令：{} 未-过滤通用应答",imei,controlName);
            flag = false;
        }

        if((MachineTypeEnum.WEV5.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.FORMAT_THE_MEMORY_CARD))
                || (MachineTypeEnum.WEV5.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.V5_OPEN_WEL_AUDIO))
                || (MachineTypeEnum.WEV5.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.V5_CLOSE_WEL_AUDIO))
                || (MachineTypeEnum.WEV5.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.V5_CLOSE_AND_OPEN_AUDIO))){
            log.info("imei: {} 指令：{} 未-过滤通用应答",imei,controlName);
            flag = false;
        }

        // 判断是否无需过滤的通用应答
        if(CommandFilterHandler.isNotFilterCommand(typeByImei.getMachineTypeId(),controlName)){
            log.info("imei: {} 指令：{} 未-过滤通用应答",imei,controlName);
            flag = false;
        }

        if (MachineTypeEnum.S18L.equalByMachineId(typeByImei.getMachineTypeId())
                || MachineTypeEnum.S18L.equalByMachineId(typeByImei.getMachineTypeId())
                || MachineTypeEnum.S18LX.equalByMachineId(typeByImei.getMachineTypeId())
                || MachineTypeEnum.S18LZ.equalByMachineId(typeByImei.getMachineTypeId())
                || MachineTypeEnum.S18LQ.equalByMachineId(typeByImei.getMachineTypeId())
                || MachineTypeEnum.S18LP.equalByMachineId(typeByImei.getMachineTypeId())){
            if (controlName.startsWith(PackageConstant.VOICE_CONTROL_RECORD_PREFIX)||controlName.startsWith(PackageConstant.VCR_ON)||controlName.startsWith(LBS_PREFIX)
                    ||controlName.startsWith(SOS_PREFIX)||controlName.startsWith(G430_MANUAL_RECORDING)||controlName.startsWith(PackageConstant.FALSE_SHUTDOWN_PREFIX)
                    ||controlName.startsWith(MODE_PREFIX)||controlName.startsWith(ACOUSTIC_SENSITIVITY_PREFIX) ||controlName.startsWith(SHAKE_SENSITIVITY_PREFIX)
                    ||controlName.startsWith(SHAKE_ALARM_PREFIX)||controlName.startsWith(LOW_BATTERY_ALARM_PREFIX)||controlName.startsWith(LIGHT_SENSATION_ALARM_PREFIX)
                    ||controlName.startsWith(GET_LOCATION_REQUEST)){
                flag = false;
                log.info("imei: {} 指令：{} 未-过滤通用应答",imei,controlName);
            }
        }

        if((MachineTypeEnum.G612A.equalByMachineId(typeByImei.getMachineTypeId())
                || MachineTypeEnum.CD71.equalByMachineId(typeByImei.getMachineTypeId()))){
            if (controlName.startsWith(PackageConstant.G612A_POSITIONING_MODE) || controlName.startsWith(PackageConstant.VCR_ON)
                    ||controlName.startsWith(PackageConstant.VOICE_CONTROL_RECORD_PREFIX)|| controlName.startsWith(PackageConstant.G430_MANUAL_RECORDING)
                    ||controlName.startsWith(LBS_PREFIX)||controlName.startsWith(SOS_PREFIX)||controlName.equals(FACTORY)||controlName.equals(RESET)
                    ||controlName.startsWith(FORTIFY_RBY_PREFIX)){
                flag = false;
                log.info("imei: {} 指令：{} 未-过滤通用应答",imei,controlName);
            }
        }

        if (MachineTypeEnum.G612.equalByMachineId(typeByImei.getMachineTypeId())){
            if (controlName.startsWith(PackageConstant.QUERY_VIBRATION_ALARM_STATUS)
                    || controlName.startsWith(PackageConstant.QUERY_TERMINAL_PARAMETERS)){
                log.info("imei: {} 指令：{} 过滤通用应答",imei,controlName);
                //G612查询震动报警状态,查询终端参数指令不回复web指令队列
                return cmdReplyMsg;
            }
        }
        if (
                MachineTypeEnum.CZ01.equalByMachineId(typeByImei.getMachineTypeId()) ||
                        MachineTypeEnum.CZ02.equalByMachineId(typeByImei.getMachineTypeId())  ||
                        MachineTypeEnum.iZ01.equalByMachineId(typeByImei.getMachineTypeId())  ||
                        MachineTypeEnum.iZ02.equalByMachineId(typeByImei.getMachineTypeId())
        ){
            {
                flag = false;
                log.info("imei: {} 指令：{} 未-过滤通用应答",imei,controlName);
            }
        }

        // 设防撤防处理逻辑
        setUpAndWithdrawDefencesHandler(imei, res, controlName, typeByImei);

        if(!PackageConstant.INSTRUCTIONS_QUERY_VIDEO_LIST.equals(controlName) && flag){
            if(StringUtil.isNotEmpty(controlName) && !controlName.startsWith(PackageConstant.INSTRUCTIONS_CAPTURE_CONTROL)){
                //非抓拍指令
                ctx.channel().attr(DOWN_FLOW_ID_ATTR_KEY).set(String.valueOf(downFlowId));
            }
            log.info("imei: {} 指令：{} 过滤通用应答",imei,controlName);
            //非获取音视频资源列表指令不回复web指令队列
            return cmdReplyMsg;
        }

        cmdReplyMsg.setImei(imei);
        cmdReplyMsg.setDownFlowId(String.valueOf(downFlowId));
        cmdReplyMsg.setControlRet(res == PackageConstant.PLATFORM_REPLY_COMM_SUCCESS
                ? TerControlConstant.CONTROL_RET_RSP_SUCC : TerControlConstant.CONTROL_RET_RSP_FAIL);
        cmdReplyMsg.setControlRspData(res == PackageConstant.PLATFORM_REPLY_COMM_SUCCESS
                ? TerControlConstant.CONTROL_RET_RSP_SUCC_CONTENT : "");
        ctx.channel().attr(CmdReplyEventHandler.DOWN_FLOW_ID_ATTR_KEY).set(cmdReplyMsg.getDownFlowId());
        return cmdReplyMsg;
    }

    private boolean isCva1(Terminal typeByImei, String controlName) {
        return (MachineTypeEnum.CVA1.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.FORMAT_THE_MEMORY_CARD))
                || (MachineTypeEnum.CVA1.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.V5_OPEN_WEL_AUDIO))
                || (MachineTypeEnum.CVA1.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.V5_CLOSE_WEL_AUDIO))
                || (MachineTypeEnum.CVA1.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.V5_CLOSE_AND_OPEN_AUDIO));
    }

    private boolean isCva2(Terminal typeByImei, String controlName) {
        return (MachineTypeEnum.CVA2.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.FORMAT_THE_MEMORY_CARD))
                || (MachineTypeEnum.CVA2.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.V5_OPEN_WEL_AUDIO))
                || (MachineTypeEnum.CVA2.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.V5_CLOSE_WEL_AUDIO))
                || (MachineTypeEnum.CVA2.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.V5_CLOSE_AND_OPEN_AUDIO));
    }

    private boolean isV5Pro(Terminal typeByImei, String controlName) {
        return (MachineTypeEnum.V5Pro.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.FORMAT_THE_MEMORY_CARD))
                || (MachineTypeEnum.V5Pro.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.V5_OPEN_WEL_AUDIO))
                || (MachineTypeEnum.V5Pro.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.V5_CLOSE_WEL_AUDIO))
                || (MachineTypeEnum.V5Pro.equalByMachineId(typeByImei.getMachineTypeId()) && controlName.startsWith(PackageConstant.V5_CLOSE_AND_OPEN_AUDIO));
    }

    /**
     * 设防撤防处理
     *
     * @param imei
     * @param res
     * @param controlName
     * @param typeByImei
     */
    private void setUpAndWithdrawDefencesHandler(String imei, short res, String controlName, Terminal typeByImei) {
        if(StringUtil.isNotEmpty(controlName)){
            Integer machineTypeId = typeByImei.getMachineTypeId();
            if (MachineTypeEnum.G612.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G612A.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S17L.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S17LA.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G611.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G511.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CD71.equalByMachineId(machineTypeId)){
                // 上一个定位报
                String last_pos = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_LAST_POS);
                Position lastPosition = JSONObject.parseObject(last_pos, Position.class);
                String statusLock = String.valueOf(PositionStatus.STATUS_LOCK);
                String statusUnlock = String.valueOf(PositionStatus.STATUS_UNLOCK);
                boolean fortify = PackageConstant.FORTIFY.equals(controlName) || FORTIFY_RBY.equals(controlName) || S17L_FORTIFY.equals(controlName);
                // 特殊处理G612A设防指令
                if (MachineTypeEnum.G612A.equalByMachineId(typeByImei.getMachineTypeId())
                        || MachineTypeEnum.CD71.equalByMachineId(typeByImei.getMachineTypeId())){
                     fortify = G612A_FORTIFY_RBY.equals(controlName);
                }
                // 设置设防状态
                if(fortify && res == PackageConstant.PLATFORM_REPLY_COMM_SUCCESS){
                    if (lastPosition.getStatus().contains(statusUnlock)){
                        String replace = lastPosition.getStatus().replace(statusUnlock, statusLock);
                        lastPosition.setStatus(replace);
                    }
                    if (!lastPosition.getStatus().contains(statusLock)){
                        lastPosition.addStatus(statusLock);
                    }
                    // 设防撤防最终状态
                    redisService.set(RedisConstant.STATUS_LOCK_KEY, imei,statusLock);
                    log.info("设备:{},设置状态为设防:{}", imei,statusLock);
                }

                // 设置撤防状态
                boolean withdraw = PackageConstant.WITHDRAW_A_GARRISON.equals(controlName) || PackageConstant.WITHDRAW_A_GARRISON_RBY.equals(controlName) || S17L_FORTIFY_RBY.equals(controlName);
                // 特殊处理G612A撤防指令
                if (MachineTypeEnum.G612A.equalByMachineId(typeByImei.getMachineTypeId())
                        || MachineTypeEnum.CD71.equalByMachineId(typeByImei.getMachineTypeId())){
                    withdraw = FORTIFY_RBY.equals(controlName);
                }
                if (withdraw && res == PackageConstant.PLATFORM_REPLY_COMM_SUCCESS){
                    if (lastPosition.getStatus().contains(statusLock)){
                        String replace = lastPosition.getStatus().replace(statusLock, statusUnlock);
                        lastPosition.setStatus(replace);
                    }
                    if (!lastPosition.getStatus().contains(statusUnlock)){
                        lastPosition.addStatus(statusUnlock);
                    }
                    // 设防撤防最终状态
                    redisService.set(RedisConstant.STATUS_LOCK_KEY, imei,statusUnlock);
                    log.info("设备:{},设置状态为撤防:{}", imei,statusUnlock);
                }

                if (!Objects.isNull(lastPosition)){
                    // 更新缓存
                    redisService.set(RedisConstant.TERMINAL_IMEI_HEAD+lastPosition.getImei(), RedisConstant.REDIS_TER_LAST_POS, JSONObject.toJSONString(lastPosition));
                }

            }
        }
    }
}
