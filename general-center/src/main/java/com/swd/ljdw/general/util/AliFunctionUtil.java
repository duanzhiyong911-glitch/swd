package com.swd.ljdw.general.util;

import cn.hutool.http.HttpStatus;
import com.alibaba.fastjson.JSON;
import com.aliyuncs.fc.client.FunctionComputeClient;
import com.aliyuncs.fc.model.HttpAuthType;
import com.aliyuncs.fc.model.HttpMethod;
import com.aliyuncs.fc.request.HttpInvokeFunctionRequest;
import com.aliyuncs.fc.response.InvokeFunctionResponse;
import com.swd.ljdw.commons.enums.AbbreviatedErrorType;
import com.swd.ljdw.general.config.AliConfig;
import com.swd.ljdw.general.config.FunctionConfig;
import com.swd.ljdw.general.entity.pojo.fc.ZipOssFuncReq;
import com.swd.ljdw.general.entity.pojo.fc.ZipOssFuncResp;
import com.swd.ljdw.base.core.exception.BaseException;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/6/29
 */
@Slf4j
public class AliFunctionUtil {
    private static String REGION;
    private static String UID;
    private static String ACCESS_KEY_ID;
    private static String ACCESS_KEY_SECRET;
    private static String SERVICE;

    private static FunctionComputeClient FUNCTION_CLIENT;

    public static final String VOICE_ZIP_DIR = "voiceZip";

    public static final String EXPORT_ZIP_DIR = "exportZip";

    public static final String SLASH = "/";
    public static final char SLASH_CHAR = '/';

    public static final String ZIP_FILE_EXT = ".zip";

    public static void init(AliConfig aliConfig) {
        REGION = aliConfig.getRegion();
        UID = aliConfig.getUid();
        ACCESS_KEY_ID = aliConfig.getAccessKeyId();
        ACCESS_KEY_SECRET = aliConfig.getAccessKeySecret();
        SERVICE = aliConfig.getService();
        FUNCTION_CLIENT = new FunctionComputeClient(REGION, UID, ACCESS_KEY_ID, ACCESS_KEY_SECRET);
    }

    /**
     * 调用zip-oss函数计算
     * @param sourceFiles 源文件
     * @param destObjectName 目标文件对象名称
     * @param functionConfig 函数计算配置
     * @return 目标文件对象名称
     */
    public static String zipOss(List<String> sourceFiles, String destObjectName, FunctionConfig functionConfig) {
        HttpInvokeFunctionRequest request = new HttpInvokeFunctionRequest(SERVICE, functionConfig.getName(), HttpAuthType.ANONYMOUS, HttpMethod.POST);
        ZipOssFuncReq zipOssFuncReq = JSON.parseObject(JSON.toJSONString(functionConfig.getParam()), ZipOssFuncReq.class);
        zipOssFuncReq.setSourceFiles(sourceFiles);
        zipOssFuncReq.setDestFile(destObjectName);
        String payload = JSON.toJSONString(zipOssFuncReq);
        request.setPayload(payload.getBytes(StandardCharsets.UTF_8));
        InvokeFunctionResponse invokeFunctionResponse = FUNCTION_CLIENT.invokeFunction(request);
        String content = new String(invokeFunctionResponse.getContent());
        if (invokeFunctionResponse.getStatus() != HttpStatus.HTTP_OK) {
            log.error("调用压缩函数计算失败, sourceFiles:{}, destObjectName:{}, 返回{}", JSON.toJSONString(sourceFiles), destObjectName, content);
            throw new BaseException(AbbreviatedErrorType.FUNCTION_CALCULATION_ERROR);
        }
        ZipOssFuncResp zipOssFuncResp = JSON.parseObject(content, ZipOssFuncResp.class);
        if (Objects.isNull(zipOssFuncResp)) {
            log.error("压缩函数计算返回失败, sourceFiles:{}, destObjectName:{}, 返回{}", JSON.toJSONString(sourceFiles), destObjectName, content);
            throw new BaseException(AbbreviatedErrorType.FUNCTION_CALCULATION_ERROR);
        }
        return zipOssFuncResp.getObjectName();
    }

}
