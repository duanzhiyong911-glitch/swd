/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.entity;

import java.util.Arrays;

import com.alibaba.fastjson.annotation.JSONField;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoS288.entity.MsgHeader;

/**
 *  @author gsb
 *
 * @date 2020年4月15日  
 */
public class PackageData {
	
        //16byte 消息头
		protected MsgHeader msgHeader;
		// 消息体字节数组
		@JSONField(serialize=false)
		protected byte[] msgBodyBytes;
		//原始报文
		@JSONField(serialize=false)
		protected byte[] originalBytes;
		//校验码
		protected int checkSum;
		/**会话*/
		protected Session session;
		
		public MsgHeader getMsgHeader() {
			return msgHeader;
		}

		public void setMsgHeader(MsgHeader msgHeader) {
			this.msgHeader = msgHeader;
		}

		public byte[] getMsgBodyBytes() {
			return msgBodyBytes;
		}

		public void setMsgBodyBytes(byte[] msgBodyBytes) {
			this.msgBodyBytes = msgBodyBytes;
		}

		public Session getSession() {
			return session;
		}

		public void setSession(Session session) {
			this.session = session;
		}
		public byte[] getOriginalBytes() {
			return originalBytes;
		}

		public void setOriginalBytes(byte[] originalBytes) {
			this.originalBytes = originalBytes;
		}
		
		public int getCheckSum() {
			return checkSum;
		}

		public void setCheckSum(int checkSum) {
			this.checkSum = checkSum;
		}

		@Override
		public String toString() {
			return "PackageData [msgHeader=" + msgHeader + ", msgBodyBytes=" + Arrays.toString(msgBodyBytes)
					+ ", originalBytes=" + Arrays.toString(originalBytes) + ", checkSum=" + checkSum + ", session="
					+ session + "]";
		}

		
        

}
