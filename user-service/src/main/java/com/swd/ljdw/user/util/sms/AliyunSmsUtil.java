package com.swd.ljdw.user.util.sms;

import com.alibaba.fastjson.JSONObject;
import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.tea.TeaException;
import com.aliyun.tea.TeaUnretryableException;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.teautil.models.RuntimeOptions;
import com.swd.ljdw.commons.enums.AbbreviatedErrorType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.util.PhoneNumberUtil;
import com.swd.ljdw.user.util.StringUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Properties;
import java.util.Random;

/**
 * @Description 阿里云短信服务
 * @Author ZCone
 * @Since 2023/1/8 10:20
 */
@Slf4j
@Data
@Component
public class AliyunSmsUtil {

    private static Properties props = new Properties();

    /**
     * accessKeyId
     */
    private static String accessKeyId;

    /**
     * accessKeySecret
     */
    private static String accessKeySecret;

    /**
     * 默认超时时间
     */
    private static Integer defaultTimeOut;

    /**
     * 短信API产品名称（短信产品名固定，无需修改）
     */
    private static String product;

    /**
     * 短信API产品域名（接口地址固定，无需修改）
     */
    private static String endpoint;

    /**
     * 短信签名
     */
    private static String signName;

    /**
     * 短信模板
     */
    private static String templateCode;

    /**
     * 开启自动重试机制
     */
    private static Boolean autoRetry;

    /**
     * 设置自动重试次数
     */
    private static Integer maxAttempts;

    @Value("${aliyun.sms.accessKeyId}")
    public void setAccessKeyId(String accessKeyId) {
        AliyunSmsUtil.accessKeyId = accessKeyId;
    }

    @Value("${aliyun.sms.accessKeySecret}")
    public void setAccessKeySecret(String accessKeySecret) {
        AliyunSmsUtil.accessKeySecret = accessKeySecret;
    }

    @Value("${aliyun.sms.defaultTimeOut}")
    public void setDefaultTimeOut(Integer defaultTimeOut) {
        AliyunSmsUtil.defaultTimeOut = defaultTimeOut;
    }

    @Value("${aliyun.sms.product}")
    public void setProduct(String product) {
        AliyunSmsUtil.product = product;
    }

    @Value("${aliyun.sms.endpoint}")
    public void setEndpoint(String endpoint) {
        AliyunSmsUtil.endpoint = endpoint;
    }

    @Value("${aliyun.sms.signName}")
    public void setSignName(String signName) {
        AliyunSmsUtil.signName = signName;
    }

    @Value("${aliyun.sms.templateCode}")
    public void setTemplateCode(String templateCode) {
        AliyunSmsUtil.templateCode = templateCode;
    }

    @Value("${aliyun.sms.autoretry}")
    public void setAutoRetry(Boolean autoRetry) {
        AliyunSmsUtil.autoRetry = autoRetry;
    }

    @Value("${aliyun.sms.maxAttempts}")
    public void setMaxAttempts(Integer maxAttempts) {
        AliyunSmsUtil.maxAttempts = maxAttempts;
    }

    /**
     * 使用AK&SK初始化账号Client
     */
    public static Client createClient() throws Exception {
        Config config = new Config()
                // 必填，您的 AccessKey ID
                .setAccessKeyId(accessKeyId)
                // 必填，您的 AccessKey Secret
                .setAccessKeySecret(accessKeySecret);
        // 访问的域名
        config.endpoint = endpoint;
        return new Client(config);
    }

    /**
     * 发送短信
     */
    public static String pushSmsMsg(String phoneNumbers) {
        String verificationCode = "";
        if (StringUtil.isBlank(phoneNumbers) || !PhoneNumberUtil.checkPhoneNumber(phoneNumbers)) {
            return verificationCode;
        }
        verificationCode = randomCode();
        JSONObject templateParam = new JSONObject();
        templateParam.put("code", verificationCode);
        SendSmsRequest request = new SendSmsRequest()
                // 发送手机号
                .setPhoneNumbers(phoneNumbers)
                // 短信签名
                .setSignName(signName)
                // 短信模板
                .setTemplateCode(templateCode)
                // 短信模板参数
                .setTemplateParam(templateParam.toString());
        try {
            // 运行时参数重试设置，仅对使用了该运行时参数实例的请求有效
            RuntimeOptions runtimeOptions = new RuntimeOptions()
                    // 开启自动重试机制
                    .setAutoretry(autoRetry)
                    // 设置自动重试次数
                    .setMaxAttempts(maxAttempts);
            // 发送
            SendSmsResponse response = createClient().sendSmsWithOptions(request, runtimeOptions);
            String code = response.body.getCode();
            if (StringUtil.isNotBlank(code) && "OK".equals(code)) {
                log.info("成功往手机号{}发送短信,验证码为{}", phoneNumbers, verificationCode);
            } else {
                log.error("往手机号{}发送短信失败,错误码为{},错误消息为{}", phoneNumbers, code, response.body.getMessage());
                throw new BaseException(DetailedErrorType.SMS_SERVICE_BUSINESS_ERROR);
            }
        } catch (TeaUnretryableException tue) {
            log.error("发送短信网络错误,错误信息={},请求信息={}", tue.getMessage(), tue.getLastRequest());
            throw new BaseException(DetailedErrorType.SMS_SERVICE_NETWORK_ERROR);
        } catch (TeaException te) {
            log.error("发送短信业务错误,错误码={},错误信息={},详情信息={}", te.getStatusCode(), te.getMessage(), te.getData());
            throw new BaseException(DetailedErrorType.SMS_SERVICE_BUSINESS_ERROR);
        } catch (Exception e) {
            log.error("发送短信错误", e);
            throw new BaseException(AbbreviatedErrorType.SMS_SERVICE_ERROR);
        }
        return verificationCode;
    }

    /**
     * 随机生成6位数字
     */
    private static String randomCode() {
        Random random = new Random();
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            result.append(random.nextInt(10));
        }
        return result.toString();
    }

    public static void main(String[] args) {
        System.out.println(AliyunSmsUtil.pushSmsMsg("13679551098"));
    }
}
