package com.swd.ljdw.protocol.config;

import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.BaseProtocolType;
import io.netty.channel.ChannelHandler;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author LSY
 * @since 2022/2/17
 */
@Data
@Validated
public class ProtocolProperty {
    /** 协议名称 */
    @NotBlank
    private String protocolName;
    /** 传输层协议类型 */
    @NotNull
    private BaseProtocolType baseProtocolType;
    /** 协议监听端口 */
    @NotNull
    private Integer port;
    /** 协议初始化类 */
    @NotNull
    private Class<? extends ChannelHandler> initClass;
    /** 指令下发类 */
    private Class<? extends MsgProcessServiceBase> msgProcessServiceClass;
    /** 协议工作线程数 */
    private Integer workerSize;
    /** 是否启用 */
    private Boolean useFlag = Boolean.TRUE;
}
