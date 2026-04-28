package com.swd.ljdw.protocol.protoCoBan.server.codec;

import com.swd.ljdw.protocol.pojo.LoginMsg;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
/**
 * @author ch
 * @since 2024/8/13
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class CoBanRegistrationMsgDecoder extends MessageToMessageDecoder<String> {

    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {
        // 匹配imei
        Matcher matcher = Pattern.compile("imei:(\\d+),").matcher(msg);
        if (matcher.find()) {
            // 提取第一个匹配的组，即imei后的数字
            String imei = matcher.group(1);
            LoginMsg loginMsg = LoginMsg.builder().imei(imei).build();
            out.add(loginMsg);
        } else {
            log.error("coban303G设备登录报文异常：{}", msg);
        }
    }
}
