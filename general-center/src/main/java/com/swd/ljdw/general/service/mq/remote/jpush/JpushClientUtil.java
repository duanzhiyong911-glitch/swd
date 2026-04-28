package com.swd.ljdw.general.service.mq.remote.jpush;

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
import com.swd.ljdw.api.feign.alarm.RemoteAppPushService;
import com.swd.ljdw.base.core.util.ApplicationContextUtils;
import com.swd.ljdw.general.config.push.JGPushUtilConfig;
import com.swd.ljdw.general.constant.PushConstant;
import com.swd.ljdw.general.entity.dto.mq.push.jg.JGPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.jg.JGPushVO;
import lombok.extern.slf4j.Slf4j;


import java.util.Objects;

/**
 * 极光推送
 * @author Leon
 * 2018年9月28日 下午1:59:21
 */
@Slf4j
public class JpushClientUtil {

	public static JGPushVO sendToRegistrationId(JGPushDTO jgPushDTO) {
		Integer clientType = jgPushDTO.getClientType();
		String registrationId = jgPushDTO.getRegistrationId();
		String notification_title = jgPushDTO.getNotification_title();
		String msg_title = jgPushDTO.getMsg_title();
		String msg_content = jgPushDTO.getMsg_content();
		String extrasparam = jgPushDTO.getExtrasparam();
		Integer ring = jgPushDTO.getRing();
		Boolean disturb = jgPushDTO.getDisturb();
		Integer fkIdType = jgPushDTO.getFkIdType();
		Long fkId = jgPushDTO.getFkId();

		return sendToRegistrationId(clientType, registrationId, notification_title, msg_title, msg_content, extrasparam, ring, disturb, fkIdType, fkId);
	}

	/**
	 * 推送给设备标识参数的用户
	 * @param registrationId  设备标识
	 * @param notification_title 通知内容标题
	 * @param msg_title 消息内容标题
	 * @param msg_content 消息内容
	 * @param extrasparam 扩展字段
	 * @return 0推送失败，1推送成功
	 */
	public static JGPushVO sendToRegistrationId(Integer clientType, String registrationId, String notification_title, String msg_title, String msg_content, String extrasparam, Integer ring, Boolean disturb, Integer fkIdType, Long fkId) {
		JGPushVO pushVO = new JGPushVO();
		int result = PushConstant.PUSH_FAIL_CODE;
		pushVO.setRes(result);
		try {
			log.info("极光推送 registrationId:{},title:{},content:{}",registrationId,msg_title,msg_content);
			PushPayload pushPayload = JpushClientUtil.buildPushObject_all_registrationId_alertWithTitle(registrationId, notification_title, msg_title, msg_content, extrasparam,ring,disturb);

			JPushClient pushClient = JGPushUtilConfig.JPUSH_CLIENT_MAP.get(clientType);
			if (Objects.isNull(pushClient)) {
				log.warn("未知客户端类型"+clientType);
				pushVO.setMsg("未知客户端类型: " + clientType);
				return pushVO;
			}
			PushResult pushResult = pushClient.sendPush(pushPayload);
			log.info("极光推送结果="+pushResult.toString());
			if (pushResult.getResponseCode() == 200) {
				result = PushConstant.PUSH_SUCCESS_CODE;
			}else {
				log.warn("推送异常code="+pushResult.getResponseCode());
				result = pushResult.getResponseCode();
				pushVO.setMsg("推送失败：" + pushResult.error.getMessage());
			}
			pushVO.setRes(result);
		} catch (Exception e) {
			log.error("推送异常", e);
			RemoteAppPushService appPushService = ApplicationContextUtils.getApplicationContext().getBean(RemoteAppPushService.class);
			appPushService.invalidBoundByParams(registrationId, fkIdType, fkId);
			log.warn("删除无效推送id=" + registrationId + "fkIdType=" + fkIdType + "fkId=" + fkId + "  通知标题: " + notification_title);
			pushVO.setMsg("推送异常: " + e.getMessage());
		}

		return pushVO;
	}

	private static PushPayload buildPushObject_all_registrationId_alertWithTitle(String registrationId, String notification_title, String msg_title, String msg_content, String extrasparam,Integer ring,Boolean disturb) {
		// 创建一个IosAlert对象，可指定APNs的alert、title等字段
		// IosAlert iosAlert = IosAlert.newBuilder().setTitleAndBody("title",
		// "alert body").build();
		
		String sound="sound";
		if(ring!=null){
			sound=String.valueOf(ring);
		}
		
		String soundString=sound+".caf";
		if(disturb!=null&&disturb){
			soundString=null;
		}

		return PushPayload.newBuilder()
				// 指定要推送的平台，all代表当前应用配置了的所有平台，也可以传android等具体平台
				.setPlatform(Platform.all())
				// 指定推送的接收对象，all代表所有人，也可以指定已经设置成功的tag或alias或该应应用客户端调用接口获取到的registration
				// id
				.setAudience(Audience.registrationId(registrationId))
				// jpush的通知，android的由jpush直接下发，iOS的由apns服务器下发，Winphone的由mpns下发
				.setNotification(Notification.newBuilder()
						// 指定当前推送的android通知
						.addPlatformNotification(AndroidNotification.newBuilder()
								.setAlert(notification_title).setTitle(null).setPriority(2)
								// 此字段为透传字段，不会显示在通知栏。用户可以通过此字段来做一些定制需求，如特定的key传要指定跳转的页面（value）
								.addExtra("extras", extrasparam)
								.build())
						// 指定当前推送的iOS通知
						.addPlatformNotification(IosNotification.newBuilder()
								// 传一个IosAlert对象，指定apns title、title、subtitle等
								.setAlert(notification_title)
								// 直接传alert
								// 此项是指定此推送的badge自动加1
								.incrBadge(1)
								// 此字段的值default表示系统默认声音；传sound.caf表示此推送以项目里面打包的sound.caf声音来提醒，
								// 如果系统没有此音频则以系统默认声音提醒；此字段如果传空字符串，iOS9及以上的系统是无声音提醒，以下的系统是默认声音
								.setSound(soundString)
								// 此字段为透传字段，不会显示在通知栏。用户可以通过此字段来做一些定制需求，如特定的key传要指定跳转的页面（value）
								.addExtra("extras", extrasparam)
								// 此项说明此推送是一个background推送，想了解background看：http://docs.jpush.io/client/ios_tutorials/#ios-7-background-remote-notification
								// 取消此注释，消息推送时ios将无法在锁屏情况接收
								// .setContentAvailable(true)
								.build())

						.build())
				// Platform指定了哪些平台就会像指定平台中符合推送条件的设备进行推送。 jpush的自定义消息，
				// sdk默认不做任何处理，不会有通知提示。建议看文档http://docs.jpush.io/guideline/faq/的
				// [通知与自定义消息有什么区别？]了解通知和自定义消息的区别
				.setMessage(Message.newBuilder()
						.setMsgContent(msg_content)
						.setTitle(msg_title)
						.addExtra("extras", extrasparam)
						.build())
				.setOptions(Options.newBuilder()
						// 此字段的值是用来指定本推送要推送的apns环境，false表示开发，true表示生产；对android和自定义消息无意义
						.setApnsProduction(JGPushUtilConfig.isProduction)
						// 此字段是给开发者自己给推送编号，方便推送者分辨推送记录
						.setSendno(1)
						// 此字段的值是用来指定本推送的离线保存时长，如果不传此字段则默认保存一天，最多指定保留十天；
						.setTimeToLive(86400)
						.build())

				.build();
	}

}
