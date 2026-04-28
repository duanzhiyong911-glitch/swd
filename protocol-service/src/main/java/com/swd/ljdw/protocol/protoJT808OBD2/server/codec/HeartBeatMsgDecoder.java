package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.pojo.TerminalStatus;
import com.swd.ljdw.protocol.protoJT794.entity.AttachInfo;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.HeartBeatMsg;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2022/9/9
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class HeartBeatMsgDecoder extends ByteToMessageDecoder {

    @Autowired
    private TerminalService terminalService;

    @Autowired
    private MQProducer mqProducerService;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[终端心跳],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        ByteBuf msgBody = PacketUtil.getMsgBody(in);
        additionalInformationParse(msgBody, imei);
        parseS18LHeartbeatInfo(msgBody, imei);
        out.add(HeartBeatMsg.DEFAULT);
        in.skipBytes(in.readableBytes());
    }

    /**
     * 解析S18L心跳信息
     * @param msgBody
     * @param imei
     */
    private void parseS18LHeartbeatInfo(ByteBuf msgBody, String imei) {
        Terminal typeByImei = terminalService.getTypeByImei(imei);
        Integer machineTypeId = typeByImei.getMachineTypeId();
        if (MachineTypeEnum.S18L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18LX.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18LZ.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18LQ.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18LP.equalByMachineId(machineTypeId)){

            if(msgBody.readableBytes() > 0){
                HashMap<String, String> exDataMap = new HashMap<>();
                // 录音状态
                byte[] recordingStatus = ByteBufUtil.getBytes(msgBody, 0, 1);
                // 电池百分比
                byte[] percentageOfBattery = ByteBufUtil.getBytes(msgBody, 1, 1);
                exDataMap.put(LocationEumDef.Ext_Power_Percent, String.valueOf(BitOperator.byteToInteger(percentageOfBattery)));
                // 电压
                //byte[] powerVoltageAndStatusBytes = ByteBufUtil.getBytes(msgBody, 2, 2);
                //int voltage = BitOperator.byteToInteger(powerVoltageAndStatusBytes);
                // 设置电压
                //exDataMap.put(LocationEumDef.Ext_Voltage, Objects.toString(voltage));

                TerminalStatus terStatus = new TerminalStatus();
                terStatus.setImei(imei);
                terStatus.setExDataMap(exDataMap);
                //状态数据发送网关数据解析模块
                mqProducerService.sendStatusMsg(terStatus);
            }
        }

        if (MachineTypeEnum.S18L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18LX.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18LZ.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18LQ.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18LP.equalByMachineId(machineTypeId)){
            log.info("设备在线-远程开机-imei={},origin={}", imei, HexStringUtils.splitHexString(msgBody));
            terminalService.updateTerRemoteOfflineStatus(imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_NO);
            //更新最新通讯时间及首次激活
            terminalService.updatePacketTimeAndActiveTime(imei);
            //更新在线状态及统计
            terminalService.updateOnline(imei);
        }
    }

    private void additionalInformationParse(ByteBuf msgBody, String imei) {
        Terminal typeByImei = terminalService.getTypeByImei(imei);
        if (Objects.nonNull(typeByImei) && msgBody.readableBytes() > 0) {
            Integer machineTypeId = typeByImei.getMachineTypeId();
            // 解析电压
            if (MachineTypeEnum.G612.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G612A.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S17L.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S17LA.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CD71.equalByMachineId(machineTypeId)) {
                // 电池百分比
                byte[] percentageOfBattery = ByteBufUtil.getBytes(msgBody, 0, 1);
                HashMap<String, String> exDataMap = new HashMap<>();
                exDataMap.put(LocationEumDef.Ext_Power_Percent, String.valueOf(BitOperator.byteToInteger(percentageOfBattery)));

                byte[] powerVoltageAndStatusBytes = ByteBufUtil.getBytes(msgBody, 1, 2);
                // 电压
                int voltage = BitOperator.getBitRange(powerVoltageAndStatusBytes, 0, 11);
                String voltageRes = Objects.toString(voltage * 100);

                // 设置电压
                exDataMap.put(LocationEumDef.Ext_Voltage, Objects.toString(voltageRes));
                // 充电状态
                int stateOfCharge = BitOperator.getBitAt(powerVoltageAndStatusBytes, 12);
                exDataMap.put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS,String.valueOf(stateOfCharge));

                TerminalStatus terStatus = new TerminalStatus();
                terStatus.setImei(imei);
                terStatus.setExDataMap(exDataMap);

                //状态数据发送网关数据解析模块
                mqProducerService.sendStatusMsg(terStatus);

                log.info("心跳消息:{}",JSONObject.toJSONString(terStatus));
            }

            // 解析远程开关机状态
            if (MachineTypeEnum.G431.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G481X.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G481Z.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G481D.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.G432.equalByMachineId(machineTypeId)){

                // 电池百分比
                byte[] percentageOfBattery = ByteBufUtil.getBytes(msgBody, 0, 1);
                HashMap<String, String> exDataMap = new HashMap<>();
                exDataMap.put(LocationEumDef.Ext_Power_Percent, String.valueOf(BitOperator.byteToInteger(percentageOfBattery)));
                TerminalStatus terStatus = new TerminalStatus();
                terStatus.setImei(imei);
                terStatus.setExDataMap(exDataMap);
                //状态数据发送网关数据解析模块
                mqProducerService.sendStatusMsg(terStatus);

                // 心跳附加信息解析
                byte[] additionalInfo = ByteBufUtil.getBytes(msgBody, 5, msgBody.readableBytes() - 5);

                ByteBuf bufferInfo = Unpooled.buffer();
                bufferInfo.writeBytes(additionalInfo);

                HashMap<Integer, AttachInfo> hashMap = new HashMap<>();
                int startIndex = 0;
                while (additionalInfo.length - (startIndex - 1) >= 3) {
                    byte[] additionalIdBytes = ByteBufUtil.getBytes(bufferInfo, startIndex, 1);
                    int additionalId = BitOperator.byteToInteger(additionalIdBytes);
                    startIndex++;
                    byte[] additionalLengthBytes = ByteBufUtil.getBytes(bufferInfo, startIndex, 1);
                    int additionalLength = BitOperator.byteToInteger(additionalLengthBytes);
                    startIndex++;
                    byte[] bs = ByteBufUtil.getBytes(bufferInfo, startIndex, additionalLength);
                    startIndex += additionalLength;
                    hashMap.put(additionalId,new AttachInfo(additionalId,additionalLength,bs));
                }

                hashMap.forEach((k,v)->{
                    if (k == 0x64){
                        byte[] infoData = v.getInfoData();
                        int positionFirstMode = BitOperator.getBitAt(infoData, 13);
                        int onOff = BitOperator.getBitAt(infoData, 14);
//                       position.getExDataMap().put(LocationEumDef.POSITION_FIRST_MODE_KEY, String.valueOf(positionFirstMode));
//                       position.getExDataMap().put(LocationEumDef.VOICE_ACTIVATED_RECORDING_SWITCH_KEY, String.valueOf(onOff));
                    }
                    if (k == 0x65){
                        byte[] infoData = v.getInfoData();
                        // 0x00 远程开机 、 远程关机 0x01、0x02
                        int zMark = BitOperator.byteToInteger(infoData);
                        // 缓存上的状态是远程关机，则更新为开机，让设备上线
                        if (zMark == 0) {
                            log.info("设备在线-远程开机-imei={},origin={}", imei, HexStringUtils.splitHexString(msgBody));
                            terminalService.updateTerRemoteOfflineStatus(imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_NO);
                            //更新最新通讯时间及首次激活
                            terminalService.updatePacketTimeAndActiveTime(imei);
                            //更新在线状态及统计
                            terminalService.updateOnline(imei);
                        }else {
                            log.info("设备在线-远程关机-imei={},origin={}", imei, HexStringUtils.splitHexString(msgBody));
                            terminalService.updateTerRemoteOfflineStatus(imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES);
                            //更新为远程关机，让设备离线
                            terminalService.delOnlineCacheByImei(imei);
                        }
                    }
                });
            }

        }
    }
}
