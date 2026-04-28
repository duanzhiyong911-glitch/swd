package com.swd.ljdw.protocol.pojo;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

import com.swd.ljdw.protocol.common.MsgProcessServiceBase;

import io.netty.channel.ChannelHandler;

@XmlAccessorType(XmlAccessType.FIELD)  
@XmlRootElement(name = "protocal")
@XmlType(propOrder = { "type", "name", "port", "useFlag", "implClass", "initClass"})
public class Protocal {
	
	private String type;
	
	private String name;
	
	private Integer port;
	
	private Boolean useFlag;
	
	private Class<? extends MsgProcessServiceBase> implClass;
	
	private Class<? extends ChannelHandler> initClass;

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getPort() {
		return port;
	}

	public void setPort(Integer port) {
		this.port = port;
	}

	public Boolean getUseFlag() {
		return useFlag;
	}

	public void setUseFlag(Boolean useFlag) {
		this.useFlag = useFlag;
	}

	public Class<? extends MsgProcessServiceBase> getImplClass() {
		return implClass;
	}

	public void setImplClass(Class<? extends MsgProcessServiceBase> implClass) {
		this.implClass = implClass;
	}

	public Class<? extends ChannelHandler> getInitClass() {
		return initClass;
	}

	public void setInitClass(Class<? extends ChannelHandler> initClass) {
		this.initClass = initClass;
	}

	@Override
	public String toString() {
		return "Protocal [type=" + type + ", name=" + name + ", port=" + port + ", useFlag=" + useFlag + ", implClass="
				+ implClass + ", initClass=" + initClass + "]";
	}
	
}
