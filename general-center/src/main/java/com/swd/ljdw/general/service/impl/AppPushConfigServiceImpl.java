package com.swd.ljdw.general.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.entity.pojo.AppPushConfig;
import com.swd.ljdw.general.entity.pojo.AppPushConfigDto;
import com.swd.ljdw.general.mapper.core.AppPushConfigDao;
import com.swd.ljdw.general.oss.AliOSSUtil;
import com.swd.ljdw.general.service.AppPushConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;

/**
 * @description: 定制app配置信息
 * @author: yanliang
 * @create: 2025-06-10 16:17
 **/
@Slf4j
@Service
public class AppPushConfigServiceImpl implements AppPushConfigService {

    @Resource
    private AppPushConfigDao appPushConfigDao;

    /**
     * 根据客户端类型和推送类型获取应用推送配置列表。
     *
     * @param pushType 推送类型，用于指定是哪种推送方式的配置。
     * @return 返回符合条件的应用推送配置列表，如果没有符合条件的配置则返回空列表。
     * //t 根据客户端类型和推送类型获取应用推送配置列表。
     * //r 返回符合条件的应用推送配置列表。
     * //n 如果没有符合条件的配置则返回空列表。
     */
    @Override
    public List<AppPushConfig> getAppPushConfigByType(Integer pushType) {
        return appPushConfigDao.getAppPushConfigByType(pushType);
    }

    /**
     * 根据客户端类型和推送类型查询一个推送配置。
     *
     * @param clientType 客户端类型，用于指定是哪种客户端的推送配置。
     * @param pushType   推送类型，用于指定是哪种推送方式的配置。
     * @return 返回一个AppPushConfig对象，该对象包含了指定客户端类型和推送类型的推送配置信息。
     * 如果没有找到符合条件的推送配置，则返回null。
     */
    @Override
    public AppPushConfig selectOnePushConfigByType(String clientType, Integer pushType) {
        return appPushConfigDao.selectOnePushConfigByType(clientType, pushType);
    }

    /**
     * 根据推送类型获取应用推送客户端列表。
     *
     * @param pushType 推送类型，用于指定要获取的推送客户端的类型。
     * @return 返回一个包含推送客户端ID的整数列表。如果找不到符合条件的客户端，则返回一个空列表。
     * //t 根据推送类型获取应用推送客户端列表。
     * //r 返回一个包含推送客户端ID的整数列表。
     * //n 如果找不到符合条件的客户端，则返回一个空列表。
     */
    @Override
    public List<String> getAppPushClientTypeByPushTypeNotIncludedDefault(Integer pushType) {
        return appPushConfigDao.getAppPushClientTypeByPushTypeNotIncludedDefault(pushType);
    }

    @Override
    public AppPushConfig getAppPushTopic (Integer clientType, Integer pushType) {
        return appPushConfigDao.getAppPushTopic(clientType, pushType);
    }

    /**
     * 创建应用推送配置。
     *
     * @param config 应用推送配置的视图对象。
     *               //t此方法首先将私钥文件上传到对象存储服务（OSS），然后使用BeanUtil工具类将视图对象转换为实体对象，
     *               //t并设置实体对象的证书路径为上传后的文件URL，最后通过DAO层将实体对象插入到数据库中。
     */
    @Override
    public void createAppPushConfigs(AppPushConfigDto config) {
        // 上传私钥文件到对象存储服务（OSS），并获取文件的URL。
        AppPushConfig appPushConfig = appPushConfigDao.selectByType(config.getClientType(), config.getPushType());
        if (Objects.nonNull(appPushConfig)) {
            String fileUrl = uploadPrivateKeyFileToOss(config.getFile());
            appPushConfig.setAppName(config.getAppName())
                    .setCerPath(fileUrl)
                    .setClientType(config.getClientType())
                    .setPushType(config.getPushType())
                    .setTeamId(config.getTeamId())
                    .setKeyId(config.getKeyId())
                    .setPassword(config.getPassword())
                    .setTopic(config.getTopic())
                    .setUpdateTime(DateTimeUtil.getUTCDate());
            appPushConfigDao.updateById(appPushConfig);
            return;
        }
        String fileUrl = uploadPrivateKeyFileToOss(config.getFile());
        // 使用BeanUtil工具类将视图对象转换为实体对象。
        appPushConfig = BeanUtil.copyProperties(config, AppPushConfig.class);
        // 设置实体对象的证书路径为上传后的文件URL。
        appPushConfig.setCerPath(fileUrl);
        appPushConfig.setCreateTime(DateTimeUtil.getUTCDate());
        appPushConfig.setUpdateTime(DateTimeUtil.getUTCDate());
        // 通过DAO层将实体对象插入到数据库中。
        appPushConfigDao.insert(appPushConfig);
    }

    /**
     * 上传私钥文件到阿里云OSS服务。
     *
     * @param file 要上传的私钥文件
     * @return 上传成功后的文件URL
     * @throws BaseException 当文件为空、上传失败或发生系统错误时抛出
     */
    private String uploadPrivateKeyFileToOss(MultipartFile file) {
        // 检查文件是否为空
        if (Objects.isNull(file) || file.isEmpty()) {
            throw new BaseException(ErrorTranslateCode.UPLOADED_FILE_CANNOT_BE_EMPTY);
        }
        try (InputStream inputStream = file.getInputStream()) {
            String originalFilename = file.getOriginalFilename();
            String objectName = AliOSSUtil.createObjectName(AliOSSUtil.APP, originalFilename);
            String fileUrl = AliOSSUtil.upload(inputStream, objectName, false);
            log.info("定制app 私钥文件上传成功：{}", fileUrl);
            return fileUrl;
        } catch (IOException e) {
            log.error("定制app 私钥文件上传失败: {}", e.getMessage(), e);
            throw new BaseException(ErrorTranslateCode.UPLOAD_FAIL);
        } catch (Exception e) {
            log.error("定制app 私钥文件上传 OSS服务异常: {}", e.getMessage(), e);
            throw new BaseException(ErrorTranslateCode.SYSTEM_ERROR);
        }
    }

}
