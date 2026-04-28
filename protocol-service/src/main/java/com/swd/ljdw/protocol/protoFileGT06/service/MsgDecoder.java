package com.swd.ljdw.protocol.protoFileGT06.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoFileGT06.common.PackageConstant;
import com.swd.ljdw.protocol.protoFileGT06.common.VoiceConstant;
import com.swd.ljdw.protocol.protoFileGT06.entity.MsgHeader;
import com.swd.ljdw.protocol.protoFileGT06.entity.PackageData;
import com.swd.ljdw.protocol.protoFileGT06.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoFileGT06.entity.request.TerminalReplyMsg;
import com.swd.ljdw.protocol.protoFileGT06.entity.request.Tr11VoiceAttachInfo;
import com.swd.ljdw.protocol.protoFileGT06.entity.request.VoiceMsg;
import com.swd.ljdw.protocol.service.EhcacheService;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.util.BCD8421Operater;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.HexStringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Slf4j
@Component("msgDecoderFileGT06")
public class MsgDecoder extends MsgDecoderBase {

    @Autowired
    private RedisService redisService;
    @Autowired
    private EhcacheService ehcacheService;
    public PackageData parsePackageData(byte[] data, Integer startCode) {

        //以0x78开头
        if (startCode == PackageConstant.START_CODE[0]) {
            //1.消息头
            MsgHeader msgHeader = parseMsgHeader78(data);
            int msgId = msgHeader.getMsgId();
            if (msgId != 0x15) { //协议号是15的不进行检验
                //校验码
                int checksumInpkg = parseIntFromBytes(data, data.length - 2, 2);
                int calculatedChecksum = BitOperator.getChecksumCRC16(data, 0, data.length - 3);
                if (checksumInpkg != calculatedChecksum) {
                    log.warn("检验码不一致,pkg:{},calculated:{}", checksumInpkg, calculatedChecksum);
                    return null;
                }
            }
            PackageData pkg = new PackageData();
            pkg.setMsgHeader(msgHeader);
            //2.消息体
            int msgBodyByteStartIndex = 2;
            int trimLen = 5;
            int contentLen = msgHeader.getMsgBodyLength() - trimLen;

            //消息流水号
            msgHeader.setFlowId(parseIntFromBytes(data, 2 + contentLen, 2));
            byte[] tmp = new byte[contentLen];
            System.arraycopy(data, msgBodyByteStartIndex, tmp, 0, contentLen);
            pkg.setMsgBodyBytes(tmp);
            return pkg;

            //以79开头	不进行CRC校验
        } else if (startCode == PackageConstant.START_CODE_EX[0]) {
            //校验码
            log.debug("以79开头的：{}", startCode);
            PackageData pkg = new PackageData();

            //1.消息头
            MsgHeader msgHeader = parseEX_MsgHeader79(data);
            pkg.setMsgHeader(msgHeader);
            //2.消息体
            int msgBodyByteStartIndex = 3;
            int trimLen = 5;
            int contentLen = msgHeader.getMsgBodyLength() - trimLen;

            //消息流水号
            msgHeader.setFlowId(parseIntFromBytes(data, 3 + contentLen, 2));
            byte[] tmp = new byte[contentLen];
            System.arraycopy(data, msgBodyByteStartIndex, tmp, 0, contentLen);
            pkg.setMsgBodyBytes(tmp);
            return pkg;
        }
        return null;
    }

    //0x78 0x78开头
    private MsgHeader parseMsgHeader78(byte[] data) {
        MsgHeader msgHeader = new MsgHeader();
        //包长度
        msgHeader.setMsgBodyLength(parseIntFromBytes(data, 0, 1));
        //消息ID（协议号）
        msgHeader.setMsgId(parseIntFromBytes(data, 1, 1));
        return msgHeader;
    }

    //0x79 0x79开头
    public MsgHeader parseEX_MsgHeader79(byte[] data) {
        MsgHeader msgHeader = new MsgHeader();
        //包长度
        msgHeader.setMsgBodyLength(parseIntFromBytes(data, 0, 2));
        //协议号，消息ID
        msgHeader.setMsgId(parseIntFromBytes(data, 2, 1));
        return msgHeader;
    }


    /**
     * 登录消息内容
     */
    public LoginMsg toLoginMsg(PackageData packageData) {
        LoginMsg msg = new LoginMsg();
        msg.setPackageData(packageData);
        byte[] data = packageData.getMsgBodyBytes();

        String imei = String.format("%015d", Long.valueOf(HexStringUtils.toHexString(getByteRange(data, 0, 8))));
        msg.setImei(imei);
        return msg;
    }

    /**
     * 解析录音包 以[0x79 0x79]开头的 协议号为0x8D
     */
    public VoiceMsg toTerminalVoiceMsg8D(PackageData packageData, Terminal ter) {
        VoiceMsg voice = new VoiceMsg();
        voice.setPackageData(packageData);
        // 默认非首包、尾包。固定包数量和序列号，以兼容此方式上传录音，虽后续会告警但不影响流程，重构进行修改
        voice.setPackageCount(3);
        voice.setVoiceSeqId(2);
        byte[] data = packageData.getMsgBodyBytes();
        int fileType = parseIntFromBytes(data, 0, 1);//文件类型
        int fileLength = parseIntFromBytes(data, 1, 4);//文件传输总长度
        int checkType = parseIntFromBytes(data, 5, 1);//文件错误校验类型
        int checkLength = checkType == 0 ? 2 : 16;//文件错误校验
        int fileOffset = parseIntFromBytes(data, 6 + checkLength, 4);//开始位置
        int chunkFileLength = parseIntFromBytes(data, 10 + checkLength, 2);//当前内容长度
        if (fileOffset == 0) {
            // 首包
            voice.setVoiceSeqId(1);
        }
        if (fileLength == fileOffset + chunkFileLength) {
            // 尾包
            voice.setPackageCount(voice.getVoiceSeqId());
        }
        byte[] tmp = new byte[chunkFileLength];
        System.arraycopy(data, 12 + checkLength, tmp, 0, chunkFileLength);
        voice.setVoiceContent(tmp);//内容
        voice.setVoiceQuality(fileType == 4 ? 1 : 0);//4为高清录音 4是wav格式
        String imei = packageData.getSession().getImei();
        if (MachineTypeEnum.TR11.equalByMachineId(ter.getMachineTypeId())){
            if (fileType == 4 || fileType == 5){
                // 录音开始时间
                byte[] startVoiceTimeBytes = BitOperator.getByteRange(data, 12 + checkLength + chunkFileLength, 6);
                String voiceStartTime = DateTimeUtil.bcdStringToDateStr(BCD8421Operater.bcdString(startVoiceTimeBytes));
                voice.setVoiceStartTime(voiceStartTime);
                log.info("imei:{},录音包时间：{}，bytes：{}，",imei,voiceStartTime,HexStringUtils.splitHexString(startVoiceTimeBytes));
                // 录音附加信息
                byte[] voiceAttrInfo = BitOperator.getByteRange(data, 12 + checkLength + chunkFileLength + 6, 18);
                // 录音模式
                int voiceMode = BitOperator.oneByteToInteger(voiceAttrInfo[0]);
                // 会话ID
                byte[] sessionIdBytes = BitOperator.getByteRange(voiceAttrInfo, 1, 4);
                String sessionId = BCD8421Operater.bcdString(sessionIdBytes);
                // 会话包序号
                byte[] sessionPackSeqNumberBytes = BitOperator.getByteRange(voiceAttrInfo, 5, 2);
                String sessionPackSeqNumber = BCD8421Operater.bcdString(sessionPackSeqNumberBytes);
                sessionPackSeqNumber = StrUtil.removePrefix(sessionPackSeqNumber, "0");
                // 会话总包数
                byte[] sessionPackTotalBytes = BitOperator.getByteRange(voiceAttrInfo, 7, 2);
                String sessionPackTotal = BCD8421Operater.bcdString(sessionPackTotalBytes);
                sessionPackTotal = StrUtil.removePrefix(sessionPackTotal, "0");
                // 会话包属性
                int sessionPackInfo = BitOperator.oneByteToInteger(voiceAttrInfo[9]);
                // 平台唯一id
                byte[] platformIdBytes = BitOperator.getByteRange(voiceAttrInfo, 10, 8);

                long platformId = BitOperator.byteToLong(platformIdBytes);
                Tr11VoiceAttachInfo tr11VoiceAttachInfo = Tr11VoiceAttachInfo.builder()
                        .voiceMode(voiceMode)
                        .fileType(fileType)
                        .sessionId(sessionId)
                        .sessionPackSeqNumber(sessionPackSeqNumber)
                        .sessionPackTotal(sessionPackTotal)
                        .sessionPackInfo(sessionPackInfo)
                        .voiceStartTime(voiceStartTime)
                        .platformId(platformId).build();
                String voiceAttachInfo = JSONObject.toJSONString(tr11VoiceAttachInfo);
                voice.setVoiceExtObj(voiceAttachInfo);
                log.info("imei:{},解析录音附属信息：{}",imei,voiceAttachInfo);
                updateMergeVoiceEvenTime(imei);
            }
        }
        log.debug("imei:{},文件总长度：{}，传输分割开始位置字节数：{}，当前内容长度：{},data:{}",imei,fileLength,fileOffset,chunkFileLength,HexStringUtils.splitHexString(packageData.getOriginalBytes()));
        return voice;
    }
    private void updateMergeVoiceEvenTime(String imei) {
        // 当前时间
        long curVoiceTimeLong = DateUtil.parse(DateTimeUtil.getUTCNowTime()).getTime();
        // 合并时间
        long mergeTime = curVoiceTimeLong + VoiceConstant.AUTO_MERGE_VOICE_TIME * 60 * 1000;

        String voiceMergeTimeLocalCacheKey = String.format(RedisConstant.VOICE_MERGE_TIME_KEY, imei);

        Long beforeVoiceTimeLong = null;
        Object voiceMergeTimeObj = ehcacheService.get(voiceMergeTimeLocalCacheKey);
        if (Objects.isNull(voiceMergeTimeObj)){
            Double beforeVoiceTimeDouble = redisService.zScore(RedisConstant.VOICE_MERGE_ZSET, imei);
            if (Objects.nonNull(beforeVoiceTimeDouble)){
                beforeVoiceTimeLong = beforeVoiceTimeDouble.longValue();
                ehcacheService.put(voiceMergeTimeLocalCacheKey, beforeVoiceTimeLong);
            }
            log.info("录音合并设备：{} 读取【redis】合并触发时间{}，beforeVoiceTimeDouble：{}", imei, curVoiceTimeLong, beforeVoiceTimeDouble);
        } else {
            beforeVoiceTimeLong = (Long) voiceMergeTimeObj;
        }

        long difference = 0;
        if (Objects.nonNull(beforeVoiceTimeLong)){
            difference = mergeTime - beforeVoiceTimeLong;
        }

        if (difference > 30000 || Objects.isNull(beforeVoiceTimeLong)){
            //更新录音合并时间
            redisService.zadd(RedisConstant.VOICE_MERGE_ZSET, imei, mergeTime);
            ehcacheService.put(voiceMergeTimeLocalCacheKey, mergeTime);
            log.info("录音合并设备：{} 【更新】合并触发时间，voiceTime：{}，mergeTime：{}", imei, curVoiceTimeLong, mergeTime);
        }
    }
    //解析终端回复
    public TerminalReplyMsg toTerminalReplyMsg15(PackageData packageData) {
        TerminalReplyMsg msg = new TerminalReplyMsg();
        msg.setPkgData(packageData);
        byte[] data = packageData.getMsgBodyBytes();
        msg.setMsgId(parseIntFromBytes(data, 0, 1));
        msg.setDownFlowId(parseIntFromBytes(data, 1, 4));
        msg.setResult(parseASCLLStringFromBytes(data, 5, data.length - 5));
        return msg;
    }
    /**解析录音包 以[0x79 0x79]开头的 协议号为0x8D */
    public VoiceMsg toTerminalVoceMsg8F(PackageData packageData) {
        VoiceMsg voice = new VoiceMsg();
        voice.setPackageData(packageData);
        byte[] data = packageData.getMsgBodyBytes();
        //录音包序列号
        int voiceSeqId = parseIntFromBytes(data, 7, 2);
        //获取总包数
        int pkgCnt = parseIntFromBytes(data, 5, 2);
        voice.setPackageCount(pkgCnt);
        voice.setVoiceSeqId(voiceSeqId);
        /**包长度*/
        int len = parseIntFromBytes(data, 9, 2);
        byte[] tmp = new byte[len];
        System.arraycopy(data, 11, tmp, 0, len);
        voice.setVoiceContent(tmp);
        return voice;
    }
}
