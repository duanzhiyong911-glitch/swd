package com.swd.ljdw.device.elasticjob;

import com.alibaba.fastjson.JSONObject;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.helper.MsgPushHelper;
import com.swd.ljdw.api.pojo.alarm.RemoteUserPushInfoVo;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.MsgPushParamConstant;
import com.swd.ljdw.commons.constant.MsgPushTransConstant;
import com.swd.ljdw.commons.constant.MsgPushTypeConstant;
import com.swd.ljdw.commons.pojo.AppPush;
import com.swd.ljdw.commons.pojo.AppPushMsgDto;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ShardingIdHandlerUtil;
import com.swd.ljdw.commons.util.UserPushInfoUtils;
import com.swd.ljdw.device.constant.MaintainConstant;
import com.swd.ljdw.device.constant.UserMsgDigestKindConstant;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.mid.UserMsgDigestDto;
import com.swd.ljdw.device.entity.po.CarRemind;
import com.swd.ljdw.device.entity.po.CarRemindMsg;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.feign.UserMsgDigestService;
import com.swd.ljdw.device.service.CarRemindMsgService;
import com.swd.ljdw.device.service.CarRemindPushRuleService;
import com.swd.ljdw.device.service.CarRemindService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

//2025年2月6日15:27:30，调整为1天执行一次，每天凌晨1点执行
//2025年2月7日17:41:30，调整回1分钟执行一次

/**
 * @Description
 * 生成到期提醒消息并发送MQ
 * @Author ZCone
 * @Since 2023/8/7 9:58
 */
@Slf4j
@Component
@CustomJob(cron = "0 0/1 * * * ?",
       jobStrategy = JobStrategy.SIMPLE)
public class GenerateRemindMsgJob extends BaseSimpleJob {

    @Autowired
    private CarRemindService carRemindService;
    @Autowired
    private CarService carService;
    @Autowired
    private CarRemindMsgService carRemindMsgService;
    @Autowired
    private UserMsgDigestService userMsgDigestService;
    @Autowired
    private CarRemindPushRuleService carRemindPushRuleService;
    @Autowired
    private MachineTypeService machineTypeService;
    @Autowired(required = false)
    private MsgPushHelper msgPushHelper;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        generateRemindMsg();
        long end = System.currentTimeMillis();
        log.info("生成到期提醒消息并发送MQ！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
    }

    /**
     * 生成到期提醒消息并发送MQ
     * */
    public void generateRemindMsg() {
        List<Integer> dayIntervals = MaintainConstant.getCarRemindInterval();
        Integer offsetMin = MaintainConstant.getCarRemindOffsetMin();
        for(int i=0;i<dayIntervals.size();i++) {
            if(i==0) {
                genRemindMsgByDayInterval(true,false,null,dayIntervals.get(i),offsetMin);
                continue;
            }
            if(i==dayIntervals.size()-1) {
                genRemindMsgByDayInterval(false,true,dayIntervals.get(i-1),dayIntervals.get(i),offsetMin);
                break;
            }
            genRemindMsgByDayInterval(false,false,dayIntervals.get(i-1),dayIntervals.get(i),offsetMin);
        }
    }

    /**
     * @param dayInterval
     * @param firstFlag
     */
    private void genRemindMsgByDayInterval(Boolean firstFlag, Boolean lastFlag, Integer preDayInterval, Integer dayInterval, Integer offsetMin) {
        //分批(最多1000条)查出全部数据，分批(最多100条)进行处理
        while(true) {
            List<CarRemind> carReminds = carRemindService.listRemindByDayInterval(firstFlag, lastFlag, preDayInterval, dayInterval, offsetMin);
            if(carReminds==null||carReminds.size()==0) {
                break;
            }

            log.info("加载到期提醒总数["+carReminds.size()+"]");
            Integer totalSize = carReminds.size();
            Integer batchSize = 100;
            if(totalSize<=batchSize) {
                genRemindMsgProcess(carReminds,dayInterval);
                return;
            }
            //实际数量多于100就分批处理
            Integer sectionCount = totalSize/batchSize;
            if(sectionCount*batchSize<totalSize) {
                sectionCount++;
            }
            int startIndex = 0;
            int endIndex = 0;
            List<CarRemind> subList = new ArrayList<CarRemind>(batchSize);
            boolean isReturn = false;
            for(int i=0;i<sectionCount;i++) {
                startIndex = i*batchSize;
                endIndex = (i+1)*batchSize-1;
                if(endIndex>(totalSize-1)) {
                    endIndex = totalSize-1;
                    isReturn = true;
                }
                subList = carReminds.subList(startIndex, endIndex+1);
                genRemindMsgProcess(subList,dayInterval);
                if(isReturn) {
                    return;
                }
            }
        }
    }

    private void genRemindMsgProcess(List<CarRemind> carReminds, Integer dayInterval) {
        List<Long> carIds = new ArrayList<Long>(carReminds.size());
        StringBuilder carRemindIds = new StringBuilder();
        for(int i=0;i<carReminds.size();i++) {
            CarRemind carRemind = carReminds.get(i);
            carIds.add(carRemind.getCarId());

            if(i==(carReminds.size()-1)) {
                carRemindIds.append(carReminds.get(i).getCarRemindId());
            }else {
                carRemindIds.append(carReminds.get(i).getCarRemindId()+",");
            }
        }
        List<CarDto> carDtoList = carService.getByCarIds(carIds);
        Map<Long,String> namesMap = new HashMap<Long, String>();
        for(CarDto carDto : carDtoList) {
            namesMap.put(carDto.getCarId(), carDto.getMachineName());
        }

        List<CarRemindMsg> carRemindMsgs = new ArrayList<>();
        List<UserMsgDigestDto> userMsgDigestes = new ArrayList<>();
        //批量生成提醒消息
        MqMsg<List<CarRemindMsg>> mqMsg = new MqMsg<>();
        mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_REMIND);
        for(int i=0;i<carReminds.size();i++) {
            CarRemind carRemind = carReminds.get(i);
            //到期提醒的消息
            CarRemindMsg msg = new CarRemindMsg();
            String utcNowTime = DateTimeUtil.getUTCNowTime();
            msg.setRemindMsgId(StringUtil.getUUID());
            msg.setItemName(carRemind.getItemName());
            msg.setRemark(carRemind.getRemark());
            msg.setRemindTime(carRemind.getRemindTime());
            msg.setRemindTimeLocal(carRemind.getRemindTimeLocal());
            msg.setCreateTime(DateTimeUtil.getUTCNowTime());
            msg.setMachineName(namesMap.get(carRemind.getCarId()));
            msg.setFkId(carRemind.getFkId());
            msg.setFkIdType(carRemind.getFkIdType());
            msg.setCarId(carRemind.getCarId());
            msg.setReadFlag(false);
            carRemindMsgs.add(msg);
            //到期提醒的消息摘要
            UserMsgDigestDto msgDigest = new UserMsgDigestDto();
            String msgDigestUUID = ShardingIdHandlerUtil.genUserMsgDigestId(carRemind.getFkId(), carRemind.getFkIdType(), UserMsgDigestKindConstant.REMIND);
            msgDigest.setDigestId(msgDigestUUID);
            msgDigest.setTitle(msg.getMachineName()+":"+msg.getItemName());
            msgDigest.setCreateUTCTime(msg.getCreateTime());
            msgDigest.setReadFlag(msg.getReadFlag());
            msgDigest.setPrimaryKind(UserMsgDigestKindConstant.REMIND);
            msgDigest.setDetailId(msg.getRemindMsgId());
            msgDigest.setFkId(msg.getFkId());
            msgDigest.setFkIdType(msg.getFkIdType());
            userMsgDigestes.add(msgDigest);
            //更新提醒表处理时间
            carRemind.setOldRemindTime(DateTimeUtil.addDays(carRemind.getRemindTime(),-dayInterval));
            carRemindService.updateOldRemindTimeById(carRemind);
        }
        mqMsg.setData(carRemindMsgs);
        //暂时屏蔽该功能
        carRemindPushRuleService.handlePushRemindEmail(carRemindMsgs);
//        mQProducer.sendDataToAppPushMsgQueue(RocketMQConstant.TOPIC_EMAIL_PUSH_CAR_REMIND, JSONArray.toJSONString(mqMsg));
        //批量插入提醒消息
        carRemindMsgService.insertBatch(carRemindMsgs);
//		//批量更新提醒表
//		carRemindService.updateOldRemindTimeBatch(carRemindIds.toString());
        //批量插入消息摘要表
        userMsgDigestService.insertBatch(userMsgDigestes);
        push2App(carRemindMsgs, machineTypeService.getAllMap());
    }

    private void push2App(List<CarRemindMsg> carRemindMsgs, Map<Integer, MachineType> machineTypeMap) {
        Map<String, List<AppPush>> key2AppPushs = msgPushHelper.getKey2AppPush(carRemindMsgs);
        if (MapUtils.isEmpty(key2AppPushs)) {
            return;
        }

        Map<String, RemoteUserPushInfoVo> key2PushInfo = msgPushHelper.getKey2PushInfo(carRemindMsgs);
        List<Long> carIds = carRemindMsgs.stream().map(CarRemindMsg::getCarId).collect(toList());
        Map<Long, Integer> carId2MachineType = carService.getBasebyCarIds(carIds).stream()
                .collect(Collectors.toMap(CarDto::getCarId, CarDto::getMachineType));
        carRemindMsgs.forEach(v -> {
            List<AppPush> appPushes = key2AppPushs.get(UserPushInfoUtils.joinFkIdAndFkIdType(v.getFkId(), v.getFkIdType()));
            if (CollectionUtils.isEmpty(appPushes)) {
                return;
            }

            RemoteUserPushInfoVo userPushInfoVo = key2PushInfo.get(UserPushInfoUtils.joinFkIdAndFkIdType(v.getFkId(), v.getFkIdType()));
            appPushes.forEach(appPush -> msgPushHelper.sendAppIfSiteMsgPushOpen(
                    userPushInfoVo,
                    () -> buildAppPushMsg(v, userPushInfoVo, machineTypeMap.get(carId2MachineType.get(v.getCarId())), appPush)
            ));
        });
    }

    private AppPushMsgDto buildAppPushMsg(CarRemindMsg userMsgDigest, RemoteUserPushInfoVo userPushInfoVo, MachineType machineType, AppPush appPush) {
        if (Objects.isNull(appPush)) {
            return null;
        }

        Map<Integer, String> transMap = msgPushHelper.getTransMap(appPush.getLang(),
                Lists.newArrayList(MsgPushTransConstant.CODE_101008, MsgPushTransConstant.CODE_101009));

        JSONObject param = new JSONObject();
        param.put(MsgPushParamConstant.MSG, MsgPushTypeConstant.CUSTOM_MESSAGE_PUSH);
        // 透传消息id
        param.put(MsgPushParamConstant.PARAM_A, userMsgDigest.getRemindMsgId());

        String content = machineType.getMachineTypeName() + userMsgDigest.getItemName() + StringUtils.EMPTY + transMap.get(MsgPushTransConstant.CODE_101009);
        return AppPushMsgDto.builder()
                .clientType(appPush.getClientType())
                .registrationId(appPush.getClientId())
                .msgTitle(transMap.get(MsgPushTransConstant.CODE_101008))
                .msgContent(content)
                .alertContent(content)
                .extrasParams(param.toJSONString())
                .extrasParamMap(param)
                .ring(userPushInfoVo.getRing())
                .disturb(userPushInfoVo.getDisturb())
                .pushType(appPush.getPushType())
                .build();
    }

}
