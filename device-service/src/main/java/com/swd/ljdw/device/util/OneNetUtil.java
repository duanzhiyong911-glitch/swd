package com.swd.ljdw.device.util;

import onenet.edp.Common.MsgType;
import onenet.edp.ConnectMsg;
import onenet.edp.EdpKit;
import onenet.edp.EdpMsg;
import onenet.edp.PingMsg;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.List;

public class OneNetUtil {
	
//	private static final String devKey = "aCV5NqVc9VMVw01IYEeqzZ2Gar0=";//http
	
	private static final String devKey = "4t1CfN5an4GkdjWqXuqv7Z4GApo=";//tcp
	
//	private static final String devKey = "rN5gdTUrpmC7YZk3sn5i6QTkWas=";//EDP
	
	public static void main(String[] args) throws IOException, InterruptedException {
//		sendHeartbeat(559512883);//http
		sendHeartbeat(560034265);//TCP
//		sendHeartbeat(560218226);//EDP
	}
	
	public static void sendHeartbeat(Integer devId) throws IOException, InterruptedException {
		// 与服务器建立socket连接
		String serverIp = "jjfaedp.hedevice.com";
		int serverPort = 876;
		Socket socket = new Socket(serverIp, serverPort);
		socket.setSoTimeout(10 * 1000); // 设置超时时长为10s
		InputStream inStream = socket.getInputStream();
		OutputStream outStream = socket.getOutputStream();

		// 向服务器发送连接请求
		ConnectMsg connectMsg = new ConnectMsg();
		byte[] packet = connectMsg.packMsg(devId, devKey);
		outStream.write(packet);

		Thread.sleep(500);
		// 接收服务器的连接响应
		EdpKit kit = new EdpKit(); // 初始化一个EdpKit实例，用于服务器响应包的数据解析
		byte[] readBuffer = new byte[1024]; // 接收数据的缓存池
		int readSize = inStream.read(readBuffer);
		if (readSize > 0) {
			byte[] recvPacket = new byte[readSize];
			System.arraycopy(readBuffer, 0, recvPacket, 0, readSize);
			List<EdpMsg> msgs = kit.unpack(recvPacket);
			if (msgs == null || msgs.size() > 1) {
				LogUtil.warn("[connect responce]receive packet exception.devId="+devId);
			} else {
				EdpMsg msg = msgs.get(0);
				if (msg.getMsgType() != MsgType.CONNRESP) {
					LogUtil.warn("[connect responce]responce packet is not connect responce.type:" + msg.getMsgType());
				}
			}
		}

		// 向服务器发送心跳
		PingMsg pingMsg = new PingMsg();
		outStream.write(pingMsg.packMsg());
		readSize = inStream.read(readBuffer);
		if (readSize > 0) {
			byte[] recvPacket = new byte[readSize];
			System.arraycopy(readBuffer, 0, recvPacket, 0, readSize);
//			LogUtil.info("[ping responce]packet:" + byteArrayToString(recvPacket));
		}

		// 关闭socket连接
		socket.close();
		inStream.close();
		outStream.close();
	}
	
	
	
	/**
	 * byte数组转换转16进制字符串
	 * @param array
	 * @return hex string. if array is null, return null.
	 */
	@SuppressWarnings("unused")
	private static String byteArrayToString(byte[] array) {
		if (array == null) {
			return null;
		}

		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < array.length; i++) {
			String hex = Integer.toHexString(array[i] & 0xff);
			if (hex.length() == 1) {
				sb.append("0" + hex);
			} else {
				sb.append(hex);
			}
		}

		return sb.toString();
	}
	
}
