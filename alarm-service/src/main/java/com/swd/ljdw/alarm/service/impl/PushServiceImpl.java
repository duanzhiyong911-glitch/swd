package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.constant.AttachmentConstant;
import com.swd.ljdw.alarm.constant.CnByGwLocation;
import com.swd.ljdw.alarm.constant.traslate.EmailTemplate;
import com.swd.ljdw.alarm.entity.dto.mq.CarAlarmDto;
import com.swd.ljdw.alarm.entity.dto.mq.EmailPushDto;
import com.swd.ljdw.alarm.entity.po.UserMsgPushRule;
import com.swd.ljdw.alarm.feign.CustomAppService;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.DoorContactConstant;
import com.swd.ljdw.commons.constant.EmailChannelConstant;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.enums.AlarmTypeTranslate;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
public class PushServiceImpl implements PushService {

    @Autowired
    private UserMsgPushRuleService userMsgPushRuleService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private DeviceService deviceService;

    @Autowired
    private UserService userService;

    @Autowired
    private Environment environment;

    @Autowired
    private LanguageTransService languageTransService;

    @Autowired
    private MQProducer mqProducer;
    @Resource
    private MileageConvertService mileageConvertService;

    @Autowired
    private CustomAppService customAppService;

    @Override
    public void handlePushEmail(List<CarAlarmDto> carAlarms, Long userId, Long entId) {

        //用户设置的全局长度单位
        String speedUnit = mileageConvertService.getSpeedUnit(userId);

        //有邮件推送设置，且为打开的数据
        for (CarAlarmDto carAlarm : carAlarms) {
            String imei = deviceService.getImeiByCarId(carAlarm.getCarId());
            Integer timeZone = userService.getTimeZoneByFkId(carAlarm.getFkId(), carAlarm.getFkIdType());
            carAlarm.setAlarmTime(DateTimeUtil.converUtC0ToLoaclTime(carAlarm.getAlarmTime(), timeZone));
            UserMsgPushRule pushRule = userMsgPushRuleService.getByFkId(carAlarm.getFkId(), carAlarm.getFkIdType());
            //推送收件人
            String recipients = pushRule.getEmailAddress();
            if (StringUtils.isBlank(recipients)) {
                log.warn("imei:{},fkId:[{}],fkIdType:[{}],未设置收件人，不进行邮件推送", imei,carAlarm.getFkId(), carAlarm.getFkIdType());
                continue;
            }
            String timePeriod = pushRule.getPushUTCTimePeriod();
            //推送时间
            boolean isPushTime = false;
            if (timePeriod != null) {
                double utcHour = Double.parseDouble(DateTimeUtil.getUTCHour());
                //开始结束时间段
                String[] periodSpans = timePeriod.split(";");
                //时区转换，一个时间段可能会拆分为2个时间段。BJ 6-9 ===>UTC 22-1 拆分为22,23|0,1
                for (String periodSpan : periodSpans) {
                    String[] periods = periodSpan.split("\\|");
                    for (String period : periods) {
                        String[] timeSpan = period.split(",");
                        double startHour = Double.parseDouble(timeSpan[0]);
                        double endHour = Double.parseDouble(timeSpan[1]);
                        if (utcHour >= startHour && utcHour <= endHour) {
                            isPushTime = true;
                            break;
                        }
                    }
                }
            }
            if (!isPushTime) {
                log.warn("imei:{},UTC时间{}，不进行邮件推送; fkId:[{}],fkIdType:[{}];pushUTCTime:{}", imei,DateTimeUtil.getUTCNowTime(), carAlarm.getFkId(), carAlarm.getFkIdType(), pushRule.getPushUTCTimePeriod());
                continue;
            }

            String langCode = LangConstant.getLanCode(pushRule.getLang());
            Integer transCode = AlarmTypeTranslate.getTransCodeByType(carAlarm.getAlarmType());
            String alarm;
            if (langCode.equals("cn") || langCode.equals("hk")) {
                alarm = languageTransService.translate(AlarmTypeTranslate.TRANS_TYPE, transCode, langCode);
            } else {
                alarm = languageTransService.translate(AlarmTypeTranslate.TRANS_TYPE, transCode, "en");
            }

            String fenceName = "";
            // 获取出围栏名称
            if(carAlarm.getAlarmType() == 26 || carAlarm.getAlarmType() == 27){
                String remark = carAlarm.getRemark();
                String[] split = remark.split(",");
                fenceName = "("+split[0]+")";
            }

            //获取定位地址
            String locationUrl = getAddressByManualSpell(carAlarm.getLat(), carAlarm.getLon(), langCode, entId);

            Map<Integer, String> translate = languageTransService.translate(EmailTemplate.TRANS_TYPE, EmailTemplate.TRANS_CODE_LIST, langCode);
            String hello = translate.get(EmailTemplate.HELLO.getTransCode());
            String notice = translate.get(EmailTemplate.NOTICE.getTransCode());
            String machineName = translate.get(EmailTemplate.MACHINE_NAME.getTransCode());
            String alarmType = translate.get(EmailTemplate.ALARM_TYPE.getTransCode());
            String alarmTime = translate.get(EmailTemplate.ALARM_TIME.getTransCode());
            String speed = translate.get(EmailTemplate.SPEED.getTransCode());
            String speedLimit = translate.get(EmailTemplate.SPEED_LIMIT.getTransCode());
            String place = translate.get(EmailTemplate.PLACE.getTransCode());
            String doNotReply = translate.get(EmailTemplate.DO_NOT_REPLY.getTransCode());
            String videoOrPhoto = translate.get(EmailTemplate.VIDEO_PHOTO.getTransCode());
            String showLink = translate.get(EmailTemplate.SHOW_LINK.getTransCode());
            String linkValidityPeriod = translate.get(EmailTemplate.LINK_VALIDITY_PERIOD.getTransCode());
            String valueLoad = translate.get(EmailTemplate.HEAVY_DUTY.getTransCode());
            String doorContact = translate.get(EmailTemplate.DOOR_CONTACT.getTransCode());

            // Date s = DateTimeUtil.UTCStringToDateTime(carAlarm.getAlarmTime());
            // String alarmTimeDateTime = DateTimeUtil.DateTimeToString(s);

            //将speed、speedLimit按照 系统设置单位进行换算
            BigDecimal speedValue      = convertSpeedByUnit(carAlarm.getSpeed(),speedUnit);
            BigDecimal speedLimitValue = convertSpeedByUnit(carAlarm.getSpeedLimit(),speedUnit);

            String speedLimitItem = carAlarm.getAlarmType().equals(AlarmTypeConstant.ALARM_TYPE_FENCE_OVER_SPEED_ALARM)
                    ? speedLimit + ":" + speedLimitValue.toPlainString() + speedUnit +"<br>" : "";

            String title = carAlarm.getMachineName() + ":" + alarm+ fenceName;
            String context = null;
            if (AlarmTypeConstant.ALARM_TYPE_OVER_LOAD.equals(carAlarm.getAlarmType()) || AlarmTypeConstant.ALARM_TYPE_NO_LOAD.equals(carAlarm.getAlarmType())){
                context = hello + "<br><br>   "
                        + notice + "<br><br>"
                        + machineName + ":" + carAlarm.getMachineName() + "<br> "
                        + "IMEI:" + imei + "<br>"
                        + alarmType + ":" + alarm + fenceName +  "<br>"
                        + alarmTime + ":" + carAlarm.getAlarmTime() + "<br>"
                        + valueLoad + ":" + carAlarm.getRemark() + " t" + "<br>"
                        + speed + ":" + carAlarm.getSpeed() + "km/h<br>"
                        + place + ":" + "<a href = '" + locationUrl + "'>"+showLink+"</a>" + "<br><br>  "
                        + doNotReply;
            } else {
                context = hello + "<br><br>   " + notice + "<br><br>" + machineName + ":" + carAlarm.getMachineName() + "<br> " +
                        "IMEI:" + imei + "<br>" + alarmType + ":" + alarm + fenceName + "<br>" + alarmTime + ":" + carAlarm.getAlarmTime() + "<br>";
                if (AlarmTypeConstant.DOOR_CONTACT_ALARM_LIST.contains(carAlarm.getAlarmType())) {
                    HashMap exDataMap = JSONObject.parseObject(carAlarm.getExtData(), HashMap.class);
                    String doorName = (String) exDataMap.get(DoorContactConstant.DOOR_NAME);
                    Integer doorContactNumber = (Integer) exDataMap.get(DoorContactConstant.DOOR_CONTACT_NUMBER);
                    context = context + doorContact + ":" + doorContact + doorContactNumber + "（" + doorName + "）" + "<br> ";
                }
                context = context + speed + ":" + speedValue.toPlainString() + speedUnit + "<br>" +
                        speedLimitItem + place + ":" + "<a href = '" + locationUrl + "'>" + showLink + "</a>" + "<br><br>  " + doNotReply;
            }
            String attachmentBatchId = carAlarm.getAttachmentBatchId();
            if (StringUtils.isNotBlank(attachmentBatchId)) {
                long id = IdUtil.getSnowflakeNextId();
                String attachmentUrl = getAttachmentUrl(id);
                //保留七天
                redisUtils.set(AttachmentConstant.ATTACHMENT_BATCH_KEY + id, attachmentBatchId, AttachmentConstant.KEEP_TIME);
                DateTime alarmDateTime = DateUtil.parse(carAlarm.getAlarmTime());
                DateTime validityPeriod = DateUtil.offsetDay(alarmDateTime, 7);
                context = hello + "<br><br>   " + notice + "<br><br>" + machineName + ":" + carAlarm.getMachineName() + "<br> " +
                        "IMEI:" + imei + "<br>" + alarmType + ":" + alarm + fenceName + "<br>" + alarmTime + ":" + carAlarm.getAlarmTime() + "<br>" + speed + ":" + speedValue.toPlainString() + speedUnit+"<br>" +
                        speedLimitItem +place + ":" + "<a href = '" + locationUrl + "'>"+showLink+"</a>" + "<br>" + videoOrPhoto + ":" + "<a href = '" + attachmentUrl + "'>"+showLink+"</a>" + "（"+linkValidityPeriod+"：" + validityPeriod.toString(DatePattern.NORM_DATE_FORMAT) + "）" + "<br><br>  " + doNotReply;
            }
            for (String recipient : recipients.split(";")) {
                EmailPushDto emailPushDto = new EmailPushDto(title, context, recipient, EmailChannelConstant.COMMON);
                mqProducer.sendEmailPush(JSON.toJSONString(emailPushDto));
            }
        }
    }

    /**
     * 根据单位将速度转换为对应的单位的里程
     */
    private BigDecimal convertSpeedByUnit (BigDecimal speed, String unit) {

        if (Objects.isNull(speed) || StringUtils.isBlank(unit)) {
            return BigDecimal.ZERO;
        }
        BigDecimal convertResult;
        //长度单位为英里时 km/h转 英里
        if (! org.apache.commons.lang3.StringUtils.equals(unit, MileageConstant.KILOMETER_PER_HOUR)) {
            SpeedConvertDTO speedConvertDTO = mileageConvertService.kmh2Mph(speed);
            convertResult = speedConvertDTO.getSpeed().setScale(2, RoundingMode.FLOOR);
        } else {
            convertResult = speed.setScale(2, RoundingMode.FLOOR);
        }
        if (convertResult.stripTrailingZeros().scale() <= 0) {
            return convertResult.stripTrailingZeros();
        }
        return convertResult;
    }

    private String getAttachmentUrl(Long temporaryId) {
        String videoOrPictureUrl = environment.getProperty("attachment.videoOrPictureUrl");
        if (CharSequenceUtil.isBlank(videoOrPictureUrl)) {
            log.error("附件配置错误！");
            return null;
        }
        return videoOrPictureUrl + temporaryId;
    }

    public String getAddressByManualSpell(Double lat, Double lon, String lang, Long entId) {
        String location = CnByGwLocation.gwLocationUrl + "q=" + lat + "," + lon;

        if (lang.contains("cn")) { //国内
            //国内
            String domainName = customAppService.getAppDomainName(entId);
            location = domainName + "/page/baiduPosition.html?lat=" + lat + "&lng=" + lon;
        }
        return location;
    }
}