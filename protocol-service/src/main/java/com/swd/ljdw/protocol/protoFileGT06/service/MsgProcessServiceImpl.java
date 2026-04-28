/**
 *
 */
package com.swd.ljdw.protocol.protoFileGT06.service;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.*;
import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.pojo.Voice;
import com.swd.ljdw.protocol.protoFileGT06.common.PackageConstant;
import com.swd.ljdw.protocol.protoFileGT06.common.VoiceConstant;
import com.swd.ljdw.protocol.protoFileGT06.entity.MsgHeader;
import com.swd.ljdw.protocol.protoFileGT06.entity.PackageData;
import com.swd.ljdw.protocol.protoFileGT06.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoFileGT06.entity.request.TerminalReplyMsg;
import com.swd.ljdw.protocol.protoFileGT06.entity.request.VoiceMsg;
import com.swd.ljdw.protocol.service.*;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.HexStringUtils;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.AttributeKey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import static com.swd.ljdw.protocol.util.BitOperator.parseIntFromBytes;

@Slf4j
@Service("msgProcessServiceFileGT06")
public class MsgProcessServiceImpl extends MsgProcessServiceBase implements MsgProcessService {
    public static final String IMEI_KEY = "IMEI";
    public static final AttributeKey<String> IMEI_ATTR_KEY = AttributeKey.valueOf(IMEI_KEY);
    public static final String VOICE_FILE_COUNT = "VOICE_FILE_COUNT";
    public static final AttributeKey<AtomicLong> BIG_VOICE_FILE_COUNT = AttributeKey.valueOf(VOICE_FILE_COUNT);
    @Autowired
    private MsgDecoder msgDecoder;
    @Autowired
    private MsgEncoder msgEncoder;
    @Autowired
    private MQProducer mqProductService;
    @Autowired
    private SessionManageService sessionManageService;
    @Autowired
    private RedisService redisServie;
    @Autowired
    private TerminalService terminalService;
    @Autowired
    private EhcacheService ehcacheService;

    @Override
    public void processPackageData(PackageData pkg) {
        MsgHeader header = pkg.getMsgHeader();
        int msgId = header.getMsgId();
        int flowId = header.getFlowId();
        String imei = pkg.getSession().getImei();
        //首次连接，登录包的session中无imei
        if (PackageConstant.CMD_LOGIN != msgId) {
            if (StringUtil.isBlank(imei)) {
                log.warn("非登录包，imei为空");
                return;
            }
            PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
            if (!isTerminalExist(imei)) {
                log.warn("平台未添加imei={}", imei);
                sessionManageService.delChannelById(pkg.getSession().getChannelId());
                return;
            }
        }
        if (PackageConstant.CMD_LOGIN == msgId) {
            //0x01 登录数据
            log.info(">>>>>>>>>[终端登录],imei={},orgin={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));

            try {
                ChannelHandlerContext ctx = pkg.getSession().getCtx();
                ctx.channel().attr(IMEI_ATTR_KEY).set(imei);
                LoginMsg msg = msgDecoder.toLoginMsg(pkg);
                //登录包中获取imei处理session。单独进行状态更新
                imei = msg.getImei();
                PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
                if (!isTerminalExist(imei)) {
                    log.warn("平台未添加imei={}", imei);
                    sessionManageService.delChannelById(pkg.getSession().getChannelId());
                    return;
                }
                pkg.getSession().setImei(imei);

                processLoginMsg(msg);
                log.debug("<<<<<<[终端登录]，imei={},flowId={},loginMsg={},orgin={}", imei, flowId, JSONObject.toJSONString(msg), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            } catch (Exception e) {
                log.error("<<<<<<[终端登录]处理错误,imei={},msgId={},package={}", imei, Integer.toHexString(msgId), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PackageConstant.CMD_VOICE_UPLOAD_EX == msgId) {
            Channel channel = pkg.getSession().getCtx().channel();
            InetSocketAddress socketAddress = (InetSocketAddress ) channel.remoteAddress();
            String hostAddress = socketAddress.getAddress().getHostAddress();
            // 录音信息0x8D
            log.info("<<<<<<<<[录音信息],ip:{},imei={}",hostAddress, imei);
            redisServie.add(RedisConstant.VOICE_RECORDING_KEY + imei, RedisConstant.VOICE_RECORDING);
            try {
                Terminal ter = terminalService.getTypeByImei(imei);
                if (MachineTypeEnum.R56LF.equalByMachineId(ter.getMachineTypeId())){
                    VoiceMsg msg = toTerminalVoceMsg8D(pkg);
                    msg.setImei(imei);
                    processVoiceMsg(msg);
                } else {
                    VoiceMsg msg = msgDecoder.toTerminalVoiceMsg8D(pkg,ter);
                    msg.setImei(imei);
                    processVoiceMsg(msg);
                }
                log.debug("<<<<<<<<[录音信息],imei={},data={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            } catch (Exception e) {
                log.error("<<<<<<<<<[录音信息]处理错误,imei={},msgId={},package={}", imei, Integer.toHexString(msgId), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PackageConstant.CMD_BIG_VOICE_UPLOAD_EX == msgId) {
            //录音信息0x8F
            log.info(">>>>>>>[大文件录音数据回传],imei={}", imei);
            redisServie.add(RedisConstant.VOICE_RECORDING_KEY + imei, RedisConstant.VOICE_RECORDING);
            try {
                Terminal ter = terminalService.getTypeByImei(imei);
                VoiceMsg msg = msgDecoder.toTerminalVoceMsg8F(pkg);
                msg.setImei(imei);
                msg.setPackageData(pkg);
                log.info("<<<<<<<<[大文件录音信息],VoiceSeqId={}，PackageCount：{} imei={}",msg.getVoiceSeqId(),msg.getPackageCount(),imei);
                if (MachineTypeEnum.R56LF.equalByMachineId(ter.getMachineTypeId())){
                    processVoiceMsg8F(msg);
                } else {
                processVoiceMsg(msg);
                }
                log.debug("<<<<<<<<[大文件录音信息],imei={},data={}",imei,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            } catch (Exception e) {
                log.error("<<<<<<<<<[大文件录音信息]处理错误,imei={},msgId={},package={}", imei,Integer.toHexString(msgId),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PackageConstant.CMD_STRING == msgId) {
            //0x15指令回复 回复终端
            log.info(">>>>>>>>>>[终端回复]-0x15,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                TerminalReplyMsg msg = msgDecoder.toTerminalReplyMsg15(pkg);
                msg.setImei(imei);
                processCmdReplyMsg(msg);
                // 检查是否需触发录音合并事件
                checkMergeVoiceRecoverCommand(msg,imei);
                log.debug("<<<<<<<<[终端回复],data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<<[终端回复]处理错误,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PackageConstant.CMD_STATUS==msgId) {
            Channel channel = pkg.getSession().getCtx().channel();
            InetSocketAddress socketAddress = (InetSocketAddress ) channel.remoteAddress();
            String hostAddress = socketAddress.getAddress().getHostAddress();
            //0x13  心跳包数据 状态信息
            log.info(">>>>>>>>[终端心跳],imei={},flowId={},ip:{},orgin={}", imei, flowId, hostAddress,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                byte[] bs = msgEncoder.encodeServerCommonRespMsg(pkg);
                sendClient(pkg.getSession(), bs);
                log.debug("<<<<<<<<<[终端心跳],imei={},flowId={}", imei, flowId);
            } catch (Exception e) {
                log.error("<<<<<<<[终端心跳]处理错误,imei={}, flowId={}, package={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else {
            log.debug("<<<<<<<<<未知指令={}，orgin={}", msgId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
        }

    }

    @Override
    public void processLoginMsg(LoginMsg msg) throws Exception {
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPackageData());
        log.debug("<<<<<<<<[登录包回复内容],imei={},data={}", msg.getImei(), HexStringUtils.splitHexString(bs));
        sendClient(msg.getPackageData().getSession(), bs);
    }


    @Override
    public void processVoiceMsg(VoiceMsg voiceMsg) throws Exception {
        String imei = voiceMsg.getImei();
        int voiceSeqId = voiceMsg.getVoiceSeqId();
        Voice voiceCache = CacheData.voiceCache.get(imei);
        Integer voiceIdentification = CacheData.voiceIdentification.get(imei);
        if(voiceSeqId==1) {
            if(voiceCache!=null) {
                log.warn("imei=[{}],录音数据首包，删除顺序异常内容", imei);
                CacheData.voiceCache.remove(imei);
            }
            if (voiceIdentification != null){
                log.warn("录音数据首包，删除顺序异常声音标识内容=[{}]=",voiceIdentification);
                CacheData.voiceIdentification.remove(imei);
            }
            voiceCache = new Voice();
            voiceCache.setImei(voiceMsg.getImei());
            voiceCache.setVoiceSeqId(voiceSeqId);
            voiceCache.setVoiceContent(voiceMsg.getVoiceContent());
            CacheData.voiceCache.put(imei, voiceCache);
        }else {
            if(voiceSeqId < voiceCache.getVoiceSeqId()) {
                log.warn("录音ID=[{}],数据包顺序异常[{}]大于[{}]",voiceMsg.getImei(),voiceSeqId,voiceCache.getVoiceSeqId());
            }
            voiceCache.setVoiceSeqId(voiceSeqId);
            voiceCache.setVoiceContent(BitOperator.concatAll(voiceCache.getVoiceContent(), voiceMsg.getVoiceContent()));
        }

        //log.info("十六进制内容=[{}]", HexStringUtils.splitHexString(voiceMsg.getVoiceContent()));
        log.info("{}录音子包顺序=[{}]", imei, voiceSeqId);
        if(voiceSeqId == voiceMsg.getPackageCount()) {
            log.debug("录音全部十六进制内容=[{}]", HexStringUtils.splitHexString(BitOperator.concatAll(voiceMsg.getVoiceContent())));
            String uuid = StringUtil.getUUID();
            String key = RedisConstant.GATEWAY_VOICE + voiceMsg.getImei() + "." + uuid;
            redisServie.addVoice(key, JSONObject.toJSONString(voiceCache.getVoiceContent()), RedisConstant.GATEWAY_VOICE_TIMEOUT);
            Voice voice = new Voice();
            voice.setVoiceId(uuid);
            voice.setImei(voiceMsg.getImei());
            voice.setRecTime(DateTimeUtil.getUTCNowTime());
            voice.setVoiceStartTime(voiceMsg.getVoiceStartTime());
            voice.setState(0);
            int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
            if (MachineTypeEnum.S16LD.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S16LX.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S16LZ.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S16LP.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S16LQ.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CD11.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CD12.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CD15.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CD17.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CD18.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.TR11.equalByMachineId(machineTypeId)){
                voice.setVoiceQuality(voiceMsg.getVoiceQuality());
            }else {
                voice.setVoiceQuality(0); //普通录音
            }

            //为空，代表所有的包都是空包，则该条录音全部都是空包。只要有声音1，则声音标识都不是空包
            Integer identification =  voiceIdentification == null ? 0 : voiceIdentification;
            log.info("录音声音标识=[{}]",identification);
            voice.setVoiceIdentification(identification);

            Terminal typeByImei = terminalService.getTypeByImei(imei);
            if (MachineTypeEnum.TR11.equalByMachineId(typeByImei.getMachineTypeId())){
                voice.setVoiceExtObj(voiceMsg.getVoiceExtObj());
                mqProductService.sendMergeVoiceMsg(voice);
                String voiceMergeTimeLocalCacheKey = String.format(RedisConstant.VOICE_MERGE_TIME_KEY, imei);
                ehcacheService.remove(voiceMergeTimeLocalCacheKey);
            } else {
                mqProductService.sendVoiceMsg(voice);
            }
            CacheData.voiceCache.remove(imei);
            CacheData.voiceIdentification.remove(imei);
        }

        if (MachineTypeEnum.R56LF.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())){
            byte[] bs = msgEncoder.encodeVoiceControlMsg8F(voiceMsg.getPackageData());
            log.debug("录音回复，imei={},bs={}", voiceMsg.getImei(), HexStringUtils.splitHexString(bs));
            sendClient(voiceMsg.getPackageData().getSession(), bs);
        }else {
            byte[] bs = msgEncoder.encodeVoiceControlMsg(voiceMsg.getPackageData());
            log.debug("录音回复，imei={},bs={}", voiceMsg.getImei(), HexStringUtils.splitHexString(bs));
            sendClient(voiceMsg.getPackageData().getSession(), bs);
        }

    }
    @Override
    protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {
        log.error("GT06大文件协议不支持下发指令（never reach）, mqMsg = {}", JSON.toJSONString(mqMsg));
    }

    @Override
    public void processCmdReplyMsg(TerminalReplyMsg msg)
            throws Exception {
        String imei = msg.getImei();
        String serNO = redisServie.get(RedisConstant.Order + imei + "." + msg.getDownFlowId());
        if (StringUtil.isBlank(serNO)) {
            log.warn("终端回复已超时:{}", JSONObject.toJSONString(msg, true));
            return;
        }
        JSONObject dataObject = new JSONObject();
        dataObject.put("imei", imei);
        dataObject.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
        dataObject.put("controlRspData", msg.getResult());
        mqProductService.sendCmdReplyMsg(dataObject, serNO);
    }

    /**
     * 处理R56L-F 8F录音文件
     * @param voiceMsg
     * @throws Exception
     */
    public void processVoiceMsg8F(VoiceMsg voiceMsg) throws Exception {
        String imei = voiceMsg.getImei();
        int voiceSeqId = voiceMsg.getVoiceSeqId();
        String voiceListKey = RedisConstant.REDIS_BIG_VOICE_LIST + imei;
        // 保存最新录音上报时间
        redisServie.zadd(RedisConstant.REDIS_BIG_VOICE_TIME,imei,System.currentTimeMillis());
        //Long voiceLen = redisServie.getListLength(voiceListKey);

        ChannelHandlerContext ctx = voiceMsg.getPackageData().getSession().getCtx();
        if (voiceSeqId == 1){
            if(Objects.isNull(ctx.channel().attr(BIG_VOICE_FILE_COUNT).get())){
                ctx.channel().attr(BIG_VOICE_FILE_COUNT).set(new AtomicLong(0L));
            }
        }
        AtomicLong atomicInteger = ctx.channel().attr(BIG_VOICE_FILE_COUNT).get();
        if (Objects.isNull(atomicInteger) || Objects.isNull(atomicInteger.get())){
            log.warn("imei:{},丢弃无用重复包",imei);
            // 移除redis录音list缓存
            redisServie.del(voiceListKey);
            return;
        }
        Long voiceLen = atomicInteger.get();
        // 如果是首包，判断缓存中是否有录音文件，如果有先保存缓存中的录音文件
        if(voiceSeqId==1 && voiceLen > 0) {
            Voice voice = saveAndGetVoiceFile(imei);
            log.warn("imei:{},保存历史未保存录音",imei);
            mqProductService.sendVoiceMsg(voice);
        }
        // 如果缓存list长度等于voiceSeqId代表已经保存过这个录音包了，所以直接丢弃
        if (voiceLen.equals(voiceSeqId) || voiceLen == voiceSeqId){
            log.warn("imei:{},voiceLen={},voiceSeqId={} 丢弃重复包",imei,voiceLen,voiceSeqId);
            byte[] bs = msgEncoder.encodeVoiceControlMsg8F(voiceMsg.getPackageData());
            log.debug("录音回复，imei={},bs={}", voiceMsg.getImei(), HexStringUtils.splitHexString(bs));
            sendClient(voiceMsg.getPackageData().getSession(), bs);
            return;
        }
        // 保存录音包
        redisServie.rightPush(voiceListKey,JSONObject.toJSONString(voiceMsg.getVoiceContent()));
        ctx.channel().attr(BIG_VOICE_FILE_COUNT).get().incrementAndGet();
        log.debug("录音包imei：{},voiceLen={},voiceSeqId={}",imei,voiceLen,voiceSeqId);

        if(voiceSeqId == voiceMsg.getPackageCount()) {
            log.debug("录音全部十六进制内容=[{}]", HexStringUtils.splitHexString(BitOperator.concatAll(voiceMsg.getVoiceContent())));
            Voice voice = saveAndGetVoiceFile(imei);
            log.warn("imei:{},保存完整保存录音",imei);
            mqProductService.sendVoiceMsg(voice);
            ctx.channel().attr(BIG_VOICE_FILE_COUNT).set(null);
        }
        byte[] bs = msgEncoder.encodeVoiceControlMsg8F(voiceMsg.getPackageData());
        log.debug("录音回复，imei={},bs={}", voiceMsg.getImei(), HexStringUtils.splitHexString(bs));
        sendClient(voiceMsg.getPackageData().getSession(), bs);

    }

    public VoiceMsg toTerminalVoceMsg8D(PackageData packageData) {
        VoiceMsg voice = new VoiceMsg();
        voice.setPackageData(packageData);
        byte[] data = packageData.getMsgBodyBytes();
        //录音包序列号
        int voiceSeqId = parseIntFromBytes(data, 6, 1);
        //获取总包数
        int pkgCnt = parseIntFromBytes(data, 5, 1);
        voice.setPackageCount(pkgCnt);
        voice.setVoiceSeqId(voiceSeqId);
        /**包长度*/
        int len = parseIntFromBytes(data, 7, 2);
        byte[] tmp = new byte[len];
        System.arraycopy(data, 9, tmp, 0, len);
        voice.setVoiceContent(tmp);
        return voice;
    }

    /**
     * 保存录音bytes到redis并返回录音对象
     * @param imei
     * @return
     */
    public Voice saveAndGetVoiceFile(String imei) {
        String voiceListKey = RedisConstant.REDIS_BIG_VOICE_LIST + imei;
        List<String> list = redisServie.getList(voiceListKey);
        Voice voice = new Voice();
        voice.setVoiceContent(getVoiceContentBytes(list));
        String uuid = StringUtil.getUUID();
        String key = RedisConstant.GATEWAY_VOICE + imei + "." + uuid;
        redisServie.addVoice(key, JSONObject.toJSONString(voice.getVoiceContent()), RedisConstant.GATEWAY_VOICE_TIMEOUT);
        voice.setVoiceId(uuid);
        voice.setImei(imei);
        Double score = redisServie.zScore(RedisConstant.REDIS_BIG_VOICE_TIME, imei);
        if (Objects.isNull(score)){
            voice.setRecTime(DateTimeUtil.getUTCNowTime());
        } else {
            String utcTime = DateTimeUtil.getUTCTime(score.longValue());
            voice.setRecTime(utcTime);
        }
        voice.setState(0);
        // 普通录音
        voice.setVoiceQuality(0);
        voice.setVoiceContent(null);
        // 移除redis录音list缓存
        redisServie.del(voiceListKey);
        return voice;
    }

    /**
     * 获取设备所有录音文件
     * @param list
     * @return
     */
    private byte[] getVoiceContentBytes(List<String> list ){
        AtomicReference<byte[]> atomicReference = new AtomicReference<>();
        list.stream().map(item->JSONObject.parseObject(item, byte[].class))
                .forEach(bytes -> {
                    if (Objects.isNull(atomicReference.get())){
                        atomicReference.set(bytes);
                    }else {
                        atomicReference.set(BitOperator.concatAll(atomicReference.get(),bytes));
                    }
                });
        return atomicReference.get();
    }
    private void checkMergeVoiceRecoverCommand(TerminalReplyMsg msg, String imei) {
        Terminal typeByImei = terminalService.getTypeByImei(imei);
        if (!MachineTypeEnum.TR11.equalByMachineId(typeByImei.getMachineTypeId())){
            return;
        }
        String result = msg.getResult();
        // 关闭录音指令执行成功，则触发合并事件
        if (result.contains("RECORD,0") && result.contains("Success")){
            Double score = redisServie.zScore(RedisConstant.VOICE_MERGE_ZSET, imei);
            if (!Objects.isNull(score)){
                redisServie.zrem(RedisConstant.VOICE_MERGE_ZSET, imei);

                String socreStrTime = String.valueOf(score.longValue());
                // 录音合并事件触发时间
                long mergeTime = DateUtil.parse(socreStrTime).getTime();
                // 最后录音包时间
                long lastVoiceTime = mergeTime - VoiceConstant.AUTO_MERGE_VOICE_TIME * 60 * 1000;
                Voice voice = new Voice();
                voice.setVoiceId(StringUtil.getUUID());
                voice.setImei(imei);
                voice.setRecTime(DateTimeUtil.timeStampDate(lastVoiceTime));
                voice.setState(0);
                mqProductService.sendMergeVoiceEvent(voice);
            }
        }
    }
}
