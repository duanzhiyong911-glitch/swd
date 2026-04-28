package com.swd.ljdw.multimedia.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.multimedia.constant.VoiceConstant;
import com.swd.ljdw.multimedia.entity.dto.*;
import com.swd.ljdw.multimedia.entity.dto.req.VoiceReqDto;
import com.swd.ljdw.multimedia.entity.po.VoiceMessagePo;
import com.swd.ljdw.multimedia.entity.po.VoicePo;
import com.swd.ljdw.multimedia.mapper.core.VoiceMessageDao;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.service.VoiceMessageService;
import com.swd.ljdw.multimedia.service.VoiceService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.util.RedisUtil;
import com.swd.ljdw.multimedia.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 录音消息
 * @author: saiuna
 * @Date: 2020/11/18  18:12
 */
@Service("voiceMessageServiceImpl")
@Slf4j
public class VoiceMessageServiceImpl implements VoiceMessageService {

    @Autowired
    private VoiceMessageDao voiceMessageDao;

    @Autowired
    private VoiceService voiceService;

    @Autowired
    private CarService carService;

    @Autowired
    private RedisService redisService;


    @Override
    public void deleteBatch(Map<String, Object> params) {
        if (params.get("carId") == null) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        Assert.notNull(params.get("carId"), DetailedErrorType.PARAM_IS_NULL);

        voiceMessageDao.deleteBatch(params);
    }


    @Override
    public void insert(RemoteVoiceMessageDto record) {
        voiceMessageDao.insert(record);
    }

    @Override
    public VoiceMessagePo selectById(Long id) {
        return voiceMessageDao.selectById(id);
    }

    @Override
    public void updateById(RemoteVoiceMessageDto record) {
        voiceMessageDao.updateById(record);
    }

    @Override
    public List<VoiceMessagePo> getListByMap(Map<String, Object> params) {
        return voiceMessageDao.getListByMap(params);
    }

    @Override
    public Integer getListByMapCount(Map<String, Object> params) {
        return voiceMessageDao.getListByMapCount(params);
    }



    /**
     * 新增
     * @author: saiuna
     * @Date: 2020/11/18  18:20
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveIndependent(RemoteVoiceMessageDto remoteVoiceMessageDto) {
        voiceMessageDao.insert(remoteVoiceMessageDto);
    }

    @Override
    public void updateReadByCarId(Map<String, Object> map) {
        voiceMessageDao.updateReadByCarId(map);
    }

    @Override
    public void deleteByCarId(Map<String, Object> map) {
        voiceMessageDao.deleteByCarId(map);
    }

    @Override
    public List<VoiceCountDto> getVoiceFileAndMessageUnReadCount(VoiceMessageOverviewDto overview, Map<Long, String> carIdImeiMap) {
        List<VoiceCountDto> imeiCounts = voiceService.getUnReadGroupByImeiCount(overview);
        Map<String/* imei */, VoiceCountDto> imeiMap = imeiCounts.stream().collect(Collectors.toMap(VoiceCountDto::getImei, Function.identity(), (v1, v2) -> v1));

        // 统计voice未读数量
        List<VoiceCountDto> result = new ArrayList<>();
        VoiceCountDto voiceCount;
        VoiceCountDto imeiCount;
        for (Long carId : overview.getCarIds()) {
            voiceCount = new VoiceCountDto();
            voiceCount.setCarId(carId);
            voiceCount.setImei(carIdImeiMap.get(carId));
            imeiCount = imeiMap.get(carIdImeiMap.get(carId));
            int count = imeiCount == null ? 0 : imeiCount.getCount();
            voiceCount.setCount(count);
            result.add(voiceCount);
        }
        return result;
    }

    @Override
    public Integer updateReadAll(TokenUser user) {
        List<String> imeis = carService.getDirectlyImeiList(user);
        if(CollUtil.isEmpty(imeis)){
            return 0;
        }
        List<String> inLists = new ArrayList<>();
        //因为使用in条件查询，需要限制一下长度
        if(CollUtil.isNotEmpty(imeis)){
            int intervel = 1000;
            if(imeis.size()< intervel){
                String join = "'"+CollUtil.join(imeis, "','")+"'";
                inLists.add(join);
            }else {
                int size = imeis.size();
                //循环次数
                int circle =size/intervel;
                if(imeis.size()%intervel>0){
                    circle=circle+1;
                }
                //切分循环
                for(int i=0;i<circle;i++){
                    int start= i*intervel;
                    int end= (i+1)*intervel;
                    if(end>=size){
                        end=size;
                    }
                    List<String> subList = imeis.subList(start, end);
                    String join = "'"+CollUtil.join(subList, "','")+"'";
                    inLists.add(join);
                }
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("fkId", user.getUserId());
        map.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
        map.put("inLists",inLists);
        List<String> targetCarIds =  voiceMessageDao.getGroupLastMessageWithByCarId(map);
       return   voiceService.updateReadAll(targetCarIds);
    }

    @Override
    public List<VoiceMessagePo> getGroupLastMessageWith(TokenUser user) {
        List<String> imeis = carService.getDirectlyImeiList(user);
        if(CollUtil.isEmpty(imeis)){
            return Collections.emptyList();
        }
        List<String> inLists = new ArrayList<>();
        //因为使用in条件查询，需要限制一下长度
        if(CollUtil.isNotEmpty(imeis)){
            int intervel = 1000;
            if(imeis.size()< intervel){
                String join = "'"+CollUtil.join(imeis, "','")+"'";
                inLists.add(join);
            }else {
                int size = imeis.size();
                //循环次数
                int circle =size/intervel;
                if(imeis.size()%intervel>0){
                    circle=circle+1;
                }
                //切分循环
                for(int i=0;i<circle;i++){
                    int start= i*intervel;
                    int end= (i+1)*intervel;
                    if(end>=size){
                        end=size;
                    }
                    List<String> subList = imeis.subList(start, end);
                    String join = "'"+CollUtil.join(subList, "','")+"'";
                    inLists.add(join);
                }
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("fkId", user.getUserId());
        map.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
        map.put("inLists",inLists);
        return voiceMessageDao.getGroupLastMessageWith(map);
    }

    @Override
    public Integer getUnReadCount(Map<String, Object> map) {
        return voiceMessageDao.getUnReadCount(map);
    }

    @Override
    public Boolean checkDeviceIsRecording(String imei) {
        String s = redisService.get(RedisUtil.getVoiceLockKey(imei));
        return StringUtil.isNotBlank(s);
    }

    @Override
    public void unLockDevice(String imei) {
        redisService.del(RedisUtil.getVoiceLockKey(imei));
    }

    @Override
    public void lockDevice(String imei, Integer lockTime) {
        if (lockTime >= 0) {
            redisService.setNx(RedisUtil.getVoiceLockKey(imei), imei, lockTime, TimeUnit.SECONDS);
        } else {
            redisService.setIfAbsent(RedisUtil.getVoiceLockKey(imei), imei);
        }
    }

    @Override
    public void lockDeviceByVoiceType(Integer voiceType, String imei,Integer durationTime) {

        if (VoiceConstant.VoiceTypeEnum.MANUAL_RECORD.getCode() == voiceType) {
            if (durationTime != null){
                //锁的时间
                int lockTime = durationTime + RedisConstant.REDIS_VOICE_EXPIRE_TIME_TO_CLIENT;
                redisService.add(RedisConstant.REDIS_VOICE_MANUAL_RECORD_TIME + imei,durationTime.toString(),lockTime);
                this.lockDevice(imei, lockTime);
            }else {
                this.lockDevice(imei, RedisConstant.REDIS_VOICE_EXPIRE_TIME);
            }
        }

        if (VoiceConstant.VoiceTypeEnum.AUTO_RECORD.getCode() == voiceType){
            this.lockDevice(imei, -1);
        }
    }

    @Override
    public RemoteVoiceMessageDto getLastTimeAutoRecordByCarId(Long carId) {
        return voiceMessageDao.getLastTimeAutoRecordByCarId(carId);
    }

    @Override
    public String getFirstTime(Long carId) {
        return voiceMessageDao.getFirstTime(carId);
    }

    @Override
    public VoiceMessagePo getVoiceReordResultByMap(Map<String, Object> map) {
        return voiceMessageDao.getVoiceReordResultByMap(map);
    }

    @Override
    public void updateDeviceLockTime(String imei, int seconds) {
        redisService.setNx(RedisUtil.getVoiceLockKey(imei), imei, seconds, TimeUnit.SECONDS);
    }

    @Override
    public RemoteVoiceMessageDto getLastTimeManualRecordByCarId(Long carId) {
        return voiceMessageDao.getLastTimeManualRecordByCarId(carId);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void syncUpdateById(RemoteVoiceMessageDto message) {
        voiceMessageDao.updateById(message);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByImei(String imei) {
        if (StringUtil.isBlank(imei)) {
            return;
        }
        voiceMessageDao.deleteByImei(imei);
    }

    @Override
    public void updateReadByCarId(Long carId, Long fkId, Integer fkIdType) {
        Map<String, Object> map = new HashMap<>();
        map.put("carId", carId);
        map.put("fkId", fkId);
        map.put("fkIdType", fkIdType);
        voiceMessageDao.updateReadByCarId(map);
    }

    @Override
    public int updateReadByCarIdAll(Long userId, Integer userType) {
        Map<String, Object> map = new HashMap<>();
        map.put("userId", userId);
        map.put("userType", userType);
      return  voiceMessageDao.updateReadByCarIdAll(map);
    }

    /**
        判断A天是否有录音逻辑梳理：
            1. 获取当天msgType=4的VoiceMessages
            2. 如果存在msgType=4的VoiceMessage，循环查询这些VoiceMessage是否存在对应的Voice
            3. 如果不存在msgType=4的VoiceMessage，查询上一条msgType=4的VoiceMessage（A天以前），进一步判断voiceType：
                (1) 2-关闭自动录音：A天不存在Voice；
                (2) 1-自动录音：查询VoiceMessage的updateTime，如果时间没有顺延到A天及A天之后的时间，则A天不存在Voice；如果时间顺延到了A天或A天之后，或者updateTime为null，查询该条指令在A天是否存在录音；
                (3) 0-手动录音：查询VoiceMessage的updateTime，如果时间没有顺延到A天及A天之后的时间，则A天不存在Voice；如果时间顺延到了A天或A天之后，查询该条指令在A天是否存在录音。
                注：a. 目前数据库不存在msgType=4、voiceType=0且updateTime为null的情况;
                b. 当msgType=4且state=4时，数据库仅存在voiceType=0（手动）的数据，即超过15min未回复的手动录音指令

    */
    @Override
    public VoiceMessagePo checkExistVoice(Long carId, String startTime, String endTime) {
        // 获取msgType为4（录音文件）VoiceMessage
        List<VoiceMessagePo> voiceMessageList = voiceMessageDao.getListByCarIdMsgType(carId, VoiceConstant.ExpireMsgTypeEnum.VOICE_FILE.getCode(), startTime, endTime);

        CarDto carDtoByCarId = carService.getCarDtoByCarId(carId);
        String imei = carDtoByCarId.getImei();
        // 组装查询tVoice表的条件
        VoiceReqDto voiceReq = new VoiceReqDto();
        voiceReq.setImei(imei);
        voiceReq.setStartDate(startTime);
        voiceReq.setEndDate(endTime);

        // 当天不存在消息类型为4的录音指令
        if (voiceMessageList == null || voiceMessageList.size() == 0) {
            // 查询上一条msgType=4的VoiceMessage
            VoiceMessagePo previousVoiceMessage = voiceMessageDao.getPreviousVoiceMessage(carId, VoiceConstant.ExpireMsgTypeEnum.VOICE_FILE.getCode(), startTime);
            if (previousVoiceMessage == null) {
                return null;
            }
            Integer voiceType = previousVoiceMessage.getVoiceType();
            String updateTime = previousVoiceMessage.getUpdateTime();
            // 1-自动录音：查询VoiceMessage的updateTime，如果时间没有顺延到A天及A天之后的时间，则A天不存在Voice；如果时间顺延到了A天或A天之后，或者updateTime为null，查询该条指令在A天是否存在录音
            boolean existAutoRecord = (voiceType == 1 && (updateTime == null || updateTime.equals("") || DateTimeUtil.compare_date(startTime, updateTime)));
            // 0-手动录音：查询VoiceMessage的updateTime，如果时间没有顺延到A天及A天之后的时间，则A天不存在Voice；如果时间顺延到了A天或A天之后，查询该条指令在A天是否存在录音
            boolean existManualRecord = (voiceType == 0 && (updateTime != null && !updateTime.equals("") && DateTimeUtil.compare_date(startTime, updateTime)));
            if (existAutoRecord || existManualRecord) {
                // 查询该条指令在startTime~endTime区间内的录音文件
                Integer voiceCount = voiceService.getBaseVoiceByMapCount(voiceReq);
                if (voiceCount > 0) {
                    return previousVoiceMessage;
                }
            }
            return null;
        }

        // 当天存在消息类型为4的录音指令，遍历指令List
        for (VoiceMessagePo voiceMessage : voiceMessageList) {
            voiceReq.setStartDate(voiceMessage.getCreateTime());
            voiceReq.setEndDate(voiceMessage.getUpdateTime());
            // 查询当前指令对应的录音文件数量
            Integer voiceCount = voiceService.getBaseVoiceByMapCount(voiceReq);
            if (voiceCount > 0) {
                return voiceMessage;
            }
            if (StringUtil.isNotBlank(voiceMessage.getVoiceId())){
                VoicePo voice = voiceService.getBaseVoiceById(voiceMessage.getVoiceId());
                if (voice != null) {
                    return voiceMessage;
                }
            }
        }

        return null;
    }


    @Override
    public Long getOrderVoiceMessageId(String serNo) {
        return voiceMessageDao.getOrderVoiceMessageId(serNo);
    }

    @Override
    public List<VoiceMessagePo> getListByVoiceMessageDto(VoiceMessageDto voiceMessageDto) {
        /* 入参voiceMessageDto */
        Long carId = voiceMessageDto.getCarId();
        Long voiceMessageId = voiceMessageDto.getVoiceMessageId();
        Integer queryDirection = voiceMessageDto.getQueryDirection();
        Integer pageSize = voiceMessageDto.getPageSize();
        /* 默认情况，查询最新的pageSize条数据 */
        if (voiceMessageId == null && queryDirection == null) {
            return voiceMessageDao.getNewestVoiceMessageList(carId, pageSize);
        }
        /* 查询voiceMessageId以前的pageSize条数据 */
        if (voiceMessageId != null && queryDirection == 0) {
            return voiceMessageDao.getListBeforeVoiceMessageId(carId, voiceMessageId, pageSize);
        }
        /* 查询voiceMessageId以后的pageSize条数据 */
        if (voiceMessageId != null && queryDirection == 1) {
            return voiceMessageDao.getListAfterVoiceMessageId(carId, voiceMessageId, pageSize);
        }
        /* 特殊情况，查询voiceMessageId以后的pageSize条数据（包含当前voiceMessageId） */
        if (voiceMessageId != null && queryDirection == 2) {
            return voiceMessageDao.getListAfterVoiceMessageIdContainSelf(carId, voiceMessageId, pageSize);
        }
        return null;
    }

    @Override
    public List<VoiceMsgDto> packageVoiceMsgVoListByVoiceMsgList(List<VoiceMessagePo> voiceMessageList) {
        List<VoiceMsgDto> voiceMsgVoList = new ArrayList<>(voiceMessageList.size() + 1);

        for (VoiceMessagePo voiceMessage : voiceMessageList) {
            Integer msgType = voiceMessage.getMsgType();
            // 过滤掉msgType为2（执行回复）的指令
            if (msgType == VoiceConstant.ExpireMsgTypeEnum.EXECUTE_ANSWER.getCode()) {
                continue;
            }

            // 将VoiceMessage转换为VoiceMsgVo
            VoiceMsgDto voiceMsgVo = new VoiceMsgDto();
            BeanUtils.copyProperties(voiceMessage, voiceMsgVo);
            if(Objects.nonNull(voiceMessage.getRequestId())){
                voiceMsgVo.setRequestId(voiceMessage.getRequestId());
            }

            // msgType为1（指令内容）或者state为4（执行失败）
            if (msgType == VoiceConstant.ExpireMsgTypeEnum.ORDERY_CONTENT.getCode() || voiceMsgVo.getState() == VoiceConstant.StateEnum.FAIL.getCode()) {
                if(voiceMsgVo.getUpdateTime()==null) {
                    voiceMsgVo.setUpdateTime(voiceMsgVo.getCreateTime());
                }
                voiceMsgVoList.add(voiceMsgVo);
                continue;
            }

            // msgType为4或者5，即为录音文件的时候
            if (msgType == VoiceConstant.ExpireMsgTypeEnum.VOICE_FILE.getCode() || msgType == VoiceConstant.ExpireMsgTypeEnum.DELAY_NO_MORE.getCode()) {
                // 构建查询tVoice表的条件构造器
                VoiceReqDto voiceReq = new VoiceReqDto();
                if (voiceMessage.getVoiceType() == VoiceConstant.VoiceTypeEnum.AUTO_RECORD.getCode()) {
                    // 自动录音只返回前3条
                    voiceReq.setPageSize(3);
                } else {
                    // 手动录音都展示出来
                    voiceReq.setPageSize(20);
                }
                voiceReq.setImei(voiceMessage.getImei());

                Boolean isTr11 = checkMachineTypeTr11(voiceMessage.getImei());
                if (isTr11){
                    if (!Objects.isNull(voiceMessage.getRequestId())){
                        voiceReq.setRequestId(voiceMessage.getRequestId());
                        Integer autoCount = voiceService.getBaseVoiceByMapCount(voiceReq);
                        if (autoCount > 0) {
                            List<VoicePo> voiceList = voiceService.getTopByByMap(voiceReq);
                            voiceMsgVo.setVoices(voiceList);
                        }
                        voiceMsgVo.setVoiceCount(autoCount);
                    }
                } else {
                    voiceReq.setStartDate(voiceMessage.getCreateTime());
                    voiceReq.setEndDate(voiceMessage.getUpdateTime());
                    Integer autoCount = voiceService.getBaseVoiceByMapCount(voiceReq);
                    String updateTime= voiceService.getBaseVoiceByUpdateTime(voiceReq);
                    List<VoicePo> voiceList = new ArrayList<>(autoCount + 1);

                    if (autoCount > 0) {
                        voiceList = voiceService.getTopByByMap(voiceReq);
                    }else if (StringUtil.isNotBlank(voiceMessage.getVoiceId())){
                        VoicePo voice = voiceService.getBaseVoiceById(voiceMessage.getVoiceId());
                        if (voice != null) {
                            // 获取计算后的录音时长
                            voiceService.getCalcDuration(voice);
                            voiceList.add(voice);
                            autoCount = 1;
                        }
                    }
                    voiceMsgVo.setVoices(voiceList);
                    voiceMsgVo.setVoiceCount(autoCount);
                    if(updateTime!=null&& voiceMsgVo.getUpdateTime()==null){
                        voiceMsgVo.setUpdateTime(updateTime);
                    }
                }
                voiceMsgVoList.add(voiceMsgVo);
                continue;
            }

            if(voiceMsgVo.getUpdateTime()==null) {
                voiceMsgVo.setUpdateTime(voiceMsgVo.getCreateTime());
            }


            // 非自动录音的指令记录
            voiceMsgVoList.add(voiceMsgVo);
        }

        return voiceMsgVoList;
    }

    @Override
    public void deleteByCarIdIsNotUserId(List<Long> carIds) {
        voiceMessageDao.deleteByCarIdIsNotUserId(carIds);
    }


    @Override
    public void dealSuccessfulManualRecord() {
        String nowTime = DateTimeUtil.getUTCNowTime();

        String createTime = DateTimeUtil.add(nowTime, -10, Calendar.MINUTE);
        Map<String, Object> params = new HashMap<>();
        params.put("createTime", createTime);
        List<VoiceMessagePo> successManualRecordList = getSuccessManualRecord(params);
        if(CollectionUtils.isEmpty(successManualRecordList)){
            return;
        }
        // 每个设备只需最新的一条录音消息
        Iterator<VoiceMessagePo> iterator = successManualRecordList.iterator();
        List<String> imeis = new ArrayList<>();
        List<Long> ids = new ArrayList<>();
        while (iterator.hasNext()){
            VoiceMessagePo next = iterator.next();
            if(imeis.contains(next.getImei())){
                iterator.remove();
                continue;
            }
            imeis.add(next.getImei());
            ids.add(next.getId());
        }

        // 确保该录音是该设备最新下发的录音
        List<String> lastRecordImeis = getLastRecord(imeis, ids);
        if(!CollectionUtils.isEmpty(lastRecordImeis)){
            iterator = successManualRecordList.iterator();
            while (iterator.hasNext()){
                VoiceMessagePo next = iterator.next();
                if(lastRecordImeis.contains(next.getImei())){
                    iterator.remove();
                }
            }
        }
        for (VoiceMessagePo message : successManualRecordList) {
            String endDate = DateTimeUtil.addMinutes(message.getCreateTime(), VoiceConstant.EXPECT_TIME);
            Map<String, Object> temp = new HashMap<>();
            temp.put("startDate", message.getUpdateTime());
            temp.put("endDate", endDate);
            temp.put("imei", message.getImei());
            VoicePo voice = voiceService.getVoiceOneByMap(temp);
            if(voice == null){
                continue;
            }
            message.setUpdateTime(voice.getRecTime());
            RemoteVoiceMessageDto remoteVoiceMessageDto = new RemoteVoiceMessageDto();
            BeanUtils.copyProperties(message,remoteVoiceMessageDto);
            updateById(remoteVoiceMessageDto);
        }
    }


    public List<VoiceMessagePo> getSuccessManualRecord(Map<String, Object> map) {
        return voiceMessageDao.getSuccessManualRecord(map);
    }


    public List<String> getLastRecord(List<String> imeis, List<Long> ids){
        List<Map<String,Object>> list = new ArrayList<>();
        Map<String,Object> imeiIdMap;
        for (int i = 0; i < imeis.size(); i++) {
            imeiIdMap = new HashMap<>();
            imeiIdMap.put("imei", imeis.get(i));
            imeiIdMap.put("id", ids.get(i));
            list.add(imeiIdMap);
        }
        return voiceMessageDao.getLastRecord(list);
    }

    @Override
    public void dealDelayedManualRecord() {
        List<VoiceMessagePo> messageList = getVoiceReordResult();
        SimpleDateFormat sdf = DateTimeUtil.getUTCSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (VoiceMessagePo message : messageList) {
            // try catch，不让脏数据阻碍正确数据
            try {
                String nowTime = DateTimeUtil.getUTCNowTime();
                long diffMinute = DateTimeUtil.diffMinute(sdf, nowTime, message.getCreateTime());

                long voiceCheckTime = VoiceConstant.CHECK_TIME;
                Integer voiceExpectTime = VoiceConstant.EXPECT_TIME;
                boolean isTr11 = checkMachineTypeTr11(message.getImei());
                if (isTr11) {
                    // 此消息更新动作改到protocol
                    log.info("录音合并设备：{},TR11型号 跳过指令超时处理逻辑", message.getImei());
                    continue;
                }

                //15分钟内
                if (diffMinute >= voiceCheckTime) {
                    message.setState(VoiceConstant.StateEnum.FAIL.getCode());
                    message.setUpdateTime(nowTime);
                    message.setMsgType(VoiceConstant.ExpireMsgTypeEnum.VOICE_FILE.getCode());
                    message.setMsg(message.getMsg());
                    RemoteVoiceMessageDto remoteVoiceMessageDto = new RemoteVoiceMessageDto();
                    BeanUtils.copyProperties(message,remoteVoiceMessageDto);
                    updateById(remoteVoiceMessageDto);
                    continue;
                }

                //未来15分钟内  检查是否录音成功
                String endDate = DateTimeUtil.addMinutes(message.getCreateTime(), voiceExpectTime);
                Map<String, Object> temp = new HashMap<>();
                temp.put("startDate", message.getCreateTime());
                temp.put("endDate", endDate);
                temp.put("imei", message.getImei());
                VoicePo voice = voiceService.getVoiceOneByMap(temp);
                if (voice != null) {
                    message.setMsgType(VoiceConstant.ExpireMsgTypeEnum.VOICE_FILE.getCode());
                    message.setState(VoiceConstant.StateEnum.SUCCESS.getCode());
                    message.setUpdateTime(voice.getRecTime());
                    //关联录音
                    message.setVoiceId(voice.getVoiceId());
                    message.setMsg(message.getMsg());
                    RemoteVoiceMessageDto remoteVoiceMessageDto = new RemoteVoiceMessageDto();
                    BeanUtils.copyProperties(message,remoteVoiceMessageDto);
                    updateById(remoteVoiceMessageDto);
                    log.info("设备：{},录音指令执行成功！voiceId:{},voiceMessage:{}", message.getImei(),voice.getVoiceId(),JSONObject.toJSONString(message));
                    log.info("录音消息编号{} 的状态（state）更新为{}", message.getId(), message.getState());
                    continue;
                }
            } catch (Exception e) {
                log.error("处理延迟手动录音结果失败, message: [{}], caused by", JSONUtil.toJsonStr(message), e);
            }
        }
    }

    @Override
    public VoiceMessagePo getLastMessage(Map<String, Object> paramsMap) {
        return voiceMessageDao.getLastMessage(paramsMap);
    }

    /**
     * 判断是否是合并录音设备指令
     * @param imei
     * @return
     */
    private boolean checkMachineTypeTr11(String imei) {
        String typeStr = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_TYPE);
        String[] typeSplit = typeStr.split(",");
        if (typeSplit.length > 0){
            Integer machineType = Integer.valueOf(typeSplit[0]);
            return machineType.equals(MachineTypeID.TR11);
        }
        return false;
    }


    @Override
    public Integer updateVoiceMessageByMap(Map<String, Object> params) {
        return voiceMessageDao.updateVoiceMessageByMap(params);
    }

    public List<VoiceMessagePo> getVoiceReordResult() {
        return voiceMessageDao.getVoiceReordResult();
    }
}
