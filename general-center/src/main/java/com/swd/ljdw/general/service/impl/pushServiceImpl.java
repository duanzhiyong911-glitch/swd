package com.swd.ljdw.general.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.jpush.api.JPushClient;
import cn.jpush.api.push.PushResult;
import cn.jpush.api.push.model.Message;
import cn.jpush.api.push.model.Options;
import cn.jpush.api.push.model.Platform;
import cn.jpush.api.push.model.PushPayload;
import cn.jpush.api.push.model.audience.Audience;
import cn.jpush.api.push.model.notification.AndroidNotification;
import cn.jpush.api.push.model.notification.IosNotification;
import cn.jpush.api.push.model.notification.Notification;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.alarm.RemoteAppPushService;
import com.swd.ljdw.commons.constant.MsgPushParamConstant;
import com.swd.ljdw.commons.enums.PushTopicEnum;
import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.config.push.JGPushUtilConfig;
import com.swd.ljdw.general.constant.AppPushType;
import com.swd.ljdw.general.entity.dto.mq.AppPushMsgDto;
import com.swd.ljdw.general.entity.dto.mq.push.PushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.PushVO;
import com.swd.ljdw.general.entity.dto.mq.push.fcm.FCMPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.honor.HonorPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.huawei.HuaweiPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.ios.IOSPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.jg.JGPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.oppo.OppoPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.vivo.VivoPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.xiaomi.XiaomiPushDTO;
import com.swd.ljdw.general.entity.pojo.AppPushConfig;
import com.swd.ljdw.general.service.AppPushConfigService;
import com.swd.ljdw.general.service.PushDTOBuilder;
import com.swd.ljdw.general.service.PushService;
import com.swd.ljdw.general.service.mq.remote.common.RemoteCommonConstant;
import com.swd.ljdw.general.strategy.PushContext;
import com.swd.ljdw.general.util.Base64Util;
import com.swd.ljdw.general.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 极光推送
 * @author Leon
 * 2018年9月28日 下午1:59:21
 */
@Slf4j
@Service
public class pushServiceImpl implements PushService, EnvironmentAware {

	private static final List<Integer> NEED_BASE64_PUSH_TYPE = Lists.newArrayList(PushTypeEnum.HONOR.getId(), PushTypeEnum.VIVO.getId(),
			PushTypeEnum.HUAWEI.getId(), PushTypeEnum.XIAOMI.getId(), PushTypeEnum.OPPO.getId());
	
	public static final HashMap<Integer, String> topicMap = new HashMap<>();
	
	public static final Map<Integer, PushDTOBuilder> pushDTOBuilders = new HashMap<>();
	
	@Value("${jpush.isProduction}")
	private Boolean isProduction;
	@Value("${jpush.applications}")
	private String applications;

	private Environment environment;

	@Autowired
	private RemoteAppPushService remoteAppPushService;
	
	@Autowired
	private PushContext pushContext;

	@Resource
	private AppPushConfigService appPushConfigService;

	public static final Map<Integer, JPushClient> JPUSH_CLIENT_MAP = new HashMap<>();

	@Override
	public void setEnvironment(Environment environment) {
		this.environment = environment;
	}

	@PostConstruct
	public void init(){
		if(CharSequenceUtil.isBlank(applications)){
			log.error("应用设置为空！");
			return;
		}
		for(String type : applications.split(",")){
			String clientTypeStr = environment.getProperty(CharSequenceUtil.format("jpush.{}.clientType",type));
			String masterSecret = environment.getProperty(CharSequenceUtil.format("jpush.{}.masterSecret",type));
			String appKey = environment.getProperty(CharSequenceUtil.format("jpush.{}.appKey",type));
			if(StringUtils.isNotBlank(clientTypeStr)
					&& StringUtils.isNotBlank(masterSecret)
					&& StringUtils.isNotBlank(appKey) ){
				JPUSH_CLIENT_MAP.put(Integer.valueOf(clientTypeStr), new JPushClient(masterSecret, appKey));
				log.info(CharSequenceUtil.format("{}推送信息加载成功！"),type);
			}else {
				log.error(CharSequenceUtil.format("{}推送信息加载失败！",type));
			}
		}
		JGPushUtilConfig.init(environment);
	}
	
	@PostConstruct
	public void initPushBuilders() {
		// 初始化推送类型构造器
		pushDTOBuilders.put(PushTypeEnum.APNS_IOS.getId(), (appPushMsgDto, topic, otherParams) -> buildIosPushDTO(appPushMsgDto, topic));
		pushDTOBuilders.put(PushTypeEnum.FCM_ANDROID.getId(), (appPushMsgDto, topic, otherParams) -> buildFcmPushDTO(appPushMsgDto));
		pushDTOBuilders.put(PushTypeEnum.HUAWEI.getId(), (appPushMsgDto, topic, otherParams) -> buildHuaweiPushDTO(appPushMsgDto));
		pushDTOBuilders.put(PushTypeEnum.XIAOMI.getId(), (appPushMsgDto, topic, otherParams) -> buildXiaomiPushDTO(appPushMsgDto));
		pushDTOBuilders.put(PushTypeEnum.HONOR.getId(), (appPushMsgDto, topic, otherParams) -> buildHonorPushDTO(appPushMsgDto));
		pushDTOBuilders.put(PushTypeEnum.OPPO.getId(), (appPushMsgDto, topic, otherParams) -> buildOppoPushDTO(appPushMsgDto));
		pushDTOBuilders.put(PushTypeEnum.VIVO.getId(), (appPushMsgDto, topic, otherParams) -> buildVivoPushDTO(appPushMsgDto));
		pushDTOBuilders.put(PushTypeEnum.JI_GUANG.getId(), (appPushMsgDto, topic, otherParams) -> buildJGPushDTO(appPushMsgDto, (Boolean) otherParams[0]));
	}

	@Override
	public void sendToRegistrationId(AppPushMsgDto appPushMsgDto) {
		try {
			PushPayload pushPayload = buildPushPayload(appPushMsgDto);
			
			JPushClient pushClient = JPUSH_CLIENT_MAP.get(appPushMsgDto.getClientType());
			if (Objects.isNull(pushClient)) {
				log.warn("未知客户端类型"+appPushMsgDto.getClientType());
				return;
			}
			PushResult pushResult = pushClient.sendPush(pushPayload);
			log.info("极光推送结果="+pushResult.toString());
			if (pushResult.getResponseCode() != 200) {
				log.warn("推送异常code="+pushResult.getResponseCode());
			}
		} catch (Exception e) {
			log.error("推送异常", e);
			remoteAppPushService.invalidBound(appPushMsgDto.getRegistrationId());
			log.warn("删除无效推送id="+appPushMsgDto.getRegistrationId()  + "  通知标题: "  +  appPushMsgDto.getAlertContent());
		}
	}
	
	@Override
	public void handlePush(AppPushMsgDto appPushMsgDto) {
		Integer pushType = appPushMsgDto.getPushType();
		String topic = getTopic(appPushMsgDto.getClientType());
		log.info("推送类型：{}, clientId: {}, 消息标题：{}，消息内容：{}", pushType, appPushMsgDto.getRegistrationId(), appPushMsgDto.getMsgTitle(), appPushMsgDto.getMsgContent());
		
		// todo 推送记录是否需要保存，视产品，目前B端的用处很少
		
		PushDTO pushDTO = null;
		boolean commonFlag = true;
		if (Objects.nonNull(pushType)) {
			// 默认极光
			PushDTOBuilder builder = pushDTOBuilders.getOrDefault(pushType, pushDTOBuilders.get(PushTypeEnum.JI_GUANG.getId()));
			if (PushTypeEnum.APNS_IOS.getId().equals(pushType) && StringUtil.isNotBlank(topic)) {
				pushDTO = builder.build(appPushMsgDto, topic);
			} else {
				pushDTO = builder.build(appPushMsgDto, null, commonFlag);
			}
		} else {
			pushDTO = pushDTOBuilders.get(PushTypeEnum.JI_GUANG.getId()).build(appPushMsgDto, null, commonFlag);
		}
		
		if (pushDTO != null) {
			pushDTO.setPushTypeId(pushType);
			pushDTO.setExtraParam(appPushMsgDto.getExtrasParamMap());
			// 除IOS、极光、google外，paramA、paramB都转base64
			if (NEED_BASE64_PUSH_TYPE.contains(pushType)) {
				replaceBase64(appPushMsgDto, MsgPushParamConstant.PARAM_A);
				replaceBase64(appPushMsgDto, MsgPushParamConstant.PARAM_B);
			}

			if (Objects.equals(appPushMsgDto.getClientType(), PushTopicEnum.LJDW_ANDROID.getClientTypeId())) {
				pushDTO.setIntentUrl(RemoteCommonConstant.APP_LJDW_INTENT_NAME);
			} else if (Objects.equals(appPushMsgDto.getClientType(), PushTopicEnum.ZAI_ZHE_ER.getClientTypeId())) {
				pushDTO.setIntentUrl(RemoteCommonConstant.APP_HERE_INTENT_NAME);
			}
			
			// 推送消息
			PushVO pushVO = pushContext.pushMessage(pushDTO);
			log.info("推送返回 {}", JSON.toJSONString(pushVO));

		} else {
			log.info("无此推送类型：{},消息推送失败！消息标题：{}，消息内容：{}", pushType, appPushMsgDto.getMsgTitle(), appPushMsgDto.getMsgContent());
		}
		
	}

	private static void replaceBase64(AppPushMsgDto appPushMsgDto, String paramName) {
		Object value = appPushMsgDto.getExtrasParamMap().get(paramName);
		if (Objects.nonNull(value)) {
			appPushMsgDto.getExtrasParamMap().put(paramName, Base64Util.encode(value.toString().getBytes()));
		}
	}

	/**
	 * 根据客户端类型获取推送主题
	 *
	 * @param clientType 客户端类型ID
	 * @return 返回对应客户端的推送主题字符串，如果客户端类型为空或未找到对应主题则返回null
	 */
	private String getTopic(Integer clientType) {
		if (Objects.isNull(clientType)) {
			return null;
		}
		AppPushConfig appPushConfig = appPushConfigService.getAppPushTopic(clientType, AppPushType.IOS.getPushType());
		return Optional.ofNullable(appPushConfig).map(AppPushConfig::getTopic).orElse(null);
	}
	
	private PushPayload buildPushPayload(AppPushMsgDto appPushMsgDto) {
		String soundString = getSoundString(appPushMsgDto);

		return PushPayload.newBuilder()
				// 指定要推送的平台，all代表当前应用配置了的所有平台，也可以传android等具体平台
				.setPlatform(Platform.all())
				// 指定推送的接收对象，all代表所有人，也可以指定已经设置成功的tag或alias或该应应用客户端调用接口获取到的registration
				// id
				.setAudience(Audience.registrationId(appPushMsgDto.getRegistrationId()))
				// jpush的通知，android的由jpush直接下发，iOS的由apns服务器下发，Winphone的由mpns下发
				.setNotification(Notification.newBuilder()
						// 指定当前推送的android通知
						.addPlatformNotification(AndroidNotification.newBuilder()
								.setAlert(appPushMsgDto.getAlertContent())
								.setTitle(null)
								.setPriority(2)
								// 此字段为透传字段，不会显示在通知栏。用户可以通过此字段来做一些定制需求，如特定的key传要指定跳转的页面（value）
								.addExtra("extras", appPushMsgDto.getExtrasParams())
								.build())
						// 指定当前推送的iOS通知
						.addPlatformNotification(IosNotification.newBuilder()
								// 传一个IosAlert对象，指定apns title、title、subtitle等
								.setAlert(appPushMsgDto.getAlertContent())
								// 直接传alert
								// 此项是指定此推送的badge自动加1
								.incrBadge(1)
								// 此字段的值default表示系统默认声音；传sound.caf表示此推送以项目里面打包的sound.caf声音来提醒，
								// 如果系统没有此音频则以系统默认声音提醒；此字段如果传空字符串，iOS9及以上的系统是无声音提醒，以下的系统是默认声音
								.setSound(soundString)
								// 此字段为透传字段，不会显示在通知栏。用户可以通过此字段来做一些定制需求，如特定的key传要指定跳转的页面（value）
								.addExtra("extras", appPushMsgDto.getExtrasParams())
								// 此项说明此推送是一个background推送，想了解background看：http://docs.jpush.io/client/ios_tutorials/#ios-7-background-remote-notification
								// 取消此注释，消息推送时ios将无法在锁屏情况接收
								// .setContentAvailable(true)
								.build())
						.build())
				// Platform指定了哪些平台就会像指定平台中符合推送条件的设备进行推送。 jpush的自定义消息，
				// sdk默认不做任何处理，不会有通知提示。建议看文档http://docs.jpush.io/guideline/faq/的
				// [通知与自定义消息有什么区别？]了解通知和自定义消息的区别
				.setMessage(Message.newBuilder()
						.setMsgContent(appPushMsgDto.getMsgContent())
						.setTitle(appPushMsgDto.getMsgTitle())
						.addExtra("extras", appPushMsgDto.getExtrasParams())
						.build())
				.setOptions(Options.newBuilder()
						// 此字段的值是用来指定本推送要推送的apns环境，false表示开发，true表示生产；对android和自定义消息无意义
						.setApnsProduction(isProduction)
						// 此字段是给开发者自己给推送编号，方便推送者分辨推送记录
						.setSendno(1)
						// 此字段的值是用来指定本推送的离线保存时长，如果不传此字段则默认保存一天，最多指定保留十天；
						.setTimeToLive(86400)
						.build())
				.build();
	}

	@Nullable
	private String getSoundString(AppPushMsgDto appPushMsgDto) {
		if (Objects.nonNull(appPushMsgDto.getDisturb()) && appPushMsgDto.getDisturb()) {
			return null;
		}
		String sound = Objects.toString(appPushMsgDto.getRing(), "sound");
		return sound + ".caf";
	}
	
	private PushDTO buildVivoPushDTO(AppPushMsgDto appPushMsgDto) {
		VivoPushDTO vivoPushDTO = new VivoPushDTO();
		vivoPushDTO.setTitle(appPushMsgDto.getMsgTitle());
		vivoPushDTO.setBody(appPushMsgDto.getMsgContent());
		vivoPushDTO.setClientId(appPushMsgDto.getRegistrationId());
		vivoPushDTO.setConfigName("client" + appPushMsgDto.getClientType());
		return vivoPushDTO;
	}
	
	private PushDTO buildOppoPushDTO(AppPushMsgDto appPushMsgDto) {
		OppoPushDTO oppoPushDTO = new OppoPushDTO();
		oppoPushDTO.setTitle(appPushMsgDto.getMsgTitle());
		oppoPushDTO.setBody(appPushMsgDto.getMsgContent());
		oppoPushDTO.setClientId(appPushMsgDto.getRegistrationId());
		oppoPushDTO.setConfigName("client" + appPushMsgDto.getClientType());
		return oppoPushDTO;
	}
	
	private PushDTO buildHonorPushDTO(AppPushMsgDto appPushMsgDto) {
		HonorPushDTO honorPushDTO = new HonorPushDTO();
		honorPushDTO.setTitle(appPushMsgDto.getMsgTitle());
		honorPushDTO.setBody(appPushMsgDto.getMsgContent());
		honorPushDTO.setClientId(appPushMsgDto.getRegistrationId());
		honorPushDTO.setConfigName("client" + appPushMsgDto.getClientType());
		return honorPushDTO;
	}
	
	private PushDTO buildXiaomiPushDTO(AppPushMsgDto appPushMsgDto) {
		XiaomiPushDTO xiaomiPushDTO = new XiaomiPushDTO();
		xiaomiPushDTO.setTitle(appPushMsgDto.getMsgTitle());
		xiaomiPushDTO.setBody(appPushMsgDto.getMsgContent());
		xiaomiPushDTO.setClientId(appPushMsgDto.getRegistrationId());
		xiaomiPushDTO.setConfigName("client" + appPushMsgDto.getClientType());
		return xiaomiPushDTO;
	}
	
	private PushDTO buildHuaweiPushDTO(AppPushMsgDto appPushMsgDto) {
		HuaweiPushDTO huaweiPushDTO = new HuaweiPushDTO();
		huaweiPushDTO.setTitle(appPushMsgDto.getMsgTitle());
		huaweiPushDTO.setBody(appPushMsgDto.getMsgContent());
		huaweiPushDTO.setClientId(appPushMsgDto.getRegistrationId());
		huaweiPushDTO.setConfigName("client" + appPushMsgDto.getClientType());
		return huaweiPushDTO;
	}
	
	private PushDTO buildJGPushDTO(AppPushMsgDto appPushMsgDto, Boolean commonFlag) {
		String notification_title = appPushMsgDto.getMsgContent();
		// 好友邀请，好友通知通用消息需要拼装特殊处理
		if (commonFlag) {
			//标题和内容拼接成notification_title
			if (StringUtils.isNotEmpty(appPushMsgDto.getMsgTitle())) {
				notification_title = appPushMsgDto.getMsgTitle() + "\n" + appPushMsgDto.getMsgContent();
			}
		}
		
		JGPushDTO jgPushDTO = new JGPushDTO();
		jgPushDTO.setClientType(appPushMsgDto.getClientType());
		jgPushDTO.setRegistrationId(appPushMsgDto.getRegistrationId());
		jgPushDTO.setNotification_title(notification_title);
		jgPushDTO.setMsg_title(appPushMsgDto.getMsgTitle());
		jgPushDTO.setMsg_content(appPushMsgDto.getMsgContent());
		jgPushDTO.setExtrasparam(appPushMsgDto.getExtrasParams());
		jgPushDTO.setRing(appPushMsgDto.getRing());
		jgPushDTO.setDisturb(appPushMsgDto.getDisturb());

		if (! appPushMsgDto.getExtrasParamMap().isEmpty()) {
			Map<String, Object> extrasParamMap = appPushMsgDto.getExtrasParamMap();
			Object fkIdTypeObj  = extrasParamMap.getOrDefault(MsgPushParamConstant.FK_ID_TYPE, null);
			Object fkIdObj  = extrasParamMap.getOrDefault(MsgPushParamConstant.FK_ID, null);
			if (Objects.nonNull(fkIdTypeObj)) {
				jgPushDTO.setFkIdType(Integer.valueOf(fkIdTypeObj.toString()));
			}
			if (Objects.nonNull(fkIdObj)){
				jgPushDTO.setFkId(Long.valueOf(fkIdObj.toString()));
			}
		}

		return jgPushDTO;
	}
	
	private PushDTO buildFcmPushDTO(AppPushMsgDto appPushMsgDto) {
		FCMPushDTO fcmPushDTO = new FCMPushDTO();
		fcmPushDTO.setAlterTitle(appPushMsgDto.getMsgTitle());
		fcmPushDTO.setAlterBody(appPushMsgDto.getMsgContent());
		fcmPushDTO.setDeviceToken(appPushMsgDto.getRegistrationId());
		fcmPushDTO.setSound(String.valueOf(appPushMsgDto.getRing()));
		fcmPushDTO.setCustomProperty(appPushMsgDto.getExtrasParamMap());
		// 根据定制用户推送
		fcmPushDTO.setAppName("customUser_" + appPushMsgDto.getClientType());

		if (! appPushMsgDto.getExtrasParamMap().isEmpty()) {
			Map<String, Object> extrasParamMap = appPushMsgDto.getExtrasParamMap();
			Object fkIdTypeObj  = extrasParamMap.getOrDefault(MsgPushParamConstant.FK_ID_TYPE, null);
			Object fkIdObj  = extrasParamMap.getOrDefault(MsgPushParamConstant.FK_ID, null);
			if (Objects.nonNull(fkIdTypeObj)) {
				fcmPushDTO.setFkIdType(Integer.valueOf(fkIdTypeObj.toString()));
			}
			if (Objects.nonNull(fkIdObj)){
				fcmPushDTO.setFkId(Long.valueOf(fkIdObj.toString()));
			}
		}

		return fcmPushDTO;
	}
	
	private PushDTO buildIosPushDTO(AppPushMsgDto appPushMsgDto, String topic) {
		IOSPushDTO iosPushDTO = new IOSPushDTO();
		iosPushDTO.setAlertTitle(appPushMsgDto.getMsgTitle());
		iosPushDTO.setTopic(topic);
		iosPushDTO.setAlertBody(appPushMsgDto.getMsgContent());
		iosPushDTO.setDeviceToken(appPushMsgDto.getRegistrationId());
		iosPushDTO.setSound(String.valueOf(appPushMsgDto.getRing()));
		iosPushDTO.setCustomProperty(appPushMsgDto.getExtrasParamMap());
		// 根据定制用户推送
		iosPushDTO.setAppName("customUser_" + appPushMsgDto.getClientType());

		if (! appPushMsgDto.getExtrasParamMap().isEmpty()) {
			Map<String, Object> extrasParamMap = appPushMsgDto.getExtrasParamMap();
			Object fkIdTypeObj  = extrasParamMap.getOrDefault(MsgPushParamConstant.FK_ID_TYPE, null);
			Object fkIdObj  = extrasParamMap.getOrDefault(MsgPushParamConstant.FK_ID, null);
			if (Objects.nonNull(fkIdTypeObj)) {
				iosPushDTO.setFkIdType(Integer.valueOf(fkIdTypeObj.toString()));
			}
			if (Objects.nonNull(fkIdObj)){
				iosPushDTO.setFkId(Long.valueOf(fkIdObj.toString()));
			}
		}
		return iosPushDTO;
	}

}
