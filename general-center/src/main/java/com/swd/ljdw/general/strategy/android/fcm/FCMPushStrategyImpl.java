package com.swd.ljdw.general.strategy.android.fcm;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.*;
import com.swd.ljdw.api.feign.alarm.RemoteAppPushService;
import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.config.push.FCMConfig;
import com.swd.ljdw.general.constant.AppPushType;
import com.swd.ljdw.general.constant.PushConstant;
import com.swd.ljdw.general.entity.dto.mq.push.fcm.FCMPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.fcm.FCMPushVO;
import com.swd.ljdw.general.entity.pojo.AppPushConfig;
import com.swd.ljdw.general.service.AppPushConfigService;
import com.swd.ljdw.general.strategy.PushStrategy;
import com.swd.ljdw.general.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;

import java.io.*;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class FCMPushStrategyImpl implements PushStrategy<FCMPushDTO, FCMPushVO> {
    @Autowired
    private FCMConfig fcmConfig;

    @Value("${spring.profiles.active}")
    private String environment;

    @Autowired
    private RemoteAppPushService appPushService;

    @Autowired
    private AppPushConfigService appPushConfigService;


    /**
     * 存放多个实例的Map
     */
    private static Map<String, FirebaseApp> firebaseAppMap = new ConcurrentHashMap<>();

    @Value("#{'${push.fcm.customList}'.split(',')}")
    private List<String> customList;

    @Override
    public PushTypeEnum getTypeInfo() {
        return PushTypeEnum.FCM_ANDROID;
    }

    /**
     * 根据应用名称获取客户端类型。
     *
     * @param appName 应用名称，预期格式为"_"分隔的两部分。
     * @return 客户端类型，如果应用名称格式不正确则返回null。
     * //t 分隔后的列表大小不为2或第二个元素为空时返回null。
     * //r 返回分隔后的第二个元素作为客户端类型。
     * //n
     */
    private static String getClientType(String appName) {
        // 将应用名称按"_"分隔成列表
        List<String> split = StrUtil.split(appName, "_");
        // 如果分隔后的列表大小不为2或第二个元素为空，则返回false
        if (split.size() != 2 || Objects.isNull(split.get(1))) {
            return null;
        }
        // 获取分隔后的第二个元素作为客户端类型
        return split.get(1);
    }

    @Override
    public FCMPushVO doPushMessage(FCMPushDTO fcmPushDTO) {
        FCMPushVO fcmPushVO = new FCMPushVO();
        fcmPushVO.setRes(PushConstant.PUSH_FAIL_CODE);
        try {
            // 配置代理
            configurationAgent();
            // 设置应用名称
            if (StringUtil.isEmpty(fcmPushDTO.getAppName()) || notContainConfigs(fcmPushDTO.getAppName())) {
                fcmPushDTO.setAppName("defaultName");
            }
            if (!firebaseAppMap.containsKey(fcmPushDTO.getAppName())) {
                initializeFcmApp(fcmPushDTO.getAppName());
            }
            // 获取实例
            FirebaseApp firebaseApp = firebaseAppMap.get(fcmPushDTO.getAppName());
            //构建消息内容,如果仅仅推送通知栏消息，app杀掉、进程不再时就不收到通知，可以用通知栏消息 Notification Message.
            Message message = getNotificationAndTransparentMessage(fcmPushDTO);
            //发送后，返回messageID
            String response = FirebaseMessaging.getInstance(firebaseApp).send(message);
            log.info("参数：{}，消息推送成功 : {}", JSON.toJSONString(fcmPushDTO), response);
            fcmPushVO.setRes(PushConstant.PUSH_SUCCESS_CODE);
            return fcmPushVO;
        } catch (Exception e) {
            if (e instanceof FirebaseMessagingException) {
                FirebaseMessagingException fcmException = (FirebaseMessagingException) e;
                MessagingErrorCode messagingErrorCode = fcmException.getMessagingErrorCode();
                if (isDeleteInvalidToken(messagingErrorCode)) {
                    log.info("deviceId失效，推送失败！删除失效deviceId。参数：{}", JSON.toJSONString(fcmPushDTO));
                    appPushService.invalidBoundByParams(fcmPushDTO.getDeviceToken(), fcmPushDTO.getFkIdType(), fcmPushDTO.getFkId());
                    fcmPushVO.setMsg("deviceId失效，推送失败！");
                    return fcmPushVO;
                }
            }
            log.error("参数：{}，消息推送失败：", JSON.toJSONString(fcmPushDTO), e);
            fcmPushVO.setMsg("消息推送失败: " + e.getMessage());
        }
        return fcmPushVO;
    }

    public static boolean isDeleteInvalidToken (MessagingErrorCode messagingErrorCode) {

        return Objects.equals(MessagingErrorCode.INVALID_ARGUMENT, messagingErrorCode)
                || Objects.equals(MessagingErrorCode.UNREGISTERED, messagingErrorCode)
                || Objects.equals(MessagingErrorCode.SENDER_ID_MISMATCH, messagingErrorCode);
    }

    /**
     * 检查给定应用名称是否不包含在配置中。
     *
     * @param appName 应用名称
     * @return 如果应用名称不包含在配置中，返回 true；否则返回 false
     */
    public boolean notContainConfigs(String appName) {
        boolean flag = false;
        // 获取应用推送配置中所有iOS客户端类型
        List<String> clientTypes = appPushConfigService.getAppPushClientTypeByPushTypeNotIncludedDefault(AppPushType.ANDROID.getPushType());
        // 如果客户端类型列表不为空
        if (CollectionUtil.isNotEmpty(clientTypes)) {
            // 获取给定应用名称对应的客户端类型
            String clientType = getClientType(appName);
            // 如果客户端类型为 null，直接返回 false
            if (clientType == null) {
                return false;
            }
            // 检查客户端类型列表中是否包含给定应用名称对应的客户端类型
            flag = !clientTypes.contains(clientType);
        } else {
            // 如果客户端类型列表为空，检查自定义列表中是否不包含给定应用名称
            flag = !customList.contains(appName);
        }
        return flag;
    }


    private Message getNotificationAndTransparentMessage(FCMPushDTO fcmPushDTO) {
        Message.Builder builder = Message.builder();
        Notification notification = Notification.builder()
                .setBody(fcmPushDTO.getAlterBody())
                .setTitle(fcmPushDTO.getAlterTitle()).build();
        //构建消息内容
        builder.putData("title", fcmPushDTO.getAlterTitle())
                .putData("body", fcmPushDTO.getAlterBody())
                .setNotification(notification)
                .setToken(fcmPushDTO.getDeviceToken());
        // 自定义属性
        customAttribute(fcmPushDTO, builder);
        return builder.build();
    }

    /**
     * 如果想要app杀掉后，进程不在也能收到push,可以使用透传消息Data Message，实际测试中发现，data透传有的手机杀掉能收到，有的收不到。
     *
     * @param fcmPushDTO
     * @return
     */
    private Message getTransparentMessage(FCMPushDTO fcmPushDTO) {
        Message.Builder builder = Message.builder();
        //构建消息内容
        builder.putData("title", fcmPushDTO.getAlterTitle())
                .putData("body", fcmPushDTO.getAlterBody())
                .setToken(fcmPushDTO.getDeviceToken());
        // 自定义属性
        customAttribute(fcmPushDTO, builder);
        return builder.build();
    }

    /**
     * 如果仅仅推送通知栏消息，app杀掉、进程不再时就不收到通知，可以用通知栏消息 Notification Message.
     *
     * @param fcmPushDTO
     * @return
     */
    private Message getNotificationMessage(FCMPushDTO fcmPushDTO) {
        // 如果仅仅推送通知栏消息，app杀掉、进程不再时就不收到通知，可以用通知栏消息 Notification Message.
        Notification notification = Notification.builder()
                .setBody(fcmPushDTO.getAlterBody())
                .setTitle(fcmPushDTO.getAlterTitle()).build();
        //构建消息内容
        Message.Builder builder = Message.builder()
                .setNotification(notification)
                .setToken(fcmPushDTO.getDeviceToken());
        // 自定义属性
        customAttribute(fcmPushDTO, builder);
        return builder.build();
    }

    /**
     * 自定义属性
     *
     * @param fcmPushDTO
     * @param builder
     */
    private void customAttribute(FCMPushDTO fcmPushDTO, Message.Builder builder) {
        // 声音
        if (StringUtil.isNotBlank(fcmPushDTO.getSound())) {
            String soundString = fcmPushDTO.getSound() + ".caf";
            builder.putData("sound", soundString);
        }
        // 自定义属性
        if (!Objects.isNull(fcmPushDTO.getCustomProperty())) {
            builder.putData("extras", JSON.toJSONString(fcmPushDTO.getCustomProperty()));
            //builder.putAllData(fcmPushDTO.getCustomProperty());
        }
    }

    /**
     * 设置代理
     */
    private void configurationAgent() {
        if (environment.equals(PushConstant.PROFILE_DEV) || environment.equals(PushConstant.PROFILE_TEST)) {
            String proxyHost = fcmConfig.getProxyHost();
            String proxyPort = fcmConfig.getProxyPort();
            //设置Java代理,端口号是代理软件开放的端口，这个很重要。
            System.setProperty("https.proxyHost", proxyHost);
            System.setProperty("https.proxyPort", proxyPort);
        }
    }

    /**
     * 初始化SDK
     *
     * @param appName APP名字
     * @throws IOException
     */
    public void initializeFcmApp(String appName) {
        try {
            InputStream inputStream;
            //优先使用数据库配置
            AppPushConfig appPushConfig = getAppPushConfig(appName);
            log.info("Fcm推送 appName:{} 数据库配置{}", appName, JSON.toJSONString(appPushConfig));
            if (Objects.nonNull(appPushConfig) && Objects.nonNull(appPushConfig.getCerPath())) {
                UrlResource urlResource = new UrlResource(appPushConfig.getCerPath());
                if (!urlResource.exists()) {
                    log.info("appName：{} android oss file resource not found：{}", appName, appPushConfig.getCerPath());
                    return;
                }
                inputStream = urlResource.getInputStream();
            } else {
                //使用项目旧配置
                Resource resource = new ClassPathResource(fcmConfig.getCredentialsPath().get(appName));
                inputStream = resource.getInputStream();
            }
            // 创建临时文件
            File file = File.createTempFile("seeworld_" + appName, ".json");
            try (FileOutputStream outputStream = new FileOutputStream(file)) {
                FileCopyUtils.copy(inputStream, outputStream);
            }
            FileInputStream refreshToken = new FileInputStream(file);
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(refreshToken))
                    .setDatabaseUrl("https://<DATABASE_NAME>.firebaseio.com/")
                    .build();
            FirebaseApp firebaseApp = FirebaseApp.initializeApp(options, appName);
            //存放
            firebaseAppMap.put(appName, firebaseApp);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 根据应用名称获取应用推送配置。
     *
     * @param appName 应用名称
     * @return 应用推送配置对象
     * //t 获取客户端类型
     * //r 根据客户端类型和推送类型查询推送配置
     * //n 返回查询到的推送配置对象
     */
    private AppPushConfig getAppPushConfig(String appName) {

        String clientType = getClientType(appName);
        AppPushConfig appPushConfig = appPushConfigService.selectOnePushConfigByType(clientType, AppPushType.ANDROID.getPushType());

        if (Objects.isNull(appPushConfig)) {
            clientType = "defaultName";
            appPushConfig = appPushConfigService.selectOnePushConfigByType(clientType, AppPushType.ANDROID.getPushType());
        }
        return appPushConfig;
    }

    /**
     * 给设备订阅主题
     *
     * @param appName 应用的名字
     * @param tokens  设备的token,最大1000个
     * @param topic   要添加的主题
     * @return
     * @throws FirebaseMessagingException
     * @throws IOException
     */
    public void registrationTopic(String appName, List<String> tokens, String topic) throws FirebaseMessagingException {
        //获取实例
        FirebaseApp firebaseApp = firebaseAppMap.get(appName);
        //实例不存在的情况
        if (firebaseApp == null) {
            return;
        }
        //订阅，返回主题管理结果对象。
        TopicManagementResponse response = FirebaseMessaging.getInstance(firebaseApp).subscribeToTopic(tokens, topic);
        log.info("添加设备主题，成功：" + response.getSuccessCount() + ",失败：" + response.getFailureCount());
    }

    /**
     * 按主题推送
     *
     * @param appName 应用的名字
     * @param topic   主题的名字
     * @param title   消息题目
     * @param body    消息体
     * @return
     * @throws FirebaseMessagingException
     * @throws IOException
     */
    public void sendTopicMes(String appName, String topic, String title, String body) throws FirebaseMessagingException {
        //获取实例
        FirebaseApp firebaseApp = firebaseAppMap.get(appName);
        //实例不存在的情况
        if (firebaseApp == null) {
            return;
        }
        configurationAgent();
        //构建消息
        Message message = Message.builder()
                .setNotification(Notification.builder().setBody(body).setTitle(title).build())
                .setTopic(topic)
                .build();
        //发送后，返回messageID
        String response = FirebaseMessaging.getInstance(firebaseApp).send(message);
        log.info("主题推送成功: " + response);
    }


}
