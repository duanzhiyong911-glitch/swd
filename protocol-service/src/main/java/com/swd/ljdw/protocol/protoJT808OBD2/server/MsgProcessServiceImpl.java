package com.swd.ljdw.protocol.protoJT808OBD2.server;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.config.FtpUploadConfig;
import com.swd.ljdw.protocol.config.JSATL12_2017Config;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.constant.TerControlCmd;
import com.swd.ljdw.protocol.pojo.*;
import com.swd.ljdw.protocol.protoJT808OBD2.common.DeviceTagConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.TerminalParamConstant;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.*;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.util.AttributeKey;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.Objects;

import static com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant.*;

/**
 * @author LSY
 * @since 2022/8/11
 */
@Slf4j
@Service("msgProcessServiceJT808OBD2")
public class MsgProcessServiceImpl extends MsgProcessServiceBase {


    @Autowired
    private SessionManageService sessionManageService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private JSATL12_2017Config config;

    
    @Autowired
    private FtpUploadConfig ftpUploadConfig;

    @Autowired
    private TerminalService terminalService;
    private static final int MSG_FLAG_LENGTH = 1;

    private short URGENT_FLAG = 0x01;

    private static final short UNSUPPORT_PORT = 0;
    private static final int RESERVED_LENGTH = 16;

    private static final String ESCAPE_PREFIX = "\\";

    private static final String ASCII_ENCODE = "0";
    private static final String UNICODE_ENCODE = "2";
    private static final String GBK_ENCODE = "1";


    public static final String CAPTURE_DOWN_FLOW_ID = "captureDownFlowId";
    public static final AttributeKey<String> CAPTURE_DOWN_FLOW_ID_ATTR_KEY = AttributeKey.valueOf(CAPTURE_DOWN_FLOW_ID);

    @Override
    protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {

        if (!checkRemoteState(terControl.getImei()) && !TerControlCmd.REMOTE_ON_G431.equals(terControl.getControlName())) {
            log.info(">>>>>>>>[下发指令]设备处于远程关机状态，下发的指令不是“远程开机”，丢弃该指令，imei={},controlName={}", terControl.getImei(), terControl.getControlName());
            return;
        }

        String imei = terControl.getImei();
        Session session = sessionManageService.getSessionByIMEI(imei);
        if (session == null) {
            log.info("设备断线指令无法下发,imei=[{}]", imei);
            return;
        }
        Channel channel = session.getCtx().channel();
        //channel.attr(PackageConstant.SERIAL_NO_ATTR_KEY).set(mqMsg.getSerNo());
        String controlName = terControl.getControlName();
        Long downFlowId = redisService.increOne(RedisConstant.SerNo + imei);
        if (downFlowId > Short.MAX_VALUE) {
            downFlowId = 0L;
            redisService.add(RedisConstant.SerNo + imei, Objects.toString(downFlowId));
        }

        if (StringUtils.isEmpty(controlName)){
            log.info("设备指令控制参数为空，无法下发,imei=[{}]", imei);
            return;
        }

        //缓存流水号对应的文本控制指令(V5)
        Terminal ter = terminalService.getTypeByImei(imei);
        if(MachineTypeEnum.V5.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.WEV5.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.V6.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.V6S.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.V7.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.V7PRO.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.V6PRO.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.V8.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.V8PRO.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.CVA1.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.CVA2.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.V5Pro.equalByMachineId(ter.getMachineTypeId())
        ){
            redisService.add(RedisConstant.OrderControl+imei+"."+downFlowId, controlName, RedisConstant.DownFlowIdSec);
        }

        if (controlName.equals(PackageConstant.INSTRUCTIONS_CAPTURE_CONTROL)) {
            //V5型号设备抓拍指令
            //channel.attr(CAPTURE_DOWN_FLOW_ID_ATTR_KEY).set(String.valueOf(downFlowId));
            redisService.add(CAPTURE_DOWN_FLOW_ID + ":" + imei, String.valueOf(downFlowId));
            this.captureControl(terControl, mqMsg, channel, controlName, downFlowId);
        } else if (StringUtils.startsWithIgnoreCase(controlName, PackageConstant.INSTRUCTIONS_CAPTURE_CONTROL_V6)) {
            //V6/V6Pro/V7Pro/V8/V8Pro型号设备抓拍指令 2023.3.13
            redisService.add(CAPTURE_DOWN_FLOW_ID + ":" + imei, String.valueOf(downFlowId));
            //channel.attr(CAPTURE_DOWN_FLOW_ID_ATTR_KEY).set(String.valueOf(downFlowId));
            this.captureControl_808(terControl, mqMsg, channel, controlName, downFlowId);
        } else if (controlName.equals(PackageConstant.INSTRUCTIONS_QUERY_VIDEO_LIST)) {
            redisService.add(RedisConstant.SER_NO + imei, mqMsg.getSerNo(), 30);
            this.selectVideoList(terControl, mqMsg, channel, controlName, downFlowId);
        } else if (controlName.equals(PackageConstant.INSTRUCTIONS_VIDEO_PLAYbACK_LIST)) {
            //回放视频请求
            this.videoPlayBack(terControl, mqMsg, channel, controlName, downFlowId);
        } else if (controlName.equals(PackageConstant.VIDEO_RTVS_REQUEST)) {
            //RTVS控制指令请求
            byte[] msg = HexStringUtils.hexString2Bytes(terControl.getMsgContentForRTVS());
            channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copiedBuffer(HexStringUtils.hexString2Bytes(terControl.getMsgIdForRTVS())));
            sendCmdDown(terControl, mqMsg, downFlowId, msg);
            log.info("<<<<<[下发rtvs视频请求指令],data={},com={},msgId{}", HexStringUtils.toHexString(msg), controlName, terControl.getMsgIdForRTVS());
        } else if (controlName.equals(PackageConstant.VIDEO_REAL_REQUEST)){
            //实时视频请求
            realVideoRequest(terControl, mqMsg, channel, controlName, downFlowId);
        } else if (controlName.equals(PackageConstant.VIDEO_REAL_CONTROLLER)){
            //实时视频控制
            realVideoController(terControl, mqMsg, channel, controlName, downFlowId);
        } else if (StringUtils.startsWithIgnoreCase(controlName, PackageConstant.ATTACH_REQUEST_PREFIX)) {
            attachRequest(terControl, mqMsg, channel, downFlowId);
        } else if (StringUtils.startsWithIgnoreCase(controlName, PackageConstant.AUTO_RECORD_PREFIX)) {
            autoRecord(terControl, mqMsg, channel, downFlowId);
        } else if ((!MachineTypeEnum.G612A.equalByMachineId(terminalService.getTypeByImei(terControl.getImei()).getMachineTypeId())
                || !MachineTypeEnum.CD71.equalByMachineId(terminalService.getTypeByImei(terControl.getImei()).getMachineTypeId()))
                && StringUtils.startsWithIgnoreCase(controlName, PackageConstant.VOICE_CONTROL_RECORD_PREFIX)
                && !textCommand(terControl.getImei())) {
            voiceControlRecord(terControl, mqMsg, channel, downFlowId);
        } else if (StringUtils.startsWithIgnoreCase(controlName, PackageConstant.MULTIMEDIA_UPLOAD_RESPONSE)) {
            multimediaUploadResponse(terControl, mqMsg, channel, downFlowId);
        } else if (controlName.equals(PackageConstant.INSTRUCTIONS_VIDEO_PLAYbACK_LIST_CONTROLLER)){
            //回放视频控制
            playBackController(terControl, mqMsg, channel, controlName, downFlowId);
        } else if (controlName.equals(PackageConstant.INSTRUCTIONS_VIDEO_PLAYBACK_PAUSE)){
            this.playBackControlTypeController(terControl, mqMsg, channel, controlName, downFlowId);
        } else if (controlName.equals(PackageConstant.GET_LOCATION_REQUEST) && !textCommand(terControl.getImei())) {
            getLocation(terControl, mqMsg, channel, downFlowId);
        } else if (controlName.equals(PackageConstant.ENSURE_SOS_MESSAGE)) {
            ensureSosMessage(terControl, mqMsg, channel, controlName, downFlowId);
        } else if (controlName.contains(TerControlCmd.CMD_VOICE)){
            // 手动录音下发
            manualRecordingRequest(terControl, mqMsg, channel, downFlowId);
        } else if (controlName.equals(PackageConstant.FTP_UPLOAD_REQUEST)) {
            // FTP上传请求
            ftpUploadMessage(terControl, mqMsg, channel, downFlowId);
        } else if (controlName.equals(PackageConstant.FTP_CANCEL_REQUEST)) {
            // 取消FTP上传
            ftpCancelMessage(terControl, mqMsg, channel, downFlowId);
        } else if (StringUtils.startsWithIgnoreCase(controlName, PackageConstant.V7_HEART_BEAT_INTERNAL)) {
            // 设置终端心跳发送间隔
            heartBeatInternal(terControl, mqMsg, channel, downFlowId);
        } else if (isCzSeriesMachine(ter.getMachineTypeId()) && controlName.equals(PackageConstant.RESET)) {
            // 重启指令（CZ01, CZ02, iZ01, iZ02）
            resetDevice(terControl, mqMsg, channel, downFlowId);
        } else if (isCzSeriesMachine(ter.getMachineTypeId()) && controlName.equals(PackageConstant.FIND_DEVICE)) {
            // 寻找设备指令（iZ01）
            findDevice(terControl, mqMsg, channel, downFlowId);
        } else if (isCzSeriesMachine(ter.getMachineTypeId()) && StringUtils.startsWithIgnoreCase(controlName, TerControlCmd.PHONE_BOOK)) {
            // 设置电话本指令（iZ01）
            setPhoneBook(terControl, mqMsg, channel, downFlowId);
        } else if (isCzSeriesMachine(ter.getMachineTypeId()) &&
                (StringUtils.startsWithIgnoreCase(controlName, PackageConstant.LOW_BATTERY_ALARM_CONFIG_PREFIX)
                || StringUtils.startsWithIgnoreCase(controlName, PackageConstant.VIBRATION_ALARM_CONFIG_PREFIX))) {
            // 设置低电告警/震动报警（CZ01, CZ02, iZ01, iZ02）
            setAlarmConfig(terControl, mqMsg, channel, downFlowId);
        } else {
            byte[] controlNameArr;
            //TTS语音播报
            if (controlName.startsWith(PackageConstant.TXT_AUDIO_MSG)) {
                String[] split = controlName.split(com.swd.ljdw.protocol.protoQG.common.PackageConstant.COMM_DELIMITER);
                if (split.length != 3) {
                    log.error("<<<<<[下发指令]出错,imei={},com={}", imei, controlName);
                    return;
                }
                String comm = split[0];
                String encode = split[1];
                String content = split[2];
                Charset charset;
                switch (encode) {
                    case UNICODE_ENCODE:
                        charset = PacketShare.STRING_UNICODE;
                        break;
                    case GBK_ENCODE:
                        charset = PacketShare.STRING_GBK;
                        break;
                    case ASCII_ENCODE:
                    default:
                        charset = StandardCharsets.US_ASCII;
                }
                String commPrefix = comm + PackageConstant.COMM_DELIMITER + encode + PackageConstant.COMM_DELIMITER;
                ByteBuf byteBuf = null;
                try {
                    byteBuf = Unpooled.buffer()
                            .writeBytes(content.getBytes(charset));
                    controlNameArr = ByteBufUtil.getBytes(byteBuf);
                    URGENT_FLAG = 0x0F;
                } finally {
                    ReferenceCountUtil.release(byteBuf);
                }
            } else {
                controlNameArr = controlName.getBytes(StandardCharsets.US_ASCII);
                URGENT_FLAG = 0x01;
            }

            // G612A透传指令
            Integer msgId = null;
            if (MachineTypeEnum.G612A.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                    ||MachineTypeEnum.S18L.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                    ||MachineTypeEnum.S18LX.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                    ||MachineTypeEnum.S18LZ.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                    ||MachineTypeEnum.S18LQ.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                    ||MachineTypeEnum.S18LP.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                    ||MachineTypeEnum.CD71.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())){
                if (controlName.startsWith(STATUS) ||  controlName.startsWith(PARAMS)
                        || controlName.startsWith(CXLY) || controlName.startsWith(SODALM)
                        || controlName.startsWith(SOS)){
                    controlNameArr = controlName.getBytes(StandardCharsets.US_ASCII);
                    URGENT_FLAG = 0xF8;
                    msgId = PackageConstant.CMD_COMMAND_EX;
                } else {
                    msgId = PackageConstant.TEXT_MSG_DELIVERY_COMM;
                }
            } else if (MachineTypeEnum.V7.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())) {
                controlNameArr = controlName.getBytes(StandardCharsets.US_ASCII);
                URGENT_FLAG = 0xF8;
                msgId = PackageConstant.CMD_COMMAND_EX;
            } else if (MachineTypeEnum.V7PRO.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                    || MachineTypeEnum.V8PRO.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())){
                URGENT_FLAG = 0X08;
                msgId = PackageConstant.TEXT_MSG_DELIVERY_COMM;
            }else {
                msgId = PackageConstant.TEXT_MSG_DELIVERY_COMM;
            }
            // G430语音播报指令
            if (MachineTypeEnum.G430.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
                    || MachineTypeEnum.PD11.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())){
                if (controlName.startsWith(VOICE_BROADCAST)){
                    String[] split = controlName.split(",");
                    String url = split[2];
                    log.info("<<<<<[下发文本指令],G430语音播报msgId{},指令:{}",msgId,controlName);
                    controlNameArr = url.getBytes(PacketShare.STRING_GBK);
                    URGENT_FLAG = 0x07;
                }
            }

            int length = controlNameArr.length + MSG_FLAG_LENGTH;
            ByteBuf buffer = Unpooled.buffer(length)
                    .writeByte(URGENT_FLAG)
                    .writeBytes(controlNameArr);
            byte[] msg = ByteBufUtil.getBytes(buffer, 0, length);

            redisService.add(RedisConstant.OrderControl+imei+"."+downFlowId, terControl.getControlName(), RedisConstant.DownFlowIdSec);
            channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(msgId));
            sendCmdDown(terControl, mqMsg, downFlowId, msg);
            log.info("<<<<<[下发文本指令],imei={},data={},com={}", imei,HexStringUtils.toHexString(msg), controlName);
        }
    }

    private boolean isCzSeriesMachine(Integer machineTypeId){
        if (!MachineTypeEnum.CZ01.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.CZ02.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.iZ01.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.iZ02.equalByMachineId(machineTypeId)) {
            log.info("自定义CZ系列指令目前不支持{}型号", machineTypeId);
            return false;
        }
        return true;
    }

    /**
     * 重启设备指令（CZ01, CZ02, iZ01, iZ02）
     * msgId: 0x8155
     * 消息体为空
     */
    private void resetDevice(TerControl terControl, MqMsg mqMsg, Channel channel, Long downFlowId) throws Exception {
        String imei = terControl.getImei();
        Integer machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
        // 检查设备型号：CZ01, CZ02, iZ01, iZ02
        if (!MachineTypeEnum.CZ01.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.CZ02.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.iZ01.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.iZ02.equalByMachineId(machineTypeId)) {
            log.debug("重启指令目前不支持{}型号", machineTypeId);
            return;
        }
        byte[] msg = new byte[0];
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.TERMINAL_RESET_COMM));
        Boolean webCmd = terControl.getWebCmd();
        boolean success = sendCmdDown(terControl, mqMsg, downFlowId, msg, Objects.isNull(webCmd) || webCmd);
        log.info("<<<<<[下发重启指令{}],imei={},data={},com={}", success, imei, HexStringUtils.toHexString(msg), terControl.getControlName());
    }

    /**
     * 寻找设备指令（iZ01）
     * msgId: 0x8105
     * 命令字: 0x0C
     */
    private void findDevice(TerControl terControl, MqMsg mqMsg, Channel channel, Long downFlowId) throws Exception {
        String imei = terControl.getImei();
        Integer machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
        // 检查设备型号：iZ01
        if (!MachineTypeEnum.iZ01.equalByMachineId(machineTypeId)) {
            log.debug("寻找设备指令目前不支持{}型号", machineTypeId);
            return;
        }
        // 终端控制消息体：命令字 0x0C（寻找设备）
        byte[] msg = BitOperator.concatAll(
                BitOperator.integerTo1Bytes(0x0C)
        );
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.CONTROL_COMM));
        Boolean webCmd = terControl.getWebCmd();
        boolean success = sendCmdDown(terControl, mqMsg, downFlowId, msg, Objects.isNull(webCmd) || webCmd);
        log.info("<<<<<[下发寻找设备指令{}],imei={},data={},com={}", success, imei, HexStringUtils.toHexString(msg), terControl.getControlName());
    }

    /**
     * 设置电话本指令（iZ01）
     * msgId: 0x8401
     * 格式：sosNum,号码总个数,电话号码列表,名称列表#
     * 例：sosNum,2,13188880001,13188880008,李2大爷,张Z老舅#
     * 清除：sosNum,0#
     */
    private void setPhoneBook(TerControl terControl, MqMsg mqMsg, Channel channel, Long downFlowId) throws Exception {
        String imei = terControl.getImei();
        Integer machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
        // 检查设备型号：iZ01
        if (!MachineTypeEnum.iZ01.equalByMachineId(machineTypeId)) {
            log.debug("设置电话本指令目前不支持{}型号", machineTypeId);
            return;
        }
        String controlName = terControl.getControlName();
        // 移除结尾的#号
        String controlParam = controlName.replace(PackageConstant.CONTROL_END, "");
        String[] split = controlParam.split(PackageConstant.CONTROL_DELIMITER);

        if (split.length < 2) {
            log.error("<<<<<[下发设置电话本指令]参数错误,imei={},com={}", imei, controlName);
            return;
        }

        // 设置类型：0-删除所有，1-更新，2-追加，3-修改
        int setType = 1; // 默认更新
        // 联系人总数
        int totalCount = Integer.parseInt(split[1]);

        if (totalCount == 0) {
            // 清除全部号码
            setType = 0;
            totalCount = 0;
        }

        ByteBuf bytebuf = Unpooled.buffer()
                .writeByte(setType)  // 设置类型
                .writeByte(totalCount);  // 联系人总数

        if (totalCount > 0 && split.length >= 2 + totalCount * 2) {
            // 包联系人个数（JT808-2011有此项，JT808-2013无此项，这里按2013标准实现）
            //bytebuf.writeByte(totalCount);

            // 解析电话号码和名称
            for (int i = 0; i < totalCount; i++) {
                int phoneIndex = 2 + i;
                int nameIndex = 2 + totalCount + i;

                if (phoneIndex < split.length && nameIndex < split.length) {
                    String phone = split[phoneIndex];
                    String name = split[nameIndex];

                    // 标志：1-呼入，2-呼出，3-呼入/呼出（默认3）
                    bytebuf.writeByte(3);
                    // 号码长度
                    bytebuf.writeByte(phone.length());
                    // 电话号码（GBK编码）
                    bytebuf.writeBytes(phone.getBytes(PacketShare.STRING_GBK));
                    // 联系人长度
                    bytebuf.writeByte(name.getBytes(PacketShare.STRING_GBK).length);
                    // 联系人（GBK编码）
                    bytebuf.writeBytes(name.getBytes(PacketShare.STRING_GBK));
                }
            }
        }

        byte[] msg = ByteBufUtil.getBytes(bytebuf);
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.SET_PHONE_BOOK_COMM));
        Boolean webCmd = terControl.getWebCmd();
        boolean success = sendCmdDown(terControl, mqMsg, downFlowId, msg, Objects.isNull(webCmd) || webCmd);
        log.info("<<<<<[下发设置电话本指令{}],imei={},data={},com={}", success, imei, HexStringUtils.toHexString(msg), controlName);
    }

    /**
     * 设置低电告警/震动报警（CZ01, CZ02, iZ01, iZ02）
     * msgId: 0x8103
     * 低电报警：DDBJ,0# 或 DDBJ,1#，参数ID: 0xF102
     * 震动报警：ZDBJ,0# 或 ZDBJ,28#，参数ID: 0xF151（震动报警开关）或 0xF112（震动报警值）
     */
    private void setAlarmConfig(TerControl terControl, MqMsg mqMsg, Channel channel, Long downFlowId) throws Exception {
        String imei = terControl.getImei();
        Integer machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
        // 检查设备型号：CZ01, CZ02, iZ01, iZ02

        if (!MachineTypeEnum.CZ01.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.CZ02.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.iZ01.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.iZ02.equalByMachineId(machineTypeId)) {
            log.debug("设置告警配置指令目前不支持{}型号", machineTypeId);
            return;
        }

        String controlName = terControl.getControlName();
        // 移除结尾的#号
        String controlParam = controlName.replace(PackageConstant.CONTROL_END, "");
        String[] split = controlParam.split(PackageConstant.CONTROL_DELIMITER);

        if (split.length < 2) {
            log.error("<<<<<[下发设置告警配置指令]参数错误,imei={},com={}", imei, controlName);
            return;
        }

        String alarmType = split[0];
        int value = Integer.parseInt(split[1]);

        ByteBuf bytebuf = Unpooled.buffer();
        int paramCount = 0;

        if (PackageConstant.LOW_BATTERY_ALARM_CONFIG_PREFIX.equalsIgnoreCase(alarmType)) {
            // 低电报警：参数ID 0xF102
            // 支持设备：CZ01, CZ02, iZ01, iZ02
            bytebuf.writeByte(1);  // 参数总数
            //bytebuf.writeByte(1);  // 包参数个数（JT808-2011有此项）
            bytebuf.writeBytes(BitOperator.integerTo4Bytes(0xF102));  // 参数ID
            bytebuf.writeByte(1);  // 参数长度
            bytebuf.writeByte(value);  // 参数值：0-关，1-开
            paramCount = 1;
        } else if (PackageConstant.VIBRATION_ALARM_CONFIG_PREFIX.equalsIgnoreCase(alarmType)) {
            // 震动报警
            // 支持设备：CZ01, CZ02, iZ01, iZ02
            // 参数ID 0xF112：设置震动报警值n（0关 其他为震动报警阀值）
            bytebuf.writeByte(1);  // 参数总数
            //bytebuf.writeByte(1);  // 包参数个数
            bytebuf.writeBytes(BitOperator.integerTo4Bytes(0xF112));  // 参数ID
            bytebuf.writeByte(1);  // 参数长度
            bytebuf.writeByte(value);  // 参数值：0-关闭，其他为震动报警阈值
            paramCount = 1;
        } else {
            log.error("<<<<<[下发设置告警配置指令]未知的告警类型,imei={},com={}", imei, controlName);
            return;
        }

        if (paramCount == 0) {
            log.error("<<<<<[下发设置告警配置指令]未生成参数,imei={},com={}", imei, controlName);
            return;
        }

        byte[] msg = ByteBufUtil.getBytes(bytebuf);
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.SET_CONFIG_COMM));
        Boolean webCmd = terControl.getWebCmd();
        boolean success = sendCmdDown(terControl, mqMsg, downFlowId, msg, Objects.isNull(webCmd) || webCmd);
        log.info("<<<<<[下发设置告警配置指令{}],imei={},data={},com={}", success, imei, HexStringUtils.toHexString(msg), controlName);
    }


    /**
     * 设置终端心跳发送间隔，单位为s
     */
    public void heartBeatInternal(TerControl terControl, MqMsg mqMsg, Channel channel, Long downFlowId) throws Exception {
        Integer machineTypeId = terminalService.getTypeByImei(terControl.getImei()).getMachineTypeId();
        if (!MachineTypeEnum.V7.equalByMachineId(machineTypeId)) {
            log.debug("设置终端心跳发送间隔指令目前不支持{}型号", machineTypeId);
            return;
        }
        String controlName = terControl.getControlName();
        String[] split = controlName.replace(CONTROL_END, "").split(CONTROL_DELIMITER);
        byte[] controlNameArr = split[1].getBytes(PacketShare.STRING_GBK);
        int length = controlNameArr.length;
        ByteBuf buffer = Unpooled.buffer()
                .writeByte(1)
                .writeBytes(BitOperator.integerTo4Bytes(TerminalParamConstant.HEART_BEAT_INTERNAL))
                .writeByte(controlNameArr.length)
                .writeBytes(controlNameArr);
        byte[] msg = ByteBufUtil.getBytes(buffer, 0, length);

        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.SET_CONFIG_COMM));
        Boolean webCmd = terControl.getWebCmd();
        boolean success = sendCmdDown(terControl, mqMsg, downFlowId, msg, Objects.isNull(webCmd) || webCmd);
        log.info("<<<<<[设置终端心跳发送间隔指令{}],data={},com={}", success, HexStringUtils.toHexString(msg), controlName);
    }

    /**
     * ftp上传指令
     * @param terControl 指令内容
     * @param mqMsg 消息原文
     * @param channel
     * @param downFlowId
     */
    public void ftpUploadMessage(TerControl terControl, MqMsg mqMsg, Channel channel, Long downFlowId) throws Exception {
        String controlParam = terControl.getControlParam();
        String[] split = controlParam.split(RECORD_DELIMITER);
        if (!"VIDEO".equals(split[0])) {
            return;
        }
        String channelId = split[1];
        String alarmIdentity = split[2];
        String mediaType = split[3];
        String codeRate = split[4];
        String taskCondition = split[5];
        // 储存地址为/test/qichen/日期/imei号/文件名/文件地址
        String ftpUploadPath = this.getPath(terControl.getImei(), channelId, terControl.getStartTime(), terControl.getEndTime());
        byte[] ipBytes = ftpUploadConfig.getIp().getBytes(StandardCharsets.UTF_8);
        byte[] userNameBytes = ftpUploadConfig.getUsername().getBytes(StandardCharsets.UTF_8);
        byte[] passwordBytes = ftpUploadConfig.getPassword().getBytes(StandardCharsets.UTF_8);
        byte[] pathBytes = ftpUploadPath.getBytes(StandardCharsets.UTF_8);
        ByteBuf bytebuf = Unpooled.buffer()
                // 服务器IP长度
                .writeByte(ipBytes.length)
                // 服务器IP
                .writeBytes(ipBytes)
                // 服务器FTP端口
                .writeShort(ftpUploadConfig.getPort())
                // 用户名长度
                .writeByte(userNameBytes.length)
                // 用户名
                .writeBytes(userNameBytes)
                // 密码长度
                .writeByte(passwordBytes.length)
                // 密码
                .writeBytes(passwordBytes)
                // 文件上传路径长度
                .writeByte(pathBytes.length)
                // 文件上传路径
                .writeBytes(pathBytes)
                // 逻辑通道号
                .writeByte(Integer.parseInt(channelId))
                // 开始时间
                .writeBytes(DateTimeUtil.getBytesByString(terControl.getStartTime()))
                // .writeBytes(DateTimeUtil.getBytesByString(DateTimeUtil.StringToDateTime("2024-06-20 14:58:15")))
                // 结束时间
                .writeBytes(DateTimeUtil.getBytesByString(terControl.getEndTime()))
                // .writeBytes(DateTimeUtil.getBytesByString(DateTimeUtil.StringToDateTime("2024-06-20 14:59:20")))
                // 报警标志
                .writeBytes(ByteBufUtil.decodeHexDump(alarmIdentity))
                // 音视频资源类型
                .writeByte(Integer.parseInt(mediaType))
                // 码流类型
                .writeByte(Integer.parseInt(codeRate))
                // 储存位置
                .writeByte(terControl.getMemorizerType())
                // 任务执行条件
                .writeByte(Integer.parseInt(taskCondition));
        // .writeByte(Integer.parseInt("255"));
        byte[] msg = ByteBufUtil.getBytes(bytebuf);
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.FILE_REQUEST_COMM));
        Boolean webCmd = terControl.getWebCmd();
        boolean success = sendCmdDown(terControl, mqMsg, downFlowId, msg, Objects.isNull(webCmd) || webCmd);
        log.info("<<<<<[下发视频文件上传指令{}],data={},com={}", success, HexStringUtils.toHexString(msg), terControl.getControlName());
    }

    private String getPath(String imei, String channelId, Date startTime, Date endTime) {
        String date = DateTimeUtil.getDate(startTime);
        String fileName = this.getFileName(channelId, startTime, endTime);
        return ftpUploadConfig.getBasePath() + (date != null ? date + "/" : "") + imei + (fileName != null ? "/" + fileName : "");
    }

    private String getFileName(String channelId, Date startTime, Date endTime) {
        String startDateTime = DateTimeUtil.getDateTime(startTime);
        String endDateTime = DateTimeUtil.getDateTime(endTime);
        if (StringUtil.isNotBlank(startDateTime) && StringUtil.isNotBlank(endDateTime)) {
            return "CH" + channelId + "-" + startDateTime + "-" + endDateTime;
        }
        return null;
    }

    /**
     * ftp取消指令
     * @param terControl
     * @param mqMsg
     * @param channel
     * @param downFlowId
     */
    private void ftpCancelMessage(TerControl terControl, MqMsg mqMsg, Channel channel, Long downFlowId) throws Exception {
        String[] split = terControl.getControlParam().split(CONTROL_COLON);
        if (!"downFlowId".equals(split[0])) {
            return;
        }
        String imei = terControl.getImei();
        int targetId = Integer.parseInt(split[1]);
        ByteBuf bytebuf = Unpooled.buffer()
                // 应答流水号
                .writeShort(targetId)
                // 上传控制
                .writeByte(PackageConstant.FTP_UPLOAD_CANCEL);
        byte[] msg = ByteBufUtil.getBytes(bytebuf);
        // 获得被取消的上传任务的流水号
        String serNo = redisService.get(RedisConstant.Order + imei + "." + targetId);
        log.debug("IMEI = {}, 获得被取消的上传任务的流水号:{}, 指令流水号为:{}", imei, serNo, targetId);
        // 存入该取消任务的redis中
        redisService.add(RedisConstant.Order_Video + imei + "." + downFlowId, serNo, RedisConstant.DownFlowIdSec);
        log.debug("IMEI = {}, 已将上传任务serNo存入redis键: {}", imei, RedisConstant.Order_Video + imei + "." + downFlowId);
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.FILE_UPLOAD_CONTROLLER_COMM));
        Boolean webCmd = terControl.getWebCmd();
        boolean success = sendCmdDown(terControl, mqMsg, downFlowId, msg, Objects.isNull(webCmd) || webCmd);
        log.info("<<<<<[下发取消视频文件上传指令{}],data={},com={}", success, HexStringUtils.toHexString(msg), terControl.getControlName());
    }

    /**
     *
     * @param imei
     * @return true:文本指令 false:非文本指令
     */
    private boolean textCommand(String imei) {
        Integer machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
        if (MachineTypeEnum.G430.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G440.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G710.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G611.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G511.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18LZ.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18LX.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18LQ.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S18LP.equalByMachineId(machineTypeId)
                || MachineTypeEnum.PD11.equalByMachineId(machineTypeId)
        ) {
            return true;
        }
        return false;
    }

    private void manualRecordingRequest(TerControl terControl, MqMsg mqMsg, Channel channel, Long downFlowId) throws Exception {
        String[] control = terControl.getControlName().split(",");
        Integer time = 10;
        if (control.length > 1){
            String timeStr = control[1].replace("#", "");
            time = Integer.valueOf(timeStr);
            if (time > 180){
                time = 180;
            }
            if(time<10){
                time = 10;
            }
        }
        byte[] msg = BitOperator.concatAll(Arrays.asList(
                // 录音时长;
                BitOperator.integerTo1Bytes(time),
                // SessionId
                BitOperator.longToBytes(downFlowId)
        ));
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.CMD_VOICE));
        sendCmdDown(terControl, mqMsg, downFlowId, msg);
        log.info("<<<<<[下发手动录音指令],data={},com={}", HexStringUtils.toHexString(msg), terControl.getControlName());
    }

    private void getLocation(TerControl terControl, MqMsg mqMsg, Channel channel, Long downFlowId) throws Exception {
        byte[] msg = new byte[0];
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.GET_LOCATION_COMM));
        sendCmdDown(terControl, mqMsg, downFlowId, msg);
        log.info("<<<<<[下发位置信息查询指令],data={},com={}", HexStringUtils.toHexString(msg), terControl.getControlName());
    }

    /**
     * 暂停回放音视频传输控制
     */
    @Deprecated
    private void playBackControlTypeController(TerControl terControl, MqMsg mqMsg, Channel channel, String controlName, Long downFlowId) throws Exception {

        String controlParam = terControl.getControlParam();
        VideoInfo videoInfo = JSON.parseObject(controlParam, VideoInfo.class);

        log.info("下发回放控制指令{}----{}",JSON.toJSONString(terControl),JSON.toJSONString(videoInfo));

        //回放音视频传输控制，关闭音视频传输
        byte[] msg = BitOperator.concatAll(
                BitOperator.integerTo1Bytes(videoInfo.getChannelNumber()),
                BitOperator.integerTo1Bytes(videoInfo.getControlType()),
                BitOperator.integerTo1Bytes(1),
                BCD8421Operater.stringBcd("000000000000")
        );
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.VIDEO_PLAYBACK_REQUEST_CONTROLLER));
        sendCmdDown(terControl, mqMsg, downFlowId, msg);
        log.info("<<<<<[下发远程暂停回放控制指令],data={},com={},msgId{}", HexStringUtils.toHexString(msg), controlName, terControl.getMsgIdForRTVS());
    }



    /**
     * 回放音视频传输控制
     */
    private void playBackController(TerControl terControl, MqMsg mqMsg, Channel channel, String controlName, Long downFlowId) throws Exception {

        String controlParam = terControl.getControlParam();
        VideoInfo videoInfo = JSON.parseObject(controlParam, VideoInfo.class);

        log.info("下发回放控制指令{}----{}",JSON.toJSONString(terControl),JSON.toJSONString(videoInfo));

        //回放音视频传输控制，关闭音视频传输
        byte[] msg = BitOperator.concatAll(
                BitOperator.integerTo1Bytes(videoInfo.getChannelNumber()),
                BitOperator.integerTo1Bytes(videoInfo.getControlType()),
                BitOperator.integerTo1Bytes(videoInfo.getFastForwardOrRewindMultiplier()),
                BCD8421Operater.stringBcd("000000000000")
        );
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.VIDEO_PLAYBACK_REQUEST_CONTROLLER));
        sendCmdDown(terControl, mqMsg, downFlowId, msg);
        log.info("<<<<<[下发远程回放控制指令],data={},com={},msgId{}", HexStringUtils.toHexString(msg), controlName, terControl.getMsgIdForRTVS());
    }



    /**
     * 实时音视频传输控制
     */
    private void realVideoController(TerControl terControl, MqMsg mqMsg, Channel channel, String controlName, Long downFlowId) throws Exception {

        String controlParam = terControl.getControlParam();
        VideoInfo videoInfo = JSON.parseObject(controlParam, VideoInfo.class);
        log.info("下发实时音视频传输控制{}---{}",JSON.toJSONString(terControl),JSON.toJSONString(videoInfo));

        int tag = 0;
        if (DeviceTagConstant.TWO_WAY_PUSH.equals(videoInfo.getTag().toString())){
            tag = 4;//关闭双向对讲
        }

        //实时音视频传输控制，关闭音视频传输
        byte[] msg = BitOperator.concatAll(
                BitOperator.integerTo1Bytes(videoInfo.getChannelNumber()),
                BitOperator.integerTo1Bytes(tag),
                BitOperator.integerTo1Bytes(0),
                BitOperator.integerTo1Bytes(1)
        );
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.REAL_VIDEO_CONTROLLER));
        sendCmdDown(terControl, mqMsg, downFlowId, msg);
        log.info("<<<<<[下发视频请求指令],data={},com={},msgId{}", HexStringUtils.toHexString(msg), controlName, channel.attr(PackageConstant.MSG_ID_ATTR_KEY));
    }


    /**
     * 实时视频请求
     */
    private void realVideoRequest(TerControl terControl, MqMsg mqMsg, Channel channel, String controlName, Long downFlowId) throws Exception {
        String controlParam = terControl.getControlParam();
        VideoInfo videoInfo = JSON.parseObject(controlParam, VideoInfo.class);
        log.info("下发实时视频请求参数{}----{}",JSON.toJSONString(terControl),JSON.toJSONString(videoInfo));
        int length = videoInfo.getVideoIp().length();
        String ipAddress = videoInfo.getVideoIp();
        Integer portTcp = videoInfo.getVideoPort();
        //V6S特殊处理：监听走音视频命令
        int machineTypeId = terminalService.getTypeByImei(terControl.getImei()).getMachineTypeId();
        if(MachineTypeEnum.V6S.equalByMachineId(machineTypeId) && videoInfo.getTag() == Integer.parseInt(DeviceTagConstant.ONE_WAY_PUSH)){
            videoInfo.setTag(Integer.parseInt(DeviceTagConstant.REAL_PUSH));
        }
        byte[] msg = BitOperator.concatAll(
                BitOperator.integerTo1Bytes(length),
                ipAddress.getBytes(PacketShare.STRING_GBK),
                BitOperator.integerTo2Bytes(portTcp),
                BitOperator.integerTo2Bytes(0),
                BitOperator.integerTo1Bytes(videoInfo.getChannelNumber()),
                BitOperator.integerTo1Bytes(videoInfo.getTag()),
                BitOperator.integerTo1Bytes(videoInfo.getSteamType())//0主码流，1子码流
        );
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.REAL_VIDEO));
        sendCmdDown(terControl, mqMsg, downFlowId, msg);
        log.info("<<<<<[下发视频请求指令],data={},com={},terControl{}}", HexStringUtils.toHexString(msg), controlName,JSON.toJSONString(terControl));
    }

    private void videoPlayBack(TerControl terControl, MqMsg mqMsg, Channel channel, String controlName, Long downFlowId) throws Exception {

        String controlParam = terControl.getControlParam();
        VideoInfo videoInfo = JSON.parseObject(controlParam, VideoInfo.class);
        log.info("下发回放请求参数{}----{}",JSON.toJSONString(terControl),JSON.toJSONString(videoInfo));

        int length = videoInfo.getVideoIp().length();
        String ipAddress = videoInfo.getVideoIp();
        Integer portTcp = videoInfo.getVideoPort();

        byte[] msg = BitOperator.concatAll(
                //服务器IP地址长度
                BitOperator.integerTo1Bytes(length),
                //服务器IP地址
                ipAddress.getBytes(PacketShare.STRING_GBK),
//                ipBytes,
                //服务器监听端口号(TCP)
                BitOperator.integerTo2Bytes(portTcp),
                //服务器监听端口号(UDP)
                BitOperator.integerTo2Bytes(0),
                //逻辑通道号(摄像头通道)
                BitOperator.integerTo1Bytes(videoInfo.getChannelNumber()),
                //音视频类型(0:音视频)
                BitOperator.integerTo1Bytes(0),
                //码流类型 1:主码流.2:子码流
                BitOperator.integerTo1Bytes(videoInfo.getSteamType()),
                //存储器类型 1：主存储器
                BitOperator.integerTo1Bytes(terControl.getMemorizerType()),
                // 这里本身考虑使用videoInfo.getControlType()进行统一
                // 但是历史已经定义好的字段名称一是要兼容app端旧版本入参，二是要防止和terControl原定义的controlType字段含义冲突
                //回放方式
                BitOperator.integerTo1Bytes(terControl.getPlayBackWay()),
                //快进或快退倍速
                BitOperator.integerTo1Bytes(terControl.getFastForwardOrRewindMultiplier()),
                //开始时间
                BCD8421Operater.stringBcd(DateTimeUtil.dateToBcdUTCTime(terControl.getStartTime())),
                //结束时间
                BCD8421Operater.stringBcd(DateTimeUtil.dateToBcdUTCTime(terControl.getEndTime()))
        );
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.VIDEO_PLAYBACK_REQUEST));
        sendCmdDown(terControl, mqMsg, downFlowId, msg);
        log.info("<<<<<[下发指令],data={},com={}", HexStringUtils.toHexString(msg), controlName);
    }

    private void selectVideoList(TerControl terControl, MqMsg mqMsg, Channel channel, String controlName, Long downFlowId) throws Exception {

        Integer machineTypeId = terminalService.getTypeByImei(terControl.getImei()).getMachineTypeId();
        boolean machineType = MachineTypeEnum.V6.equalByMachineId(machineTypeId)
                || MachineTypeEnum.V6S.equalByMachineId(machineTypeId)
                || MachineTypeEnum.V7.equalByMachineId(machineTypeId)
                || MachineTypeEnum.V7PRO.equalByMachineId(machineTypeId)
                || MachineTypeEnum.V6PRO.equalByMachineId(machineTypeId)
                || MachineTypeEnum.V8PRO.equalByMachineId(machineTypeId)
                || MachineTypeEnum.V8.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CVA1.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CVA2.equalByMachineId(machineTypeId)
                || MachineTypeEnum.V5Pro.equalByMachineId(machineTypeId)
                || MachineTypeEnum.V5.equalByMachineId(machineTypeId)
                ;

        //V6
        if (machineType){
            videoListToV6(terControl, mqMsg, channel, controlName, downFlowId);
        }else {
            // 2025-09-22改动：经硬件确认，V5型号已不走该逻辑处理
            videoListToV5(terControl, mqMsg, channel, controlName, downFlowId);
        }

    }

    private void videoListToV6(TerControl terControl, MqMsg mqMsg, Channel channel, String controlName, Long downFlowId) throws Exception {

        byte[] msg = BitOperator.concatAll(
                //逻辑通道号
                BitOperator.integerTo1Bytes(0),//所有通道
                //开始时间
                BCD8421Operater.stringBcd(DateTimeUtil.dateToBcdUTCTime(terControl.getStartTime())),
                //结束时间
                BCD8421Operater.stringBcd(DateTimeUtil.dateToBcdUTCTime(terControl.getEndTime())),
                //报警类型 gh10不解析，传0 64bits
                BitOperator.integerTo4Bytes(0),
                BitOperator.integerTo4Bytes(0),
                //音视频资源类型 gh10不解析，传0
                BitOperator.integerTo1Bytes(0),
                //码流类型
                BitOperator.integerTo1Bytes(1),
                //存储器类型
                BitOperator.integerTo1Bytes(1)
        );
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.VIDEO_LIST_REQUEST_V6));
        sendCmdDown(terControl, mqMsg, downFlowId, msg);
        log.info("<<<<<[下发回放列表指令],data={},com={}", HexStringUtils.toHexString(msg), controlName);
    }


    /**
     * @deprecated 硬件产品改动：V5型号统一走videoListToV6()处理逻辑，所以该方法废弃
     * {@link com.swd.ljdw.protocol.protoJT808OBD2.server.MsgProcessServiceImpl#videoListToV6(TerControl, MqMsg, Channel, String, Long)}
     */
    @Deprecated
    private void videoListToV5(TerControl terControl, MqMsg mqMsg, Channel channel, String controlName, Long downFlowId) throws Exception {
        byte[] ipBytes = config.getIp().getBytes(StandardCharsets.UTF_8);
        int length = ipBytes.length;
        byte[] msg = BitOperator.concatAll(
                //服务器IP地址长度
                BitOperator.integerTo1Bytes(length),
                //服务器IP地址
                //ipAddress.getBytes(PacketShare.STRING_GBK),
                ipBytes,
                //服务器监听端口号(TCP)
                BitOperator.integerTo2Bytes(config.getPort()),
                //服务器监听端口号(UDP)
                BitOperator.integerTo2Bytes(0),
                //逻辑通道号
                BitOperator.integerTo1Bytes(1),
                //开始时间
                BCD8421Operater.stringBcd(DateTimeUtil.dateToBcdUTCTime(terControl.getStartTime())),
                //结束时间
                BCD8421Operater.stringBcd(DateTimeUtil.dateToBcdUTCTime(terControl.getEndTime())),
                //报警类型 gh10不解析，传0 64bits
                BitOperator.integerTo4Bytes(0),
                BitOperator.integerTo4Bytes(0),
                //音视频资源类型 gh10不解析，传0
                BitOperator.integerTo1Bytes(0),
                //码流类型
                BitOperator.integerTo1Bytes(1),
                //存储器类型 gh10不解析，传0
                BitOperator.integerTo1Bytes(0)
        );
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.VIDEO_LIST_REQUEST_V6));
        sendCmdDown(terControl, mqMsg, downFlowId, msg);
        log.info("<<<<<[下发回放列表指令],data={},com={}", HexStringUtils.toHexString(msg), controlName);
    }

    private void captureControl(TerControl terControl, MqMsg mqMsg, Channel channel, String controlName, Long downFlowId) throws Exception {
        //int length = PackageConstant.IP_ADDRESS.length();
        //String ipAddress = PackageConstant.IP_ADDRESS;
        //String portUdp = PackageConstant.PORT_UDP;
        //String portTcp = PackageConstant.PORT_TCP;
        byte[] ipBytes = config.getIp().getBytes(StandardCharsets.UTF_8);
        int length = ipBytes.length;
        byte[] msg = BitOperator.concatAll(
                //服务器IP地址长度
                BitOperator.integerTo1Bytes(length),
                //服务器IP地址
                ipBytes,
                //服务器监听端口号(TCP)
                BitOperator.integerTo2Bytes(config.getPort()),
                //服务器监听端口号(UDP)
                BitOperator.integerTo2Bytes(0),
                //通道 ID
                BitOperator.integerTo1Bytes(1),
                //拍摄命令
                BitOperator.integerTo2Bytes(1),
                //拍照间隔
                BitOperator.integerTo2Bytes(0),
                //分辨率
                new byte[]{(byte) 0x04},
                //图像/视频质量
                BitOperator.integerTo1Bytes(1)
        );
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.TEXT_MSG_CAPTURE_COMM));
        sendCmdDown(terControl, mqMsg, downFlowId, msg);
        log.info("<<<<<[下发指令],data={},com={}", HexStringUtils.toHexString(msg), controlName);
    }

    private void captureControl_808(TerControl terControl, MqMsg mqMsg, Channel channel, String controlName, Long downFlowId) throws Exception {
        //获取通道号
        String[] split = controlName.split(":");
        byte[] msg = BitOperator.concatAll(
                BitOperator.integerTo1Bytes(Integer.valueOf(split[1])),
                //拍摄命令 0x00~0x25：主机使用摄像头通道进行拍照 0x64：控制ADAS拍照 0x65：控制DSM拍照
                BitOperator.integerTo2Bytes(1),
                //拍照间隔 0 表示停止拍摄。0xFFFF 表示录像。其他表示拍照张数，仅主机拍照时有效
                BitOperator.integerTo2Bytes(0),
                //保存标志 1：保存 0：实时上传
                BitOperator.integerTo1Bytes(0),
                //分辨率 0x01:320*240 0x02:640*480 0x03:800*600 0x04:1024*768 0x05:176*144，[Qcif] 0x06:352*288，[Cif] 0x07:704*288，[HALF D1] 0x08:704*576，[D1]
                new byte[]{(byte) 0x06},
                //图像/视频质量 1-10，1 代表质量损失最下，10 表示压缩比例最大，仅主机拍照时有效
                BitOperator.integerTo1Bytes(1),
                //亮度 0-255，仅主机拍照时有效
                BitOperator.integerTo1Bytes(128),
                //对比度 0-127，仅主机拍照时有效
                BitOperator.integerTo1Bytes(64),
                //饱和度 0-127，仅主机拍照时有效
                BitOperator.integerTo1Bytes(64),
                //色度 0-255，仅主机拍照时有效
                BitOperator.integerTo1Bytes(128)
        );
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.TEXT_MSG_CAPTURE_COMM_808));
        sendCmdDown(terControl, mqMsg, downFlowId, msg);
        log.info("<<<<<[下发指令],data={},com={}", HexStringUtils.toHexString(msg), controlName);
    }

    private void attachRequest(TerControl terControl, MqMsg mqMsg, Channel channel, Long downFlowId) throws Exception {
        String controlName = terControl.getControlName();
        String[] split = controlName.split(ESCAPE_PREFIX + PackageConstant.ATTACH_REQUEST_DELIMITER);
        String alarmIdentity = split[1];
        String attachId = split[2];
        byte[] ipBytes = config.getIp().getBytes(StandardCharsets.UTF_8);
        ByteBuf bytebuf = Unpooled.buffer()
                // 服务器IP长度
                .writeByte(ipBytes.length)
                // 服务器IP
                .writeBytes(ipBytes)
                // 服务器TCP端口
                .writeShort(config.getPort())
                // 服务器UDP端口
                .writeShort(UNSUPPORT_PORT)
                // 报警标识号
                .writeBytes(ByteBufUtil.decodeHexDump(alarmIdentity))
                // 报警编号（平台使用了附件批次号）
                .writeBytes(attachId.getBytes(StandardCharsets.UTF_8))
                // 保留
                .writeZero(RESERVED_LENGTH);
        byte[] msg = ByteBufUtil.getBytes(bytebuf);
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.ATTACH_REQUEST_COMM));
        Boolean webCmd = terControl.getWebCmd();
        sendCmdDown(terControl, mqMsg, downFlowId, msg, Objects.isNull(webCmd) || webCmd);
        log.info("<<<<<[下发附件上传指令],data={},com={}", HexStringUtils.toHexString(msg), controlName);
    }

    private void autoRecord(TerControl terControl, MqMsg mqMsg, Channel channel, Long downFlowId) throws Exception {
        String controlName = terControl.getControlName();
        String[] split = controlName.split(PackageConstant.RECORD_DELIMITER);
        ByteBuf bytebuf = Unpooled.buffer()
                .writeByte(ControlSubCommand.CONTROL_COMM_AUTO_RECORD.getId())
                .writeShort(Integer.parseInt(split[2]));
        byte[] msg = ByteBufUtil.getBytes(bytebuf);
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.CONTROL_COMM));
        Boolean webCmd = terControl.getWebCmd();
        sendCmdDown(terControl, mqMsg, downFlowId, msg, Objects.isNull(webCmd) || webCmd);
        log.info("<<<<<[下发自动录音指令],data={},com={}", HexStringUtils.toHexString(msg), controlName);
    }

    private void voiceControlRecord(TerControl terControl, MqMsg mqMsg, Channel channel, Long downFlowId) throws Exception {
        String controlName = terControl.getControlName();
        String[] split = controlName.replace(PackageConstant.RECORD_END, "").split(PackageConstant.RECORD_DELIMITER);
        ByteBuf bytebuf = Unpooled.buffer()
                .writeByte(ControlSubCommand.CONTROL_COMM_VOICE_CONTROL_RECORD.getId());
        if (split.length>1) {
            bytebuf.writeByte(Switch.valueOf(split[1]).getCode());
        }
        byte[] msg = ByteBufUtil.getBytes(bytebuf);
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.CONTROL_COMM));
        Boolean webCmd = terControl.getWebCmd();
        sendCmdDown(terControl, mqMsg, downFlowId, msg, Objects.isNull(webCmd) || webCmd);
        log.info("<<<<<[下发声控录音指令],data={},com={}", HexStringUtils.toHexString(msg), controlName);
        redisService.add(RedisConstant.OrderControl+terControl.getImei()+"."+downFlowId, terControl.getControlName(), RedisConstant.DownFlowIdSec);
    }

    private void multimediaUploadResponse(TerControl terControl, MqMsg mqMsg, Channel channel, Long downFlowId) throws Exception {
        final int supplementIdStartIndex = 2;
        String controlName = terControl.getControlName();
        String[] split = controlName.split(PackageConstant.CONTROL_DELIMITER);
        ByteBuf bytebuf = Unpooled.buffer()
                .writeInt(Integer.parseInt(split[1]));
        int count = split.length - supplementIdStartIndex;
        bytebuf.writeByte(count);
        if (count > 0) {
            for (int index = supplementIdStartIndex; index < split.length; index++) {
                bytebuf.writeShort(Short.parseShort(split[index]));
            }
        }
        byte[] msg = ByteBufUtil.getBytes(bytebuf);
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.MULTIMEDIA_UPLOAD_RESPONSE_COMM));
        Boolean webCmd = terControl.getWebCmd();
        sendCmdDown(terControl, mqMsg, downFlowId, msg, Objects.isNull(webCmd) || webCmd);
        log.info("<<<<<[多媒体数据上传结果],data={},com={}", HexStringUtils.toHexString(msg), controlName);
    }

    private void ensureSosMessage(TerControl terControl, MqMsg mqMsg, Channel channel, String controlName, Long downFlowId) throws Exception {
        byte[] msg = BitOperator.concatAll(
                //报警消息流水号：需人工确认的报警消息流水号，0 表示该报警类型所有消息
                BitOperator.integerTo2Bytes(0),
                //人工确认报警类型 1：确认紧急报警；
                BitOperator.integerTo4Bytes(1)
        );
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.ENSURE_SOS_MESSAGE_COMM));
        sendCmdDown(terControl, mqMsg, downFlowId, msg, false);
        log.info("<<<<<[下发指令],data={},com={}", HexStringUtils.toHexString(msg), controlName);
    }

    private boolean checkRemoteState(String imei) {
        int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
        if (MachineTypeEnum.G431.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G481X.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G481Z.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G481D.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G432.equalByMachineId(machineTypeId)) {
            String remoteOfflineStatus = terminalService.getTerRemoteOfflineStatus(imei);
            log.debug("G431缓存远程关机状态，imei={}，remoteOfflineStatus={}", imei, remoteOfflineStatus);

            if (StringUtil.isNotBlank(remoteOfflineStatus) && RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES.equals(remoteOfflineStatus)) {
                log.debug("G431缓存处于远程关机状态，imei={}，remoteOfflineStatus={}", imei, remoteOfflineStatus);
                return false;
            }
        }
        return true;
    }


    enum Switch {
        /** 关 */
        OFF(false,0x00),
        /** 开 */
        ON(true,0x01);

        private final boolean isOn;
        private final int code;

        Switch(boolean isOn, int code) {
            this.isOn = isOn;
            this.code = code;
        }

        public boolean isOn() {
            return isOn;
        }

        public int getCode() {
            return code;
        }
    }
}
