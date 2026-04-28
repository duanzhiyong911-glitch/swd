package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.constant.traslate.OrderTypeConstant;
import com.swd.ljdw.alarm.entity.dto.mid.UserMsgPush;
import com.swd.ljdw.alarm.entity.dto.mq.AppPushMsgDto;
import com.swd.ljdw.alarm.entity.po.AppPush;
import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.alarm.entity.po.UserPushInfo;
import com.swd.ljdw.alarm.mapper.core.AppPushMapper;
import com.swd.ljdw.alarm.service.AppPushService;
import com.swd.ljdw.alarm.service.LanguageTransService;
import com.swd.ljdw.alarm.service.MQProducer;
import com.swd.ljdw.alarm.service.UserPushInfoService;
import com.swd.ljdw.alarm.util.CarAlarmStringUtil;
import com.swd.ljdw.alarm.util.JacksonUtils;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.pojo.user.userdto.RemoteFkIdResDto;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.MsgPushParamConstant;
import com.swd.ljdw.commons.constant.MsgPushTransConstant;
import com.swd.ljdw.commons.constant.MsgPushTypeConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.enums.AlarmTypeTranslate;
import com.swd.ljdw.commons.enums.AppPushTypeEnum;
import com.swd.ljdw.commons.enums.PushTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/8/7
 */
@Slf4j
@Service
@RefreshScope
public class AppPushServiceImpl implements AppPushService {
    @Autowired
    private AppPushMapper appPushMapper;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private UserPushInfoService userPushInfoService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private MQProducer mqProducer;

    @Value("${app.push.version:5.8.0}")
    private String checkAppPushVersion;

    @Override
    public void replaceInto(AppPush appPush) {

        AppPush dbAppPush = appPushMapper.getByClientId(appPush.getClientId());
        if (Objects.nonNull(dbAppPush)) {
            appPush.setId(dbAppPush.getId());
            appPushMapper.updateById(appPush);
        } else {
            appPushMapper.insert(appPush);
        }
        String hashId = RedisConstant.getAppPushHashId(appPush.getFkIdType(), appPush.getFkId());
        redisUtils.hset(hashId, appPush.getClientId(), JacksonUtils.getBeanToJson(appPush));
    }

    @Override
    public void update(AppPush appPush) {
        appPushMapper.update(appPush);
        String hashId = RedisConstant.getAppPushHashId(appPush.getFkIdType(), appPush.getFkId());
        redisUtils.hset(hashId, appPush.getClientId(), JacksonUtils.getBeanToJson(appPush));
    }

    @Override
    public AppPush getByClientId(String clientId) {
        return appPushMapper.getByClientId(clientId);
    }

    @Override
    public void delCache(String clientId, Long fkId, Integer fkIdType) {
        String appPushId = RedisConstant.getAppPushHashId(fkIdType, fkId);
        String oldAppPushId = RedisConstant.getAppPushId(fkIdType, fkId);
        //删除二级哈希表中的clientId字段
        redisUtils.hdel(appPushId, clientId);
        //删除旧key缓存
        redisUtils.del(oldAppPushId, clientId);
    }

    @Override
    public void del(String clientId, Long fkId, Integer fkIdType) {
        Map<String,Object> params=new HashMap<>();
        params.put("clientId", clientId);
        params.put("fkIdType", fkIdType);
        params.put("fkId", fkId);
        appPushMapper.del(params);
        delCache(clientId, fkId, fkIdType);
    }

    /**
     * 删除app终端配置信息
     * 1.根据clientId查询appPush
     * 2.删除缓存，优先删除hashId，对应json字符串
     * 3.再删除二级hashId，clientId字段，对应值
     * 4.最后删除appPush表记录
     * @param clientId
     */
    @Override
    public void del(String clientId) {
        AppPush appPush = appPushMapper.getByClientId(clientId);
        if (Objects.isNull(appPush)) {
            return;
        }
        del(clientId, appPush.getFkId(), appPush.getFkIdType());
    }

    @Override
    public AppPush getByTypeAndId(Integer fkIdType, Long fkId) {
        String appPushId = RedisConstant.getAppPushHashId(fkIdType, fkId);
        String appPushStr = redisUtils.get(appPushId);
        return JSONObject.parseObject(appPushStr, AppPush.class);
    }

    @Override
    public void handlePush(List<CarAlarm> carAlarms) {
        for (CarAlarm carAlarm : carAlarms) {
            List<AppPush> appPushes = getAppPushList(carAlarm.getFkIdType(), carAlarm.getFkId());
            if (CollectionUtil.isEmpty(appPushes)) {
                log.info("报警推送 无终端配置fkIdtType={}, fkId={}", carAlarm.getFkIdType(), carAlarm.getFkId());
                continue;
            }
            UserPushInfo pushInfo = userPushInfoService.getPushInfo(carAlarm.getFkIdType(), carAlarm.getFkId());

            //报警通知开关(新版控制app通知推送开关)
            boolean alarmNotifyOn = pushInfo.getAlarmNotify() == null || pushInfo.getAlarmNotify() == 1;
            //旧版app以及定制app控制消息推送的开关
            boolean isOpen = Optional.of(pushInfo).map(UserPushInfo::getIsOpen).orElse(Boolean.FALSE);

            for (AppPush appPush : appPushes) {
                //根据用户登录app版本走不同的开关判定逻辑，决定是否推送
                boolean isPush = checkAppPushVersion(appPush, alarmNotifyOn, isOpen);
                if (! isPush) {
                    continue;
                }
                /* 获取告警内容*/
                Integer transCode = AlarmTypeTranslate.getTransCodeByType(carAlarm.getAlarmType());
                String langCode = LangConstant.getLanCode(appPush.getLang());
                String alarm = languageTransService.translate(AlarmTypeTranslate.TRANS_TYPE, transCode, langCode);

	            String alarmMsgTranslateModel = languageTransService.translate(AlarmTypeTranslate.TRANS_TYPE, 570, langCode);
	            if (alarm != null) {
		            JSONObject param = new JSONObject();
		            param.put(MsgPushParamConstant.MSG, MsgPushTypeConstant.ALARM_TYPE_PUSH);
		            param.put("alert", carAlarm.getAlarmType());
		            param.put("type", AppPushTypeEnum.ALARM.getType());
		            param.put(MsgPushParamConstant.PARAM_A, carAlarm.getAlarmId());
		            param.put(MsgPushParamConstant.PARAM_B, carAlarm.getCarId());

		            String title = carAlarm.getMachineName() + ":" + alarm;
		            String alarmMsg = CarAlarmStringUtil.getAlarm(alarmMsgTranslateModel,carAlarm.getMachineName(), alarm);
		            AppPushMsgDto appPushMsgDto = new AppPushMsgDto();
		            appPushMsgDto.setClientType(appPush.getClientType());
		            appPushMsgDto.setRegistrationId(appPush.getClientId());
		            appPushMsgDto.setAlertContent(title);
		            appPushMsgDto.setMsgTitle(title);
		            appPushMsgDto.setMsgContent(alarmMsg);
		            appPushMsgDto.setExtrasParams(param.toJSONString());
		            appPushMsgDto.setExtrasParamMap(param);
		            appPushMsgDto.setRing(pushInfo.getRing());
		            appPushMsgDto.setDisturb(pushInfo.getDisturb());
		            appPushMsgDto.setPushType(appPush.getPushType());

                    //统一传递 fkType，以及 fkId,为后续推送失败，删除无效token做准备
                    Map<String, Object> extrasParamMap = appPushMsgDto.getExtrasParamMap();
                    extrasParamMap.put(MsgPushParamConstant.FK_ID_TYPE, carAlarm.getFkIdType());
                    extrasParamMap.put(MsgPushParamConstant.FK_ID, carAlarm.getFkId());

		            mqProducer.sendAppPushMsg(appPushMsgDto);
	            } else {
		            log.warn("alarmType=" + carAlarm.getAlarmType() + ",lang=" + appPush.getLang() + ",不能识别");
	            }
            }
        }
    }

    /**
     * 根据用户登录app版本走不同的开关判定逻辑，决定是否推送
     *
     * 判定是否存在版本信息，存在则根据版本号走不同的判定逻辑
     * 1.如果是定制app, 判定报警通知开关和消息推送开关是否都开启，开启则推送，有任意关闭则不做推送
     * 2.非定制app,
     * 2.1 判定app版本号是否<5.8.0
     * 2.1.1 版本号<5.8.0，则判定报警通知开关和消息推送开关是否都开启，开启则推送，有任意关闭则不做推送
     * 2.1.2 版本号>=5.8.0,则只判定报警开关是否开启，开启则推送，关闭则不推送
     * 版本号信息不存在，走原来逻辑 判定报警通知开关和消息推送开关是否都开启，开启则推送，有任意关闭则不做推送
     * @param appPush 终端配置信息
     * @param alarmNotifyOn 报警通知开关(新版控制app通知推送开关)
     * @param isOpen 旧版app以及定制app控制消息推送的开关
     * @return 是否推送
     */
    private boolean checkAppPushVersion (AppPush appPush, boolean alarmNotifyOn, boolean isOpen) {

        if (Objects.isNull(appPush.getAppVersion()) || Objects.isNull(appPush.getAppId())) {
            return alarmNotifyOn && isOpen;
        }
        //是否是定制化app、seeworld代表非定制app
        boolean customization = ! StringUtils.contains(appPush.getAppId().toLowerCase(), "com.seeworld.www");
        //定制app
        if (customization) {
            return alarmNotifyOn && isOpen;
        }

        //非定制app 判定app版本号是否<5.8.0
        boolean versionLessThan580 = StringUtil.compareVersion(appPush.getAppVersion(), checkAppPushVersion) < 0;
        if (versionLessThan580) {
            //版本号<5.8.0，则判定报警通知开关和消息推送开关是否都开启，开启则推送，有任意关闭则不做推送
            return alarmNotifyOn && isOpen;
        } else {
            //版本号>=5.8.0,则只判定报警开关是否开启，开启则推送，关闭则不推送
            return alarmNotifyOn;
        }
    }

    /**
     * 获取appPush列表
     * @param fkIdType 关联类型
     * @param fkId 关联id
     * @return appPush列表
     */
    private List<AppPush> getAppPushList (Integer fkIdType, Long fkId) {

        String hashId = RedisConstant.getAppPushHashId(fkIdType, fkId);
        List<AppPush> appPushes = new ArrayList<>();
        Map<String, String> appPushMap = redisUtils.hmget(hashId);
        if (! appPushMap.isEmpty()) {
            for (Map.Entry<String, String> entry : appPushMap.entrySet()) {
                appPushes.add(JSONObject.parseObject(entry.getValue(), AppPush.class));
            }
        }

        //兼容旧格式json字符串
//        String appPushJson = RedisConstant.getAppPushId(fkIdType, fkId);
//        String appPushStr = redisUtils.get(appPushJson);
//        if (Objects.nonNull(appPushStr)) {
//            AppPush appPushFromStr = JSONObject.parseObject(appPushStr, AppPush.class);
//            if (appPushMap.isEmpty()) {
//                appPushes.add(appPushFromStr);
//            } else if (! containsAppPush(appPushes, appPushFromStr)) {
//                //此处是判断旧key json配置是否与新key中存在的配置相同，若不同则添加到列表中
//                appPushes.add(appPushFromStr);
//            }
//        }

        //查询库
        if (CollectionUtil.isEmpty(appPushes)) {
            List<AppPush> appPushList = appPushMapper.getAppPush(null, fkId, fkIdType);
            appPushes.addAll(appPushList);
            Map<String, Object> values = appPushList.stream()
                    .collect(Collectors.toMap(AppPush::getClientId, JSON::toJSONString));
            redisUtils.hmset(hashId, values);
        }

        return appPushes;
    }

    /**
     * 检查列表中是否包含具有相同关键属性的AppPush对象
     * 此处是判断旧key json配置是否与新key中存在的配置相同，若不同则添加到列表中
     * @param appPushes     AppPush对象列表
     * @param targetAppPush 要检查的目标AppPush对象
     * @return 如果包含相同关键属性的对象则返回true，否则返回false
     */
    private boolean containsAppPush (List<AppPush> appPushes, AppPush targetAppPush) {
        if (appPushes == null || targetAppPush == null) {
            return false;
        }
        for (AppPush appPush : appPushes) {
            if (Objects.equals(appPush.getClientId(), targetAppPush.getClientId())
                    && Objects.equals(appPush.getFkId(), targetAppPush.getFkId())
                    && Objects.equals(appPush.getFkIdType(), targetAppPush.getFkIdType())
                    && Objects.equals(appPush.getClientType(), targetAppPush.getClientType())) {
                return true;
            }
        }
        return false;
    }



    /**
     * 推送指令发送结果
     */
    @Override
    public void handlePushOrderResponse(UserMsgPush userMsg) {
        List<AppPush> appPushes = getAppPushList(userMsg.getFkIdType(), userMsg.getFkId());
        if (CollectionUtil.isEmpty(appPushes)) {
            return;
        }
        UserPushInfo pushInfo = userPushInfoService.getPushInfo(userMsg.getFkIdType(), userMsg.getFkId());
        for (AppPush appPush : appPushes) {
            // 总开关
            if (Objects.isNull(appPush) || ! pushInfo.getIsOpen()) {
                continue;
            }
            JSONObject param = new JSONObject();
            param.put(MsgPushParamConstant.MSG, userMsg.getPushMsgType());
            param.put("state", userMsg.getState());
            param.putAll(userMsg.getExtParamMap());

            String msgTitile = userMsg.getTitle();

            // 默认为设置指令
            OrderTypeConstant orderType = OrderTypeConstant.SETTING;
            boolean           isPush    = pushInfo.getOrderNotify() == null || pushInfo.getOrderNotify() == 1;
            if (OrderTypeConstant.QUERY.getTitle().equals(msgTitile)) {
                orderType = OrderTypeConstant.QUERY;
            } else if (OrderTypeConstant.SETTING.getTitle().equals(msgTitile)) {
                orderType = OrderTypeConstant.SETTING;
            } else if (OrderTypeConstant.CONTROLLER.getTitle().equals(msgTitile)) {
                orderType = OrderTypeConstant.CONTROLLER;
            } else if (OrderTypeConstant.VOICE.getTitle().equals(msgTitile) && userMsg.getState() == 2) {
                isPush    = pushInfo.getVoiceNotify() == null || pushInfo.getVoiceNotify() == 1;
                orderType = OrderTypeConstant.VOICE;
            } else if (OrderTypeConstant.VOICE_MESSAGE.getTitle().equals(msgTitile) && userMsg.getState() == 3) {
                isPush    = pushInfo.getVoiceNotify() == null || pushInfo.getVoiceNotify() == 1;
                orderType = OrderTypeConstant.VOICE_MESSAGE;
            }

            if (isPush) {
                // 推送内容仅为提示
                String content = languageTransService.translate(TranslationTypeEnum.OTHER, MsgPushTransConstant.CODE_101019, appPush.getLang());
                String title = languageTransService.translate(OrderTypeConstant.TRANS_TYPE, orderType.getTransCode(), appPush.getLang());
                title = userMsg.getMachineName() + ":" + title;

				AppPushMsgDto appPushMsgDto = new AppPushMsgDto();
                appPushMsgDto.setClientType(appPush.getClientType());
                appPushMsgDto.setRegistrationId(appPush.getClientId());
                appPushMsgDto.setAlertContent(title);
                appPushMsgDto.setMsgTitle(title);
                appPushMsgDto.setMsgContent(content);
                appPushMsgDto.setExtrasParams(param.toJSONString());
                appPushMsgDto.setExtrasParamMap(param);
                appPushMsgDto.setRing(pushInfo.getRing());
                appPushMsgDto.setDisturb(pushInfo.getDisturb());
                appPushMsgDto.setPushType(appPush.getPushType());
                mqProducer.sendAppPushMsg(appPushMsgDto);
            }
        }
    }

    @Override
    public void delByIdAndType(Long id, Integer type) {
        String appPushId = RedisConstant.getAppPushHashId(type, id);
        redisUtils.del(appPushId);
        appPushMapper.delByIdAndType(id,type);
    }

    @Override
    public void delByIdAndTypeAndClientId (String clientId, Integer fkIdType, Long fkId) {

        List<AppPush> appPush = appPushMapper.getAppPush(clientId, fkId, fkIdType);
        if (CollectionUtil.isNotEmpty(appPush)) {
            for (AppPush push : appPush) {
                Map<String, Object> params = new HashMap<>();
                params.put("clientId", push.getClientId());
                params.put("fkIdType", push.getFkIdType());
                params.put("fkId", push.getFkId());
                appPushMapper.del(params);
            }
        }
        delCache(clientId, fkId, fkIdType);
    }

    @Override
    public List<AppPush> getBatchByStartId(Long id) {
        return appPushMapper.getBatchByStartId(id);
    }

    @Override
    public List<AppPush> getByFkIdDtos(List<RemoteFkIdResDto> fkIdDtos) {
        return appPushMapper.getByFkIdDtos(fkIdDtos);
    }


}
