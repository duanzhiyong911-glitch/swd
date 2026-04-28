package com.swd.ljdw.general.util;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.dm.model.v20151123.SingleSendMailRequest;
import com.aliyuncs.dm.model.v20151123.SingleSendMailResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.profile.IClientProfile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 阿里邮箱服务发送工具类
 * @author icxx
 */
@Slf4j
@Component
@RefreshScope
public class AlibabaSendMailUtil {

    private static IAcsClient client ;

    private static List<String> sendMailDomainList = new ArrayList<>();

    /** 地区id */
    private static String regionId;
    /** AccessKeyId */
    private static String accessKeyId;
    /** AccessKeySecret*/
    private static String secret;
    /** 是否通过阿里巴巴邮箱发送 */
    private static String sendMailDomain;

    @Value("${mail.alibaba.regionId}")
    public void setRegionId(String regionId) {
        AlibabaSendMailUtil.regionId = regionId;
    }

    @Value("${mail.alibaba.accessKeyId}")
    public void setAccessKeyId(String accessKeyId) {
        AlibabaSendMailUtil.accessKeyId = accessKeyId;
    }

    @Value("${mail.alibaba.accessKeySecret}")
    public void setSecret(String secret) {
        AlibabaSendMailUtil.secret = secret;
    }

    @Value("${mail.alibaba.sendMailDomain}")
    public void setSendMailDomain(String sendMailDomain) {
        AlibabaSendMailUtil.sendMailDomain = sendMailDomain;
    }

    /**
     * 初始化方法
     */
    @PostConstruct
    public static void init() {
        if (CharSequenceUtil.isNotBlank(sendMailDomain)) {
            String[] split = sendMailDomain.split(StrPool.COMMA);
            sendMailDomainList.addAll(Arrays.asList(split));
        }
        if (CharSequenceUtil.isBlank(accessKeyId) || CharSequenceUtil.isBlank(secret)) {
            log.error("阿里巴巴邮箱服务配置失败！");
        }
        IClientProfile profile = DefaultProfile.getProfile(regionId, accessKeyId, secret);
        client = new DefaultAcsClient(profile);
        log.info("阿里巴巴邮箱服务配置成功！");
    }

    /**
     * 检查是否通过
     *
     * @param toAddress the to address
     * @return the boolean
     */
    public static boolean checkSendFromAlibaba(String toAddress){
        if (CharSequenceUtil.isBlank(toAddress)) {
            return false;
        }
        for (String item : sendMailDomainList) {
            if (toAddress.contains(item)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Send.
     *
     * @param subject   主题
     * @param context   内容
     * @param toAddress 发送目标邮箱
     */
    public static void send(String subject, String context,String toAddress) {
        SingleSendMailRequest request = new SingleSendMailRequest();
        try {
            //控制台创建的发信地址
            request.setAccountName("info@email.iotlink.net");
            //发信人昵称
            request.setFromAlias("GPS Notice");
            request.setAddressType(1);
            //控制台创建的标签
            request.setTagName("1");
            request.setReplyToAddress(true);
            //可以给多个收件人发送邮件，收件人之间用逗号分开，批量发信建议使用BatchSendMailRequest方式
            //目标地址
            request.setToAddress(toAddress);
            //邮件主题
            request.setSubject(subject);
            //邮件正文
            request.setHtmlBody(context);
            SingleSendMailResponse httpResponse = client.getAcsResponse(request);
            String requestId = httpResponse.getRequestId();
            log.info(CharSequenceUtil.format("发送邮件成功，requestId 为{}，邮箱为：{}",requestId,toAddress));
        } catch (ClientException e) {
            log.error("ErrCode : " + e.getErrCode());
            e.printStackTrace();
        }
    }
}
