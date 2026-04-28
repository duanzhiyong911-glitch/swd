package com.swd.ljdw.general.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.tea.TeaException;
import com.aliyun.tea.TeaUnretryableException;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.teautil.models.RuntimeOptions;
import com.swd.ljdw.api.pojo.general.SmsReqDto;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.service.RedisService;
import com.swd.ljdw.general.service.SmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author zcone
 */
@Slf4j
@Service
@Component
@RefreshScope
public class SmsServiceImpl implements SmsService {

    @Value("${sms.accessKeyId}")
    private String accessKeyId;

    @Value("${sms.accessKeySecret}")
    private String accessKeySecret;

    @Value("${sms.defaultTimeOut}")
    private Integer defaultTimeOut;

    @Value("${sms.product}")
    private String product;

    @Value("${sms.endpoint}")
    private String endpoint;

    @Value("${sms.signName}")
    private String signName;

    @Value("${sms.templateCode}")
    private String templateCode;

    @Value("${sms.autoRetry}")
    private Boolean autoRetry;

    @Value("${sms.maxAttempts}")
    private Integer maxAttempts;

    @Autowired
    private RedisService redisService;

    /**
     * 使用AK&SK初始化账号Client
     */
    public Client createClient() throws Exception {
        Config config = new Config()
                // 必填，您的 AccessKey ID
                .setAccessKeyId(accessKeyId)
                // 必填，您的 AccessKey Secret
                .setAccessKeySecret(accessKeySecret);
        // 访问的域名
        config.endpoint = endpoint;
        return new Client(config);
    }

    @Override
    public JsonResult<Void> sendSmsMsg(SmsReqDto smsReqDto, String lang) {
        String uuid = smsReqDto.getUuid();
        String phoneNumbers = smsReqDto.getPhoneNumbers();
        String reqSignName = smsReqDto.getSignName();
        String reqTemplateCode = smsReqDto.getTemplateCode();
        String templateParams = smsReqDto.getTemplateParams();
        if (CharSequenceUtil.isBlank(uuid) || CharSequenceUtil.isBlank(phoneNumbers)
                || CharSequenceUtil.isBlank(reqSignName) || CharSequenceUtil.isBlank(reqTemplateCode)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        if (!checkPhoneNumber(phoneNumbers) || !checkSignNameAndTemplateCode(reqSignName, reqTemplateCode)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_FORMAT_ERROR);
        }
        // 一个手机号，一天仅能最多获取10条验证码
        String sendCount = redisService.get(getSmsCodeCountKey(DateTimeUtil.getNowTimeyyyyMMdd(), phoneNumbers));
        if (CharSequenceUtil.isNotBlank(sendCount) && Integer.parseInt(sendCount) > 10) {
            return JsonResponseUtil.fail(DetailedErrorType.FREQUENT_OPERATIONS);
        }
        SendSmsRequest request = new SendSmsRequest()
                // 发送手机号
                .setPhoneNumbers(phoneNumbers)
                // 短信签名
                .setSignName(reqSignName)
                // 短信模板
                .setTemplateCode(reqTemplateCode)
                // 短信模板参数
                .setTemplateParam(templateParams);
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
            if (CharSequenceUtil.isNotBlank(code) && "OK".equals(code)) {
                log.info("成功往手机号{}发送短信,模板参数为{}", phoneNumbers, templateParams);
                // 添加一次请求次数
                redisService.increOne(getSmsCodeCountKey(DateTimeUtil.getNowTimeyyyyMMdd(), phoneNumbers));
                return JsonResponseUtil.succ();
            } else {
                log.error("往手机号{}发送短信失败,错误码为{},错误消息为{}", phoneNumbers, code, response.body.getMessage());
                return JsonResponseUtil.fail(DetailedErrorType.SMS_SERVICE_BUSINESS_ERROR);
            }
        } catch (TeaUnretryableException tue) {
            log.error("发送短信网络错误,错误信息={},请求信息={}", tue.getMessage(), tue.getLastRequest());
            return JsonResponseUtil.fail(DetailedErrorType.SMS_SERVICE_NETWORK_ERROR);
        } catch (TeaException te) {
            log.error("发送短信业务错误,错误码={},错误信息={},详情信息={}", te.getStatusCode(), te.getMessage(), te.getData());
            return JsonResponseUtil.fail(DetailedErrorType.SMS_SERVICE_BUSINESS_ERROR);
        } catch (Exception e) {
            log.error("发送短信错误：" + e);
            return JsonResponseUtil.fail(SourceErrorType.SERVICE);
        }
    }

    /**
     * 校验手机号码
     */
    private static boolean checkPhoneNumber(String phone) {
        String regex = "^\\d{8,20}$";
        Pattern p = Pattern.compile(regex);
        Matcher m = p.matcher(phone);
        return m.matches();
    }

    /**
     * 校验短信签名和短信模板
     */
    private boolean checkSignNameAndTemplateCode(String reqSignName, String reqTemplateCode) {
        List<String> signNames = Arrays.asList(signName.split(StrPool.COMMA));
        if (!signNames.contains(reqSignName)) {
            return false;
        }
        List<String> templateCodes = Arrays.asList(templateCode.split(StrPool.COMMA));
        if (!templateCodes.contains(reqTemplateCode)) {
            return false;
        }
        return true;
    }

    private static String getSmsCodeCountKey(String yearMonthDay, String phone) {
        return String.format("%s:%s:%s", "smsSendCount", yearMonthDay, phone);
    }

}
