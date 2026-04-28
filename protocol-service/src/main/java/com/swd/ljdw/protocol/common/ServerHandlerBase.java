
package com.swd.ljdw.protocol.common;

import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.pojo.Voice;
import com.swd.ljdw.protocol.protoFileGT06.service.MsgProcessServiceImpl;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.IPUtil;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.skywalking.apm.toolkit.trace.Trace;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.InetSocketAddress;
import java.util.Objects;

/**  
* <p>netty服务端处理类: </p>   
* @author xuejun  
* @date 2019年12月18日 下午3:55:44
*/
@Slf4j
public class ServerHandlerBase extends ChannelInboundHandlerAdapter {
	
	@Autowired
	protected SessionManageService sessionManageService;
    @Autowired
    private TerminalService terminalService;
    @Autowired
    private MsgProcessServiceImpl msgProcessServiceFileGT06;
    @Autowired
    private MQProducer mqProductService;
    @Autowired
    private RedisService redisService;

    //有客户端连接服务器会触发此函数
    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        InetSocketAddress insocket = (InetSocketAddress) ctx.channel().remoteAddress();
        String clientIp = insocket.getAddress().getHostAddress();
    	if(IPUtil.isInSLBRange(clientIp)) {
    		return;
    	}
    	log.debug("TCP创建连接触发，channelId=[{}]", ctx.channel().id().asLongText());
    	sessionManageService.addChannel(ctx);
    }

    //终止连接会触发此函数
    //ctx多次disconnect或者close不会再次出发channelInactive
    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        String imei = ctx.channel().attr(MsgProcessServiceImpl.IMEI_ATTR_KEY).get();
        if (StringUtil.isNotEmpty(imei)){
            try {
                PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
                String voiceListKey = RedisConstant.REDIS_BIG_VOICE_LIST + imei;
                Long voiceLen = redisService.getListLength(voiceListKey);
                Terminal ter = terminalService.getTypeByImei(imei);
                if (!Objects.isNull(voiceLen) && voiceLen > 0 && !Objects.isNull(ter) &&
                        MachineTypeEnum.R56LF.equalByMachineId(ter.getMachineTypeId())){
                    Voice voice = msgProcessServiceFileGT06.saveAndGetVoiceFile(imei);
                    log.warn("imei:{} TCP断开连接触发，保存未保存录音数据",imei);
                    mqProductService.sendVoiceMsg(voice);
                }
            } finally {
                PlatformFlagContext.reset();
            }
        }
        InetSocketAddress insocket = (InetSocketAddress) ctx.channel().remoteAddress();
        String clientIp = insocket.getAddress().getHostAddress();
    	if(IPUtil.isInSLBRange(clientIp)) {
    		return;
    	}
    	log.debug("imei:{},TCP断开连接触发，channelId=[{}]", imei, ctx.channel().id().asLongText());
    	sessionManageService.delChannelById(ctx.channel().id().asLongText());
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        String socketString = ctx.channel().remoteAddress().toString();
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent event = (IdleStateEvent) evt;
            if (event.state() == IdleState.READER_IDLE) {
                log.warn("Client: {} READER_IDLE 读超时", socketString);
                ctx.disconnect();
            } else if (event.state() == IdleState.WRITER_IDLE) {
                log.warn("Client: {} WRITER_IDLE 写超时", socketString);
                ctx.disconnect();
            } else if (event.state() == IdleState.ALL_IDLE) {
                log.warn("Client: {} ALL_IDLE 总超时", socketString);
                ctx.disconnect();
            }
        }
    }

    //发生异常会触发此函数
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        InetSocketAddress insocket = (InetSocketAddress) ctx.channel().remoteAddress();
        String clientIp = insocket.getAddress().getHostAddress();
    	if(!IPUtil.isInSLBRange(clientIp)) {
    		log.warn("channelId=[{}]发生了错误,此连接被关闭",ctx.channel().id().asLongText(),cause);
    	}
        ctx.close();
    }
    
}
