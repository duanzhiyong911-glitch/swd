/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.entity.request;

import java.util.Arrays;

/**
 *  @author gsb
 *
 * @date 2020年5月15日  
 */
public class ControllParam {
	
	/* 指令内容 */
    private byte[] data ;
	/* 发送主信令 */
    private int cmd;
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
	@Override
	public String toString() {
		return "ControllParam [data=" + Arrays.toString(data) + ", cmd=" + cmd + "]";
	}
    
    

}
