/**
 *
 */
package com.swd.ljdw.protocol.protoS288.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.*;
import com.swd.ljdw.protocol.pojo.Scanner;
import com.swd.ljdw.protocol.pojo.*;
import com.swd.ljdw.protocol.protoS288.common.ControlConstant;
import com.swd.ljdw.protocol.protoS288.common.PacketConstant;
import com.swd.ljdw.protocol.protoS288.common.PacketControlType;
import com.swd.ljdw.protocol.protoS288.entity.MsgHeader;
import com.swd.ljdw.protocol.protoS288.entity.PackageData;
import com.swd.ljdw.protocol.protoS288.entity.request.*;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.*;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 *  @author gsb
 *O
 * @date 2020年4月17日
 */
@Slf4j
@Service("msgProcessServiceS288")
public class MsgProcessServiceImpl extends MsgProcessServiceBase implements MsgProcessService {

    @Autowired
    private MsgDecoder msgDecoder;
    @Autowired
    private MsgEncoder msgEncoder;
    @Autowired
    private MQProducer mQProducer;
    @Autowired
    private SessionManageService sessionManageService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private TerminalService terminalService;
    @Autowired
    private MQProducer mqProducer;

    // 30秒
    private static final Integer FILE_DATA_CACHE_SECONDS = 30;
    private static final Integer FILE_SET_CACHE_SECONDS = RedisConstant.ATTACH_FILE_UPLOAD_FLAG_INVALID_CACHE_SECONDS;

    private static final String ATTACH_FILE_EXT = ".jpeg";
    private static final short ATTACH_FILE_TYPE = (short) 0x00;

    @Override
    public void processPackageData(PackageData pkg) {
        MsgHeader msgHeader = pkg.getMsgHeader();
        int msgId = msgHeader.getMsgId();
        String imei = msgHeader.getImei();

        Session session = pkg.getSession();
        PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
        if (!isTerminalExist(imei)) {
            log.warn("平台未添加imei={}", imei);
            sessionManageService.delChannelById(session.getChannelId());
            return;
        }

        sessionManageService.addIMEI(session.getChannelId(), imei);
        Integer machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
        //log.info("激活队列:设备上报:{}:时间{}",imei,DateTimeUtil.getNowTime());
        updateTerminalStatus(imei);
        updateTerminalProtoName(imei, AttributeUtil.getProtocolName(session.getCtx()));

        if (PacketConstant.CMD_POS == msgId) { //定位包
            log.info(">>>>>>[位置信息],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                LocationMsg msg = msgDecoder.parseLocationMsg(pkg);
                processLocationMsg(msg);
                log.debug("<<<<<<<[位置信息]data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<<<[位置信息]处理错误,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.CMD_ALARM == msgId) {//报警包
            log.info(">>>>>>[报警信息],imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                LocationMsg msg = msgDecoder.parseAlarmMsg(pkg);
                processAlarmMsg(msg);
                log.debug("<<<<<<[报警信息],data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<<<<[报警信息]错误处理 ,imei={}, package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }

        } else if (PacketConstant.CMD_ORDER_RSP == msgId) { //下发指令终端回复
            log.info(">>>>>>[终端回复]，imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                SchedulingMsg msg = msgDecoder.parseTerOrderRsp(pkg);
                TerminalReplyMsg replyMsg = new TerminalReplyMsg();
                replyMsg.setImei(msg.getImei());
                replyMsg.setPkgData(msg.getPkg());
                replyMsg.setResult(msg.getFlag() + "");
                processOrder_RSP(replyMsg);
                log.debug("<<<<<<<[终端回复],param={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<<[终端回复]处理错误,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.CMD_HEART_EX == msgId || PacketConstant.CMD_HEART == msgId) { //心跳包21 99
            log.info(">>>>>>>[状态信息]，imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                LocationMsg msg = msgDecoder.parseStatusMsg(pkg);
                processStatusMsg(msg);
                log.debug("<<<<<<<[状态信息],data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<<[状态信息].处理错误，imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }

        } else if (PacketConstant.CMD_POS_EX == msgId) {
            log.info(">>>>>>[盲点位置信息8E],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                LocationMsg msg = msgDecoder.parseLocation_EXMsg(pkg);
                processLocationMsg(msg);
                log.debug("<<<<<<<[盲点位置信息8E]data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<<<[盲点位置信息8E]处理错误,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.CMD_TER_SMS == msgId) {
            log.info(">>>>>>[调度短信回复],imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                TerminalReplyMsg terMsg = msgDecoder.parseSMSRespMsg(pkg);
                processCmdReplyMsg(terMsg);
            } catch (Exception e) {
                log.debug("<<<<<<[调度短信回复]处理错误，imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            }
        } else if (PacketConstant.CMD_TER_VERSIONS == msgId) {
            log.info(">>>>>>>[查询版本数据] imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                SchedulingMsg msg = msgDecoder.parseEquipmentMsg(pkg);
                TerminalReplyMsg terMsg = new TerminalReplyMsg();
                terMsg.setImei(msg.getImei());
                terMsg.setPkgData(msg.getPkg());
                terMsg.setResult(msg.getData());
                processCmdReplyMsg(terMsg);
                log.debug("<<<<<<[查询版本数据]data={}", msg.getData());
                //回复终端
                byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkg());
                sendClient(msg.getPkg().getSession(), bs);
            } catch (Exception e) {
                log.debug("<<<<<<[查询版本数据]处理错误，imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            }
        } else if (PacketConstant.CMD_DM_RSP == msgId) {
            log.info(">>>>>>>>[点名应答]，imei={}，package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                LocationMsg msg = msgDecoder.parseLocationMsg(pkg);
                processLocationMsg(msg);
                TerminalReplyMsg terMsg = new TerminalReplyMsg();
                terMsg.setDownFlowId(msg.getPkgData().getMsgHeader().getMsgId());
                terMsg.setImei(msg.getPkgData().getMsgHeader().getImei());
                terMsg.setPkgData(msg.getPkgData());
                terMsg.setResult("");
                processCmdReplyMsg(terMsg);
                log.debug("<<<<<<<[点名应答]data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<<<[点名应答]处理错误,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.CMD_CS_RSP == msgId) {
            log.info(">>>>>>[查询参数配置应答],imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                TerSettingMsg msg = msgDecoder.parseTerSettingMsg(pkg);
                TerminalReplyMsg terMsg = new TerminalReplyMsg();
                terMsg.setImei(msg.getImei());
                terMsg.setPkgData(msg.getPkg());
                terMsg.setResult(msg.getData());
                processCmdReplyMsg(terMsg);
                //回复终端
                byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkg());
                sendClient(msg.getPkg().getSession(), bs);
                log.debug("<<<<<<[查询参数配置应答]data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<<[查询参数配置应答]处理错误,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.CMD_SMS_CONFIG == msgId) {
            log.info(">>>>>[短信提醒报警]，imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                TerSmsConfigMsg msg = msgDecoder.parseSmsConfigMsg(pkg);
                TerminalReplyMsg replyMsg = new TerminalReplyMsg();
                replyMsg.setImei(msg.getImei());
                replyMsg.setPkgData(msg.getPkg());
                replyMsg.setResult(msg.getConfig() + "");
                processCmdReplyMsg(replyMsg);
                //回复终端
                byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkg());
                sendClient(msg.getPkg().getSession(), bs);
                log.debug("<<<<<<[短信提醒报警]data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<<[短信提醒报警]处理错误,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.CMD_PHONE_RSP == msgId) {
            log.info(">>>>>[上传语音文件]，imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                TerPhoneRspMsg msg = msgDecoder.parseTerPhoneRspMsg(pkg);
                TerminalReplyMsg replyMsg = new TerminalReplyMsg();
                replyMsg.setMsgId(msg.getMainCmd());
                replyMsg.setImei(msg.getImei());
                replyMsg.setPkgData(msg.getPkg());
                replyMsg.setResult(msg.getMessage());
                processCmdReplyMsg(replyMsg);
                //回复终端
                byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkg());
                sendClient(msg.getPkg().getSession(), bs);
                log.debug("<<<<<<[上传语音文件]data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<<[上传语音文件处理错误,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.CMD_SCANNER == msgId) { //扫描枪
            log.info(">>>>>>>[扫描枪信息]，imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                ScannerMsg msg = msgDecoder.parseScannerMsg(pkg);
                sendScannerMsg(msg);
            } catch (Exception e) {
                log.error("<<<<<<<<[扫描枪信息处理错误],imei={},package={}	", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.CMD_CAMERA_REPLY == msgId) {
            log.info(">>>>>>>[摄像头回应]，imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                CameraReplyMsg msg = msgDecoder.parseCameraReplyMsg(pkg);
                if (Objects.isNull(msg)) {
                    return;
                }
                TerminalReplyMsg replyMsg = new TerminalReplyMsg();
                replyMsg.setImei(msg.getImei());
                replyMsg.setPkgData(pkg);
                replyMsg.setResult(msg.getControlRspData());
                processCmdReplyMsg(replyMsg);
                processCameraReplyMsg(session, msg);
                //回复终端
                byte subMsgId = pkg.getMsgBodyBytes()[0];
                byte[] bs = msgEncoder.encodeServerCommonRespMsg(pkg, subMsgId);
                sendClient(session, bs);
            } catch (Exception e) {
                log.error("<<<<<<[摄像头回应处理错误,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.CMD_CAMERA_UPLOAD == msgId) {
            log.info(">>>>>>>[摄像头图像数据]，imei={}", imei);
            try {
                CameraDataMsg cameraDataMsg = msgDecoder.parseCameraDataMsg(pkg);
                processCameraDataMsg(session, cameraDataMsg);
                //回复终端
                byte[] bs = msgEncoder.encodeServerCommonRespMsg(pkg);
                sendClient(session, bs);
            } catch (Exception e) {
                log.error("<<<<<<[摄像头图像数据,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.CMD_PUNCH == msgId) {
            log.info(">>>>>>>[打卡上报]，imei={}", imei);
            try {
                PunchMsg punchMsg = msgDecoder.parsePunchMsg(pkg);
                if (Objects.nonNull(punchMsg)) {
                    processPunchMsg(punchMsg);
                }
            } catch (Exception e) {
                log.error("<<<<<<[打卡上报,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.CMD_A1 == msgId
                && (MachineTypeEnum.S288L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S208L.equalByMachineId(machineTypeId))) {
            log.info(">>>>>>>[主信令A1上报]，imei={},package=[{}]", imei,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            ByteBuf msgBody = null;
            try {
                byte[] msgBodyBytes = pkg.getMsgBodyBytes();
                msgBody = Unpooled.copiedBuffer(msgBodyBytes);
                //子信令
                byte subCmd = msgBody.readByte();
                log.info(">>>>>>>[主信令A1上报]subCmd{}，imei={},package=[{}]",subCmd, imei,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                if (subCmd == 0x05){
                    PunchMsg punchMsg = msgDecoder.parseSwipeIdMsg(pkg);
                    if (Objects.nonNull(punchMsg)) {
                        processPunchMsg(punchMsg);
                    }
                    if (Objects.nonNull(punchMsg) && punchMsg.getCardNumber() != null){
                        //回复终端
                        byte[] bs = msgEncoder.encodeRifdRespMsg(Long.parseLong(punchMsg.getCardNumber()),imei);
                        sendClient(session, bs);
                    }
                }else if (subCmd == 0x01){
                    batchManagerPhone(pkg);
                }else if (subCmd == 0x02){
                    delPhone(pkg);
                }else if (subCmd == 0x03){
                    batchAbnormalPhone(pkg, imei);
                }else if (subCmd == 0x04){
                    BatchWritePhoneReqMsg batchWritePhoneReqMsg = msgDecoder.parseBatchWritePhoneReqMsg(pkg);
                    //批量写入普通号码
                    JSONArray phoneArray = JSON.parseArray(redisService.get(RedisConstant.ABNORMAL_PHONE + imei,
                            String.valueOf(batchWritePhoneReqMsg.getPage() == null ? 0 : batchWritePhoneReqMsg.getPage())));
                    // 将JSONArray中的每个元素转换为long类型
                    List<Long> longList = new ArrayList<>();
                    for (int i = 0; i < phoneArray.size(); i++) {
                        longList.add(phoneArray.getLong(i));
                    }
                    byte[] bs = msgEncoder.encodeRifdBatchPhoneMsg(batchWritePhoneReqMsg.getPage(),longList,session.getImei());
                    sendClient(session, bs);
                }
            } catch (Exception e) {
                log.error("<<<<<<[主信令A1上报,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }finally {
                ReferenceCountUtil.release(msgBody);
            }
        } else {
            log.error(">>>>>>[未知消息类型],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
        }

    }

    /**
     * 批量写入管理员号码
     * @param pkg
     * @throws Exception
     */
    private void batchManagerPhone(PackageData pkg) throws Exception {
        BatchWriteManagerPhoneReplyMsg msg = msgDecoder.parseWriteManage(pkg);
        TerminalReplyMsg replyMsg = new TerminalReplyMsg();
        replyMsg.setImei(msg.getImei());
        replyMsg.setPkgData(pkg);
        if (msg.getResult() == 0){
            processFailedReplyMsg(replyMsg);
        }else {
            //写入成功
            processOrder_RSP(replyMsg);
        }
        log.debug("<<<<<<<[终端回复],param={}", JSON.toJSONString(msg));
    }

    /**
     * 删除号码
     */
    private void delPhone(PackageData pkg) throws Exception {
        DelPhoneReplyMsg msg = msgDecoder.parseDelPhone(pkg);
        TerminalReplyMsg replyMsg = new TerminalReplyMsg();
        replyMsg.setImei(msg.getImei());
        replyMsg.setPkgData(pkg);
        replyMsg.setResult(msg.getDelType().toString());
        if (msg.getResult() == 0){
            processFailedReplyMsg(replyMsg);
        }else {
            //删除成功
            processOrder_RSP(replyMsg);
        }
        log.debug("<<<<<<<[终端回复],param={}", JSON.toJSONString(msg));
    }


    /**
     * 批量写入普通id号码请求
     */
    private void batchAbnormalPhone(PackageData pkg, String imei) throws Exception {
        BatchWritePhoneReplyMsg msg = msgDecoder.parsBatchWritePhone(pkg);
        TerminalReplyMsg replyMsg = new TerminalReplyMsg();
        replyMsg.setImei(msg.getImei());
        replyMsg.setPkgData(pkg);
        if (msg.getResult() == 0){
            processFailedReplyMsg(replyMsg);
        }else {
            processOrder_RSP(replyMsg);

        }
        log.debug("<<<<<<<[终端回复],param={}", JSON.toJSONString(msg));
    }

    private void processPunchMsg(PunchMsg punchMsg) {
        mQProducer.sendPunchMsg(punchMsg);

        // 模拟定位数据发送网关数据解析模块
        Position position = new Position();
        position.setImei(punchMsg.getImei());
        position.setSpeed(0);
        position.setDir(0);
        if (punchMsg.getReusePos()) {
            position.setPointType(LocationEumDef.POINT_TYPE_UNKNOWN);
        } else {
            position.setPointType(LocationEumDef.POINT_TYPE_GPS);
            position.setLon(punchMsg.getLon());
            position.setLat(punchMsg.getLat());
        }
        position.setPointDt(punchMsg.getPunchTime());
        mQProducer.sendPositionMsg(position);
    }

    private void processCameraDataMsg(Session session, CameraDataMsg cameraDataMsg) {
        // TODO 确认数据是通过redis还是Mq发送
        // 文件数据存redis
        String fileId = cameraDataMsg.getFileId();
        String fileName = fileId + ATTACH_FILE_EXT;
        String chunkStr = Objects.toString(cameraDataMsg.getChunk());
        String key = String.join(RedisConstant.REDIS_KEY_DELIMITER, RedisConstant.ATTACH_FILE_CHUNK_KEY_PREFIX, fileId, chunkStr);
        redisService.add(key, JSONObject.toJSONString(cameraDataMsg.getData()), FILE_DATA_CACHE_SECONDS);
        // 发送消息给consumer保存文件数据到临时文件
        AttachFileChunkMsg attachFileChunkMsg = new AttachFileChunkMsg();
        attachFileChunkMsg.setFileName(fileName);
        attachFileChunkMsg.setChunk(cameraDataMsg.getChunk());
        mqProducer.sendFileChunkMsg(attachFileChunkMsg);
        // 记录已接收序号
        String fileSetKey = RedisConstant.ATTACH_FILE_SET_KEY_PREFIX + fileId;
        try {
            redisService.sadd(fileSetKey, chunkStr);
        } finally {
            redisService.expire(fileSetKey, FILE_SET_CACHE_SECONDS);
        }

        // 检查是否上传完成
        List<Integer> supplementList = getSupplementList(fileId);
        Channel channel = session.getCtx().channel();
        Boolean isSupplement = channel.attr(PacketConstant.IS_SUPPLEMENT_ATTR_KEY).get();
        if (CollectionUtils.isEmpty(supplementList)) {
            // 完成 触发上传minio
            String[] split = fileId.split(PacketConstant.FILE_ID_DELIMITER);
            Integer chunkNum = Integer.valueOf(split[1]);
            String attachBatchId = split[2];
            // 仅有抓拍才需要更新批次id到指令表，其他指令不会获取到此属性
            String serNo = channel.attr(PacketConstant.CAPTURE_SER_NO).getAndSet(null);
            AttachFileChunkUploadFinishedMsg attachFileUploadFinishedMsg = new AttachFileChunkUploadFinishedMsg();
            attachFileUploadFinishedMsg.setFileName(fileName);
            attachFileUploadFinishedMsg.setFileType(ATTACH_FILE_TYPE);
            attachFileUploadFinishedMsg.setChunkNum(chunkNum);
            attachFileUploadFinishedMsg.setAttachBatchId(attachBatchId);
            attachFileUploadFinishedMsg.setSerialNo(serNo);
            mqProducer.sendFileChunkUploadFinishedMsg(attachFileUploadFinishedMsg);
            // 清空文件标识，避免设备上报上传完成时，补传标识set已经由consumer清空而整个文件补传
            channel.attr(PacketConstant.FILE_ID_ATTR_KEY).set(null);
        } else if (Objects.nonNull(isSupplement) && isSupplement) {
            // 未完成 且 进入补传阶段 触发补传
            supplement(session, fileId, supplementList);
        }
    }

    private void processCameraReplyMsg(Session session, CameraReplyMsg msg) {
        ChannelHandlerContext ctx = session.getCtx();
        Integer msgType = msg.getMsgType();
        if (Objects.equals(CameraReplyMsg.CAPTURE_SENDING, msgType)) {
            Channel channel = ctx.channel();
            String cameraIdStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + session.getImei(), RedisConstant.CAMERA_ID);
            Integer chunkNum = ((CameraReplyMsg.CaptureSending) msg).getChunkNum();
            String attachBatchId = StringUtil.getUUIDWithoutDash();
            String fileId = String.join(PacketConstant.FILE_ID_DELIMITER, cameraIdStr, Objects.toString(chunkNum), attachBatchId);
            channel.attr(PacketConstant.FILE_ID_ATTR_KEY).set(fileId);
            channel.attr(PacketConstant.IS_SUPPLEMENT_ATTR_KEY).set(false);
            // 发送mq消息创建批次
            AttachBatchInfoMsg.AttachFileInfo attachFileInfo = new AttachBatchInfoMsg.AttachFileInfo();
            attachFileInfo.setFileName(fileId + ATTACH_FILE_EXT);
            String imei = session.getImei();
            String prePosStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_LAST_POS);
            AttachBatchInfoMsg attachBatchInfoMsg = new AttachBatchInfoMsg();
            attachBatchInfoMsg.setImei(imei);
            attachBatchInfoMsg.setAttachBatchId(attachBatchId);
            attachBatchInfoMsg.setAttachFileInfoList(Collections.singletonList(attachFileInfo));
            if (Objects.nonNull(prePosStr)) {
                Position pos = JSONObject.parseObject(prePosStr, Position.class);
                attachBatchInfoMsg.setLon(pos.getLon());
                attachBatchInfoMsg.setLat(pos.getLat());
            }
            mqProducer.sendFileBatchMsg(attachBatchInfoMsg);
        } else if (Objects.equals(CameraReplyMsg.RECEIVE_SUCCESS, msgType)) {
            Channel channel = ctx.channel();
            String fileId = channel.attr(PacketConstant.FILE_ID_ATTR_KEY).get();
            if (Objects.isNull(fileId)) {
                // 文件标识不存在时认定为上传完成，避免设备上报上传完成时，补传标识set已经由consumer清空而整个文件补传
                return;
            }
            List<Integer> supplementList = getSupplementList(fileId);
            log.debug("补传列表{}",  JSON.toJSONString(supplementList));
            if(CollectionUtils.isEmpty(supplementList)) {
                return;
            }
            // 标识进入补传阶段，此阶段数据上传后会校验是否仍需要补传数据
            // 由于只会上报一次发送完成报文，为减少补传仍失败最终导致文件上传失败，此处只触发一段补传，其余由数据上传时判断进行触发
            channel.attr(PacketConstant.IS_SUPPLEMENT_ATTR_KEY).set(true);
            supplement(session, fileId, supplementList);
        }
    }

    private void supplement(Session session, String fileId, List<Integer> supplementList) {
        String imei = session.getImei();
        String queueKey = terminalService.getCmdQueueByImei(imei);
        String cameraId = fileId.split(PacketConstant.FILE_ID_DELIMITER)[0];
        Integer chunk = supplementList.get(0);
        TerControl terControl = new TerControl();
        terControl.setImei(imei);
        terControl.setControlName(String.join(ControlConstant.CONTROL_DELIMITER, ControlConstant.SUPPLEMENT, Objects.toString(chunk), cameraId));
        terControl.setWebCmd(false);
        mQProducer.sendCmdToGatewayProtocol(terControl, queueKey);
    }

    private List<Integer> getSupplementList(String fileId) {
        String[] split = fileId.split(PacketConstant.FILE_ID_DELIMITER);
        int chunkNum = Integer.parseInt(split[1]);
        return redisService.getSupplementList(fileId, chunkNum);
    }

    @Override
    public void processLocationMsg(LocationMsg msg) throws Exception {
        sendPositionMsg(msg);
        //回复终端
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData());
        sendClient(msg.getPkgData().getSession(), bs);
    }

    @Override
    public void processAlarmMsg(LocationMsg msg) throws Exception {
        sendPositionMsg(msg);
        //回复终端
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData());
        sendClient(msg.getPkgData().getSession(), bs);

        //下发指令 防止重复报警
        TerControl terControl = new TerControl();
        terControl.setControlName(ControlConstant.QXBJ);
        terControl.setImei(msg.getImei());
        terControl.setWebCmd(false);
        MqMsg mqMsg = new MqMsg();
        mqMsg.setSerNo(StringUtil.getUUID());
        processCmdDown(terControl, mqMsg);

    }

    @Override
    public void processStatusMsg(LocationMsg msg) throws Exception {//心跳包不更新数据
        //回复终端
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData());
        sendClient(msg.getPkgData().getSession(), bs);
    }

    @Override
    public void processOrder_RSP(TerminalReplyMsg msg) throws Exception {
        String imei = msg.getImei();
        String serNo = redisService.get(RedisConstant.Order + imei + "." + PacketShare.ZERO_FLOW_ID);
        if (StringUtil.isBlank(serNo)) {
            log.warn("[终端回复已超时]", JSON.toJSONString(msg, true));
            return;
        }
        JSONObject data = new JSONObject();
        data.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
        data.put("controlRspData",TerControlConstant.CONTROL_RET_RSP_SUCC_CONTENT);
        data.put("imei", imei);
        mQProducer.sendCmdReplyMsg(data, serNo);
    }

    @Override
    protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {
        String serNo = mqMsg.getSerNo();
        String imei = terControl.getImei();
        log.debug(">>>>>>[下发指令],imei={},mqMsg={},serNO={},", imei, mqMsg.getMsgId(), serNo);

        String controlName = terControl.getControlName();
        if (StringUtil.isBlank(controlName)) {
            return;
        }

        Session session = sessionManageService.getSessionByIMEI(imei);
        ChannelHandlerContext ctx = session.getCtx();

        List<TerControl> terControlList = new LinkedList<>();
        // S208、S288报警类型指令实际是3条指令
        int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
        if ((MachineTypeEnum.S208.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S288.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S208L.equalByMachineId(machineTypeId))
            && controlName.startsWith(ControlConstant.ALARM_PREFIX)) {
            controlName = controlName.substring(controlName.indexOf(ControlConstant.OUTPOWER));
            int configFunIndex = controlName.indexOf(ControlConstant.CONFIGFUN);
            // 断电告警
            String outPower = controlName.substring(0, configFunIndex - 1);
            TerControl outPowerTerControl = new TerControl();
            outPowerTerControl.setImei(imei);
            outPowerTerControl.setControlName(outPower);
            outPowerTerControl.setWebCmd(false);
            terControlList.add(outPowerTerControl);

            controlName = controlName.substring(configFunIndex);
            int szSMSConfigIndex = controlName.indexOf(ControlConstant.SZSMSCONFIG);
            // 平台告警
            String configFun = controlName.substring(0, szSMSConfigIndex - 1);
            TerControl configFunTerControl = new TerControl();
            configFunTerControl.setImei(imei);
            configFunTerControl.setControlName(configFun);
            configFunTerControl.setWebCmd(false);
            terControlList.add(configFunTerControl);

            controlName = controlName.substring(szSMSConfigIndex);
            // 短信报警
            String szSMSConfig = controlName;
            TerControl szSMSConfigTerControl = new TerControl();
            szSMSConfigTerControl.setImei(imei);
            szSMSConfigTerControl.setControlName(szSMSConfig);
            szSMSConfigTerControl.setWebCmd(true);
            terControlList.add(szSMSConfigTerControl);
        } else {
            terControlList.add(terControl);
        }

        boolean sendCmdDown = true;
        for (int index = 0; index < terControlList.size() && sendCmdDown; index++) {
            TerControl curTerControl = terControlList.get(index);
            MqMsg curMqMsg;
            if (index + 1 == terControlList.size()) {
                // 最后一条指令
                curMqMsg = mqMsg;
            } else {
                curMqMsg = new MqMsg();
                curMqMsg.setSerNo(StringUtil.getUUID());
            }
            sendCmdDown = doProcessCmdDown(ctx, curTerControl, curMqMsg);
        }
    }

    private boolean doProcessCmdDown(ChannelHandlerContext ctx, TerControl terControl, MqMsg mqMsg) {
        byte[] msg = new byte[0];
        try {
            //判断是否是S288L
            Integer machineTypeId = terminalService.getTypeByImei(terControl.getImei()).getMachineTypeId();
            ControlDownLoadParam param = PacketControlType.getControlDownLoadParam(ctx, terControl, mqMsg.getSerNo(), redisService,machineTypeId);
            if (Objects.isNull(param)) {
                return true;
            }
            msg = msgEncoder.encodeTerControlMsg(terControl, param.getCmd(), param.getData());
            Long downFlowId = PacketShare.ZERO_FLOW_ID;
            boolean sendCmdDown = sendCmdDown(terControl, mqMsg, downFlowId, msg, Objects.isNull(terControl.getWebCmd()) || terControl.getWebCmd());
            log.debug("<<<<<<[下发指令],imei={},data={}", terControl.getImei(), HexStringUtils.splitHexString(msg));
            return sendCmdDown;
        } catch (Exception e) {
            log.error("<<<<<<[下发指令]处理错误,imei={},package={}", terControl.getImei(), HexStringUtils.splitHexString(msg));
            throw new RuntimeException(e);
        }

    }

    public void sendPositionMsg(LocationMsg msg) {
        Position position = new Position();
        position.setImei(msg.getImei());
        position.setLongTime(msg.getLongTime());
        position.setPointDt(DateTimeUtil.getUTCTime(msg.getLongTime()));
        position.setLon(msg.getLongitude());
        position.setLat(msg.getLatitude());
        position.setDir(msg.getDirection());
        position.setPointType(msg.isPointed() ? LocationEumDef.POINT_TYPE_GPS : LocationEumDef.POINT_TYPE_UNKNOWN);
        position.setSpeed(msg.getSpeed());
        position.setAlarmSet(msg.getAlarmSet());
        position.setExDataMap(msg.getExDataMap());
        position.setStatus(PositionUtil.statusSet2String(msg.getStatusSet()));
        log.debug("位置信息:{}", JSON.toJSONString(position, true));
        //定位数据发送网关数据解析模块
        mQProducer.sendPositionMsg(position);
    }

    public void sendScannerMsg(ScannerMsg msg) throws Exception {
        Scanner scanner = new Scanner();
        scanner.setImei(msg.getImei());
        scanner.setLongTime(msg.getLongTime());
        scanner.setPointDt(DateTimeUtil.getUTCTime(msg.getLongTime()));
        scanner.setLon(msg.getLongitude());
        scanner.setLat(msg.getLatitude());
        scanner.setBarCode(msg.getBarcode());
        log.debug("扫描信息：{}", JSON.toJSONString(scanner, true));
        mQProducer.sendScannerMsg(scanner);

        //回复终端
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getpData());
        sendClient(msg.getpData().getSession(), bs);
    }

    //	@Override
    //	public void processDmMsg(LocationMsg msg) throws Exception {
    //		sendPositionMsg(msg);
    //        //回复终端
    //        byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData());
    //        sendClient(msg.getPkgData().getSession(), bs);
    //
    //	}

    @Override
    public void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception {

        String imei = msg.getImei();
        Long downFlowId = PacketShare.ZERO_FLOW_ID;
        String serNO = redisService.get(RedisConstant.Order + imei + "." + downFlowId);
        if (StringUtil.isBlank(serNO)) {
            log.warn("终端回复已超时={}", JSONObject.toJSONString(msg, true));
            return;
        }
        JSONObject dataObject = new JSONObject();
        dataObject.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
        dataObject.put("controlRspData", msg.getResult());
        dataObject.put("imei", imei);
        mQProducer.sendCmdReplyMsg(dataObject, serNO);
    }

    @Override
    public void processFailedReplyMsg(TerminalReplyMsg msg) throws Exception {
        String imei = msg.getImei();
        String serNo = redisService.get(RedisConstant.Order + imei + "." + PacketShare.ZERO_FLOW_ID);
        if (StringUtil.isBlank(serNo)) {
            log.warn("[终端回复已超时] {}", JSON.toJSONString(msg, true));
            return;
        }
        JSONObject data = new JSONObject();
        data.put("controlRet", TerControlConstant.CONTROL_RET_RSP_FAIL);
        data.put("controlRspData","");
        data.put("imei", imei);
        mQProducer.sendCmdReplyMsg(data, serNo);
    }


}
