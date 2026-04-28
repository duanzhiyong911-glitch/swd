package com.swd.ljdw.general.strategy.ios;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.alarm.RemoteAppPushService;
import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.config.push.ApnsConfig;
import com.swd.ljdw.general.constant.AppPushType;
import com.swd.ljdw.general.constant.PushConstant;
import com.swd.ljdw.general.entity.dto.mq.push.ios.IOSPushDTO;
import com.swd.ljdw.general.entity.dto.mq.push.ios.IOSPushVO;
import com.swd.ljdw.general.entity.pojo.AppPushConfig;
import com.swd.ljdw.general.service.AppPushConfigService;
import com.swd.ljdw.general.strategy.PushStrategy;
import com.swd.ljdw.general.util.StringUtil;
import com.turo.pushy.apns.ApnsClient;
import com.turo.pushy.apns.ApnsClientBuilder;
import com.turo.pushy.apns.PushNotificationResponse;
import com.turo.pushy.apns.auth.ApnsSigningKey;
import com.turo.pushy.apns.util.ApnsPayloadBuilder;
import com.turo.pushy.apns.util.SimpleApnsPushNotification;
import com.turo.pushy.apns.util.TokenUtil;
import com.turo.pushy.apns.util.concurrent.PushNotificationFuture;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;

@Slf4j
@Service
public class IOSPushStrategyImpl implements PushStrategy<IOSPushDTO, IOSPushVO> {

    @Autowired
    private ApnsConfig apnsConfig;

    @Autowired
    @Qualifier("defaultApnsClient")
    private ApnsClient defaultApnsClient;

    @Value("${spring.profiles.active}")
    private String environment;

    @Autowired
    private AppPushConfigService appPushConfigService;

    @Autowired
    private RemoteAppPushService appPushService;

    /**
     * 存放多个实例的Map
     */
    private static Map<String, ApnsClient> apnsClientAppMap = new ConcurrentHashMap<>();

    @Value("#{'${push.apns.customList}'.split(',')}")
    private List<String> customList;

    @Override
    public PushTypeEnum getTypeInfo() {
        return PushTypeEnum.APNS_IOS;
    }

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

    /**
     * 根据给定的路径获取输入流。
     *
     * @param cerPath 证书路径，可以是HTTP路径或类路径。
     * @return 输入流，用于读取证书内容。
     * @throws IOException 如果文件资源不存在或无法读取时抛出。
     */
    private static InputStream getInputStream(String cerPath) throws IOException {
        InputStream inputStream;
        // 判断路径是否以 "https" 开头
        if (cerPath.startsWith("https")) {
            UrlResource urlResource = new UrlResource(cerPath);
            // 检查资源是否存在
            if (!urlResource.exists()) {
                // 如果资源不存在，抛出IOException
                throw new IOException("oss file resource not found:{}" + cerPath);
            }
            inputStream = urlResource.getInputStream();
        } else {
            // 创建ClassPathResource对象
            Resource resource = new ClassPathResource(cerPath);
            inputStream = resource.getInputStream();
        }
        return inputStream;
    }

    @Override
    public IOSPushVO doPushMessage(IOSPushDTO iosPushDTO) {
        if (environment.equals(PushConstant.PROFILE_DEV) || environment.equals(PushConstant.PROFILE_TEST)) {
            log.info("开发、测试环境消息推送:{}", JSONObject.toJSONString(iosPushDTO));
            iosPushDTO.setContentAvailable(false);
        } else {
            iosPushDTO.setContentAvailable(true);
        }
        iosPushDTO.setPushTypeId(PushTypeEnum.APNS_IOS.getId());

        // 返回对象
        IOSPushVO iosPushVO = new IOSPushVO();
        iosPushVO.setRes(PushConstant.PUSH_FAIL_CODE);

        // 设置应用名称
        if (StringUtil.isEmpty(iosPushDTO.getAppName()) || notContainConfigs(iosPushDTO.getAppName())) {
            iosPushDTO.setAppName("defaultName");
        }
        if (!apnsClientAppMap.containsKey(iosPushDTO.getAppName())) {
            initApnsClient(iosPushDTO.getAppName());
        }
        ApnsClient apnsClient = apnsClientAppMap.get(iosPushDTO.getAppName());
        if (Objects.isNull(apnsClient)) {
            log.error("apnsClient获取失败，对应的appName={}", iosPushDTO.getAppName());
            iosPushVO.setMsg("消息推送失败，apnsClient获取失败");
            return iosPushVO;
        }

        String topic = iosPushDTO.getTopic();
        if (StringUtil.isBlank(topic)) {
            log.info("消息推送失败，topic不可为空。消息内容：{}", JSON.toJSONString(iosPushDTO));
            iosPushVO.setMsg("消息推送失败，topic不可为空");
            return iosPushVO;
        }
        String deviceToken = iosPushDTO.getDeviceToken();
        ApnsPayloadBuilder payloadBuilder = new ApnsPayloadBuilder();
        payloadBuilder.setAlertBody(iosPushDTO.getAlertBody());
        payloadBuilder.setAlertTitle(iosPushDTO.getAlertTitle());
        payloadBuilder.setSound("default");

        // 设置声音
        if (StringUtil.isNotBlank(iosPushDTO.getSound())) {
            String soundString = iosPushDTO.getSound() + ".caf";
            payloadBuilder.setSound(soundString);
        }
        // 右上角的角标，主要用于消息盒子新增或者已读时，更新此状态
        if (!Objects.isNull(iosPushDTO.getBadge()) && iosPushDTO.getBadge() > 0) {
            payloadBuilder.setBadgeNumber(iosPushDTO.getBadge());
        }
        //将所有的附加参数全部放进去
        if (!Objects.isNull(iosPushDTO.getCustomProperty()) && iosPushDTO.getCustomProperty().size() > 0) {
            payloadBuilder.addCustomProperty("extras", JSON.toJSONString(iosPushDTO.getCustomProperty()));
        }
        // true：表示的是产品发布推送服务 false：表示的是产品测试推送服务
        payloadBuilder.setContentAvailable(iosPushDTO.getContentAvailable());
        String payload = payloadBuilder.buildWithDefaultMaximumLength();

        String token = TokenUtil.sanitizeTokenString(deviceToken);
        SimpleApnsPushNotification pushNotification = new SimpleApnsPushNotification(token, topic, payload);

        PushNotificationFuture<SimpleApnsPushNotification, PushNotificationResponse<SimpleApnsPushNotification>>
                sendNotificationFuture = apnsClient.sendNotification(pushNotification);
        log.info("参数：{}", JSON.toJSONString(iosPushDTO));
        log.info("deviceToken:{},IOS推送参数{}", deviceToken, JSON.toJSONString(pushNotification));
        try {
            PushNotificationResponse<SimpleApnsPushNotification> pushNotificationResponse = sendNotificationFuture.get();
            if (pushNotificationResponse.isAccepted()) {
                UUID apnsId = pushNotificationResponse.getApnsId();
                // 推送通知已成功接受
                log.info("deviceToken:{},消息推送成功id:{} payload:{} ", deviceToken, apnsId, pushNotificationResponse.getPushNotification().getPayload());
                iosPushVO.setRes(PushConstant.PUSH_SUCCESS_CODE);
            } else {
                // 推送失败
                log.error("deviceToken:{},消息推送失败: {}", deviceToken, pushNotificationResponse.getRejectionReason());
                iosPushVO.setMsg("消息推送失败: " + pushNotificationResponse.getRejectionReason());
                if (pushNotificationResponse.getTokenInvalidationTimestamp() != null) {
                    // 设备标记为无效的时间戳
                    log.error("deviceToken:{},设备无效时间戳: {}", deviceToken, pushNotificationResponse.getTokenInvalidationTimestamp());
                    appPushService.invalidBoundByParams(iosPushDTO.getDeviceToken(), iosPushDTO.getFkIdType(), iosPushDTO.getFkId());
                    iosPushVO.setMsg("设备无效时间戳: " + pushNotificationResponse.getTokenInvalidationTimestamp());
                }
            }
        } catch (InterruptedException e) {
            log.error("推送过程中出现中断异常: " + e.getMessage());
            iosPushVO.setMsg("推送过程中出现中断异常: " + e.getMessage());
        } catch (ExecutionException e) {
            log.error("推送过程中出现执行异常: " + e.getMessage());
            iosPushVO.setMsg("推送过程中出现执行异常: " + e.getMessage());
        }
        return iosPushVO;
    }


    /**
     * 检查给定的应用名称是否不包含配置。
     *
     * @param appName 应用名称
     * @return 如果应用名称不包含配置，则返回 true；否则返回 false
     */
    public boolean notContainConfigs(String appName) {
        boolean flag = false;
        // 获取应用推送配置服务中指定推送类型的客户端类型列表
        List<String> clientTypes = appPushConfigService.getAppPushClientTypeByPushTypeNotIncludedDefault(AppPushType.IOS.getPushType());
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

    private void initApnsClient(String appName) {
        AppPushConfig apnsDetail = getAppPushConfig(appName);
        if (Objects.isNull(apnsDetail)) {
            log.info("获取不到对应的apns配置，appName={}", appName);
        }

        //测试以及生产环境都使用生产环境的apnsServer
        String apnsServer = ApnsClientBuilder.PRODUCTION_APNS_HOST;

        try {
            ApnsClient apnsClient;
            InputStream inputStream = getInputStream(apnsDetail.getCerPath());
            if (apnsDetail.getCerPath().endsWith(".p8")) {
                // 创建临时文件
                File file = File.createTempFile("seeworld_AuthKey_" + appName, ".p8");
                try (FileOutputStream outputStream = new FileOutputStream(file)) {
                    FileCopyUtils.copy(inputStream, outputStream);
                }
                apnsClient = new ApnsClientBuilder().setApnsServer(apnsServer)
                        .setSigningKey(ApnsSigningKey.loadFromPkcs8File(file, apnsDetail.getTeamId(), apnsDetail.getKeyId()))
                        .setConcurrentConnections(4)
                        .build();
            } else if (apnsDetail.getCerPath().endsWith(".p12")) {
                apnsClient = new ApnsClientBuilder()
                        .setApnsServer(apnsServer)
                        .setClientCredentials(inputStream, apnsDetail.getPassword())
                        .setConcurrentConnections(4)
                        .build();
            } else {
                throw new IllegalArgumentException("Unsupported certificate type: " + apnsDetail.getCerPath());
            }
            apnsClientAppMap.put(appName, apnsClient);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 根据应用名称获取应用推送配置。
     *
     * @param appName 应用名称
     * @return 应用推送配置对象，如果未找到则返回null
     */
    public AppPushConfig getAppPushConfig(String appName) {
        // 获取客户端类型
        String clientType = getClientType(appName);
        AppPushConfig appPushConfig;
        if (StringUtils.isNotBlank(clientType)) {
            // 根据客户端类型和推送类型查询推送配置
            appPushConfig = appPushConfigService.selectOnePushConfigByType(clientType, AppPushType.IOS.getPushType());
            log.info("IOS推送 appName:{} 数据库配置{}", appName, JSON.toJSONString(appPushConfig));
            // 如果未找到推送配置，则尝试从APNS配置中获取
            if (Objects.isNull(appPushConfig)) {
                ApnsConfig.ApnsDetail apnsDetail = apnsConfig.getClients().get(appName);
                // 如果APNS配置中存在该应用的详细信息，则创建新的推送配置对象
                if (Objects.nonNull(apnsDetail)) {
                    appPushConfig = new AppPushConfig()
                            .setCerPath(apnsDetail.getCerPath())
                            .setTeamId(apnsDetail.getTeamId())
                            .setKeyId(apnsDetail.getKeyId())
                            .setPassword(apnsDetail.getPassword());
                }
            }
            if (Objects.isNull(appPushConfig)) {
                clientType = "defaultName";
                appPushConfig = appPushConfigService.selectOnePushConfigByType(clientType, AppPushType.IOS.getPushType());
            }
        } else {
            clientType = "defaultName";
            appPushConfig = appPushConfigService.selectOnePushConfigByType(clientType, AppPushType.IOS.getPushType());
        }
        // 返回应用推送配置对象
        return appPushConfig;
    }


    //Ios测试方法
    public IOSPushVO testPushMessage (IOSPushDTO iosPushDTO) {

        String apnsServer = ApnsClientBuilder.PRODUCTION_APNS_HOST;
        if (Objects.nonNull(iosPushDTO.getContentAvailable())) {
            iosPushDTO.setContentAvailable(iosPushDTO.getContentAvailable());
            if(Boolean.FALSE.equals(iosPushDTO.getContentAvailable())){
                apnsServer=ApnsClientBuilder.DEVELOPMENT_APNS_HOST;
            }
        } else {
            iosPushDTO.setContentAvailable(true);
        }

        iosPushDTO.setPushTypeId(PushTypeEnum.APNS_IOS.getId());

        // 返回对象
        IOSPushVO iosPushVO = new IOSPushVO();
        iosPushVO.setRes(PushConstant.PUSH_FAIL_CODE);

        // 设置应用名称
        if (StringUtil.isEmpty(iosPushDTO.getAppName()) || notContainConfigs(iosPushDTO.getAppName())) {
            iosPushDTO.setAppName("defaultName");
        }
        //创建连接
        ApnsClient  apnsClient = null;
        try {
            String        appName    = iosPushDTO.getAppName();
            AppPushConfig apnsDetail = getAppPushConfig(appName);
            if (Objects.isNull(apnsDetail)) {
                log.info("获取不到对应的apns配置，appName={}", appName);
            }
            InputStream inputStream = getInputStream(apnsDetail.getCerPath());
            if (apnsDetail.getCerPath().endsWith(".p8")) {
                // 创建临时文件
                File file = File.createTempFile("seeworld_AuthKey_" + appName, ".p8");
                try (FileOutputStream outputStream = new FileOutputStream(file)) {
                    FileCopyUtils.copy(inputStream, outputStream);
                }
                apnsClient = new ApnsClientBuilder()
                        .setApnsServer(apnsServer)
                        .setSigningKey(ApnsSigningKey.loadFromPkcs8File(file, apnsDetail.getTeamId(), apnsDetail.getKeyId()))
                        .setConcurrentConnections(4)
                        .build();
            } else if (apnsDetail.getCerPath().endsWith(".p12")) {
                apnsClient = new ApnsClientBuilder()
                        .setApnsServer(apnsServer)
                        .setClientCredentials(inputStream, apnsDetail.getPassword())
                        .setConcurrentConnections(4)
                        .build();
            } else {
                throw new IllegalArgumentException("Unsupported certificate type: " + apnsDetail.getCerPath());
            }

        }catch (Exception e){
            log.error("apnsClient创建失败，对应的appName={}", iosPushDTO.getAppName(), e);
        }
        
        if (Objects.isNull(apnsClient)) {
            log.error("apnsClient获取失败，对应的appName={}", iosPushDTO.getAppName());
            iosPushVO.setMsg("消息推送失败，apnsClient获取失败");
            return iosPushVO;
        }

        String topic = iosPushDTO.getTopic();
        if (StringUtil.isBlank(topic)) {
            log.info("消息推送失败，topic不可为空。消息内容：{}", JSON.toJSONString(iosPushDTO));
            iosPushVO.setMsg("消息推送失败，topic不可为空");
            return iosPushVO;
        }
        String deviceToken = iosPushDTO.getDeviceToken();
        ApnsPayloadBuilder payloadBuilder = new ApnsPayloadBuilder();
        payloadBuilder.setAlertBody(iosPushDTO.getAlertBody());
        payloadBuilder.setAlertTitle(iosPushDTO.getAlertTitle());
        payloadBuilder.setSound("default");

        // 设置声音
        if (StringUtil.isNotBlank(iosPushDTO.getSound())) {
            String soundString = iosPushDTO.getSound() + ".caf";
            payloadBuilder.setSound(soundString);
        }
        // 右上角的角标，主要用于消息盒子新增或者已读时，更新此状态
        if (!Objects.isNull(iosPushDTO.getBadge()) && iosPushDTO.getBadge() > 0) {
            payloadBuilder.setBadgeNumber(iosPushDTO.getBadge());
        }
        //将所有的附加参数全部放进去
        if (!Objects.isNull(iosPushDTO.getCustomProperty()) && iosPushDTO.getCustomProperty().size() > 0) {
            payloadBuilder.addCustomProperty("extras", JSON.toJSONString(iosPushDTO.getCustomProperty()));
        }
        // true：表示的是产品发布推送服务 false：表示的是产品测试推送服务
        payloadBuilder.setContentAvailable(iosPushDTO.getContentAvailable());
        String payload = payloadBuilder.buildWithDefaultMaximumLength();

        String token = TokenUtil.sanitizeTokenString(deviceToken);
        SimpleApnsPushNotification pushNotification = new SimpleApnsPushNotification(token, topic, payload);

        PushNotificationFuture<SimpleApnsPushNotification, PushNotificationResponse<SimpleApnsPushNotification>>
                sendNotificationFuture = apnsClient.sendNotification(pushNotification);
        log.info("参数：{}", JSON.toJSONString(iosPushDTO));
        log.info("deviceToken:{},IOS推送参数{}", deviceToken, JSON.toJSONString(pushNotification));
        try {
            PushNotificationResponse<SimpleApnsPushNotification> pushNotificationResponse = sendNotificationFuture.get();
            if (pushNotificationResponse.isAccepted()) {
                UUID apnsId = pushNotificationResponse.getApnsId();
                // 推送通知已成功接受
                log.info("deviceToken:{},消息推送成功id:{} payload:{} ", deviceToken, apnsId, pushNotificationResponse.getPushNotification().getPayload());
                iosPushVO.setRes(PushConstant.PUSH_SUCCESS_CODE);
            } else {
                // 推送失败
                log.error("deviceToken:{},消息推送失败: {}", deviceToken, pushNotificationResponse.getRejectionReason());
                iosPushVO.setMsg("消息推送失败: " + pushNotificationResponse.getRejectionReason());
                if (pushNotificationResponse.getTokenInvalidationTimestamp() != null) {
                    // 设备标记为无效的时间戳
                    log.error("deviceToken:{},设备无效时间戳: {}", deviceToken, pushNotificationResponse.getTokenInvalidationTimestamp());
                    appPushService.invalidBound(iosPushDTO.getDeviceToken());
                    iosPushVO.setMsg("设备无效时间戳: " + pushNotificationResponse.getTokenInvalidationTimestamp());
                }
            }
        } catch (InterruptedException e) {
            log.error("推送过程中出现中断异常: " + e.getMessage());
            iosPushVO.setMsg("推送过程中出现中断异常: " + e.getMessage());
        } catch (ExecutionException e) {
            log.error("推送过程中出现执行异常: " + e.getMessage());
            iosPushVO.setMsg("推送过程中出现执行异常: " + e.getMessage());
        }
        return iosPushVO;
    }
}
