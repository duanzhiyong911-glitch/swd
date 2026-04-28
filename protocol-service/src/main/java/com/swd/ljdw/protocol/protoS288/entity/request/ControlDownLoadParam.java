/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.entity.request;

import java.util.Arrays;

/**
 *  @author gsb
 *
 * @date 2020年4月20日  
 */
public class ControlDownLoadParam {
	
	/* 指令内容 */
     private byte[] data ;
	/* 发送主信令 */
     private int cmd = 0;
	/* 发送的子信令 */
     private int revSubCmd = 0;
	/* 接受的主信令，有部分与发送的主信令不一样 */
     private int revMainCmd = 0;
	public byte[] getData() {
		return data;
	}
	public void setData(byte[] data) {
		this.data = data;
	}
	public int getCmd() {
		return cmd;
	}
	public void setCmd(int cmd) {
		this.cmd = cmd;
	}
	public int getRevSubCmd() {
		return revSubCmd;
	}
	public void setRevSubCmd(int revSubCmd) {
		this.revSubCmd = revSubCmd;
	}
	public int getRevMainCmd() {
		return revMainCmd;
	}
	public void setRevMainCmd(int revMainCmd) {
		this.revMainCmd = revMainCmd;
	}
	@Override
	public String toString() {
		return "ControlDownLoadParam [data=" + Arrays.toString(data) + ", cmd=" + cmd + ", revSubCmd=" + revSubCmd
				+ ", revMainCmd=" + revMainCmd + ", getData()=" + Arrays.toString(getData()) + ", getCmd()=" + getCmd()
				+ ", getRevSubCmd()=" + getRevSubCmd() + ", getRevMainCmd()=" + getRevMainCmd() + ", getClass()="
				+ getClass() + ", hashCode()=" + hashCode() + ", toString()=" + super.toString() + "]";
	}
     
     
     

}
