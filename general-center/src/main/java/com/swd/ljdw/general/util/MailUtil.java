package com.swd.ljdw.general.util;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.device.RemoteExpireMsgController;
import com.swd.ljdw.commons.constant.EmailChannelConstant;
import com.swd.ljdw.commons.constant.EmailTypeConstant;
import com.swd.ljdw.commons.constant.MsgPushParamConstant;
import com.swd.ljdw.commons.pojo.EmailPushDto;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.entity.dto.mid.EmailAccount;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.activation.DataHandler;
import javax.annotation.PostConstruct;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.util.ByteArrayDataSource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

@Slf4j
@Component
@RefreshScope
public class MailUtil implements EnvironmentAware {

    @Value("${mail.channels}")
    private String channels;

    private Environment environment;

    @Autowired
    private RemoteExpireMsgController remoteExpireMsgController;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    /** 邮箱推送渠道配置信息 */
    private static final Map<String, Properties> EMAIL_PUSH_PROP_MAP = new HashMap<>();
    /** 邮箱推送账号信息 */
    private static final Map<String, EmailAccount> EMAIL_PUSH_ACCOUNT_MAP = new HashMap<>();

    @PostConstruct
    public void init() {
        if (CharSequenceUtil.isBlank(channels)) {
            log.error("邮箱渠道为空！");
            return;
        }
        for (String channel : channels.split(StrPool.COMMA)) {
            String host = environment.getProperty(CharSequenceUtil.format("mail.{}.host", channel));
            String from = environment.getProperty(CharSequenceUtil.format("mail.{}.from", channel));
            String user = environment.getProperty(CharSequenceUtil.format("mail.{}.user", channel));
            String pwd = environment.getProperty(CharSequenceUtil.format("mail.{}.pwd", channel));
            String port = environment.getProperty(CharSequenceUtil.format("mail.{}.port", channel));
            String timeOut = environment.getProperty(CharSequenceUtil.format("mail.{}.timeout", channel));
            String connectionTimeOut = environment.getProperty(CharSequenceUtil.format("mail.{}.connectiontimeout", channel));
            String writeTimeOut = environment.getProperty(CharSequenceUtil.format("mail.{}.writetimeout", channel));
            if (CharSequenceUtil.isNotBlank(host) && CharSequenceUtil.isNotBlank(port) && CharSequenceUtil.isNotBlank(timeOut)
                    && CharSequenceUtil.isNotBlank(connectionTimeOut) && CharSequenceUtil.isNotBlank(writeTimeOut)) {
                Properties properties = new Properties();
                //需要经过授权，也就是有户名和密码的校验，这样才能通过验证（一定要有这一条）
                properties.setProperty("mail.smtp.auth", "true");
                properties.setProperty("mail.smtp.host", host);
                properties.setProperty("mail.smtp.port", port);
                properties.setProperty("mail.smtp.timeout", timeOut);
                properties.setProperty("mail.smtp.connectiontimeout", connectionTimeOut);
                properties.setProperty("mail.smtp.writetimeout", writeTimeOut);
                properties.setProperty("mail.transport.protocol", "smtp");
                if (Objects.equals(channel, EmailChannelConstant.ELHALCON)) {
                    properties.setProperty("mail.smtp.starttls.enable", "true");
                    properties.setProperty("mail.smtp.starttls.required", "true");
                    properties.setProperty("mail.smtp.ssl.protocols", "TLSv1.2");
                    properties.setProperty("mail.smtp.auth.mechanisms", "LOGIN");
                    properties.setProperty("mail.smtp.auth.plain.disable", "true");
                    // 禁用SSL重新协商，避免在DATA命令后重新协商导致的错误
                    properties.setProperty("mail.smtp.ssl.checkserveridentity", "false");
                    properties.setProperty("mail.smtp.ssl.trust", "*");
                }
                EMAIL_PUSH_PROP_MAP.put(channel, properties);
                log.info(CharSequenceUtil.format("{}邮箱推送渠道配置信息加载成功！", channel));
            } else {
                log.error(CharSequenceUtil.format("{}邮箱推送渠道配置信息加载失败！", channel));
            }
            if (CharSequenceUtil.isNotBlank(host) && CharSequenceUtil.isNotBlank(from)
                    && CharSequenceUtil.isNotBlank(user) && CharSequenceUtil.isNotBlank(pwd)) {
                EmailAccount emailAccount = new EmailAccount(host, from, user, pwd);
                EMAIL_PUSH_ACCOUNT_MAP.put(channel, emailAccount);
                log.info(CharSequenceUtil.format("{}邮箱推送账号信息加载成功！", channel));
            } else {
                log.error(CharSequenceUtil.format("{}邮箱推送账号信息加载失败！", channel));
            }
        }
    }

    /**
     * 发送邮件
     *
     * @param emailPushDto 邮箱推送入参
     */
    public void sendMail(EmailPushDto emailPushDto) {
        String subject = emailPushDto.getSubject();
        String context = emailPushDto.getContext();
        String recipients = emailPushDto.getRecipients();
        String channel = emailPushDto.getChannel();
        if (CharSequenceUtil.isBlank(subject)
                || CharSequenceUtil.isBlank(context)
                || CharSequenceUtil.isBlank(recipients)
                || CharSequenceUtil.isBlank(channel)) {
            log.error("发送邮件缺少信息！");
            return;
        }
        Transport transport = null;
        // 获取推送渠道信息和渠道账号信息
        Properties properties = EMAIL_PUSH_PROP_MAP.get(channel);
        EmailAccount emailAccount = EMAIL_PUSH_ACCOUNT_MAP.get(channel);
        String[] toAddressArray = null;
        if (recipients.contains(";")){
            toAddressArray = recipients.split(";");
        } else if (recipients.contains(",")){
            toAddressArray = recipients.split(",");
        } else {
            toAddressArray = recipients.split(";");
        }
        // 不是定制推送渠道且发送地址是海外的则走阿里推送渠道
        if (!EmailChannelConstant.ELHALCON.equals(channel)) {
            for (String toAddress : toAddressArray) {
                if (AlibabaSendMailUtil.checkSendFromAlibaba(toAddress)) {
                    AlibabaSendMailUtil.send(subject, context, toAddress);
                }
            }
        }
        try {
            // 加载收件人地址
            InternetAddress[] sendTo = new InternetAddress[toAddressArray.length];
            for (int i = 0; i < toAddressArray.length; i++) {
                sendTo[i] = new InternetAddress(toAddressArray[i]);
            }
            Session session = Session.getInstance(properties);
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(emailAccount.getFrom()));
            message.addRecipients(MimeMessage.RecipientType.BCC, sendTo);
            message.setSubject(subject);
            if (Objects.equals(EmailTypeConstant.EXPIRE_EMAIL, emailPushDto.getMessageType())) {
                String currentNowDay = DateTimeUtil.getCurrentNowDay();
                message.setContent(buildExpireEmailContent(currentNowDay, emailPushDto));
            } else {
                message.setContent(context, "text/html;charset=utf-8");
            }
            //保存邮件
            message.saveChanges();

            transport = session.getTransport("smtp");
            transport.connect(emailAccount.getHost(), emailAccount.getUser(), emailAccount.getPassword());
            //发送消息
            transport.sendMessage(message, message.getAllRecipients());
            log.info("渠道{}发送邮件成功, recipients:{}, emailAccount:{}", channel, recipients, JSON.toJSONString(emailAccount));
        } catch (Exception e) {
            log.error("渠道{}发送邮箱失败, recipients:{}, emailAccount:{}", channel, recipients, JSON.toJSONString(emailAccount), e);
        } finally {
            if (Objects.nonNull(transport)) {
                try {
                    //关闭连接
                    transport.close();
                } catch (MessagingException e) {
                    log.error("邮件服务关闭异常", e);
                }
            }
        }
    }

    private Multipart buildExpireEmailContent(String currentNowDay, EmailPushDto emailPushDto) throws Exception {
        // 正文
        MimeBodyPart messageBodyPart = new MimeBodyPart();
        messageBodyPart.setContent(emailPushDto.getContext(), "text/html;charset=utf-8");
        // 附件
        MimeBodyPart attachmentPart = new MimeBodyPart();
        attachmentPart.setFileName(currentNowDay + StringUtils.SPACE + emailPushDto.getSubject() + ".xlsx");
        byte[] expireMsgListOutStream = remoteExpireMsgController.getExpireMsgListOutStream(
                (String) emailPushDto.getExtParam().get(MsgPushParamConstant.LANG),
                (String) emailPushDto.getExtParam().get(MsgPushParamConstant.DETAIL_ID)
        );
        ByteArrayDataSource dataSource = new ByteArrayDataSource(expireMsgListOutStream, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        attachmentPart.setDataHandler(new DataHandler(dataSource));

        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(messageBodyPart);
        multipart.addBodyPart(attachmentPart);
        return multipart;
    }

    public static void main(String[] args) throws MessagingException {
        Properties properties = new Properties();
//        properties.setProperty("mail.smtp.auth", "true");
//        properties.setProperty("mail.smtp.host", "mail.iotalert.net");
//        properties.setProperty("mail.smtp.port", "25");
//        properties.setProperty("mail.smtp.timeout", "60000");
//        properties.setProperty("mail.smtp.connectiontimeout", "60000");
//        properties.setProperty("mail.smtp.writetimeout", "60000");
//        properties.setProperty("mail.transport.protocol", "smtp");

        properties.setProperty("mail.smtp.auth", "true");
        properties.setProperty("mail.smtp.host", "mail.elhalcon.com.co");
        properties.setProperty("mail.smtp.port", "587");
        properties.setProperty("mail.smtp.timeout", "60000");
        properties.setProperty("mail.smtp.connectiontimeout", "60000");
        properties.setProperty("mail.smtp.writetimeout", "60000");
        properties.setProperty("mail.smtp.starttls.enable", "true");
        properties.setProperty("mail.smtp.starttls.required", "true");
        properties.setProperty("mail.smtp.ssl.protocols", "TLSv1.2");
        properties.setProperty("mail.smtp.auth.mechanisms", "LOGIN");
        properties.setProperty("mail.smtp.auth.plain.disable", "true");
        // 禁用SSL重新协商，避免在DATA命令后重新协商导致的错误
        properties.setProperty("mail.smtp.ssl.checkserveridentity", "false");
        properties.setProperty("mail.smtp.ssl.trust", "*");
//        properties.setProperty("mail.debug", "true");

//        properties.setProperty("mail.smtp.ssl.enable", "true");
//        properties.setProperty("mail.smtp.ssl.checkserveridentity", "false");  // 跳过身份验证
//        properties.setProperty("mail.smtp.ssl.trust", "*");
//        properties.setProperty("mail.smtp.socketFactory.port", "465");
//        properties.setProperty("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");


        String subject = "Email verification code";
        String context = "Dear user, the platform verification code is: 991760, and the verification code is valid within 30 minutes. If it is not my own operation, please ignore it";
        String recipients = "2043828556@qq.com";

//        EmailAccount emailAccount = new EmailAccount("mail.iotalert.net", "alert@iotalert.net", "alert@iotalert.net", "swd@2023");
        EmailAccount emailAccount = new EmailAccount("mail.elhalcon.com.co", "soporte@elhalcon.com.co", "soporte@elhalcon.com.co", "Grenlnk$2023");

        String[] toAddressArray = recipients.split(";");
        // 加载收件人地址
        InternetAddress[] sendTo = new InternetAddress[toAddressArray.length];
        for (int i = 0; i < toAddressArray.length; i++) {
            sendTo[i] = new InternetAddress(toAddressArray[i]);
        }
        Session session = Session.getInstance(properties);
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(emailAccount.getFrom()));
        message.addRecipients(MimeMessage.RecipientType.BCC, sendTo);
        message.setSubject(subject);
        message.setContent(context, "text/html;charset=utf-8");
        //保存邮件
        message.saveChanges();

        Transport transport = null;
        transport = session.getTransport("smtp");
        transport.connect(emailAccount.getHost(), emailAccount.getUser(), emailAccount.getPassword());
        //发送消息
        transport.sendMessage(message, message.getAllRecipients());
        log.info("发送邮件成功, recipients:{}, emailAccount:{}", recipients, JSON.toJSONString(emailAccount));
    }
}