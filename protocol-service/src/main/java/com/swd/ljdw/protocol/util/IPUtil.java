package com.swd.ljdw.protocol.util;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

public class IPUtil {

	public static boolean isInSLBRange(String ip) {
        return isInRange(ip, "100.64.0.0/10");
    }
	
	public static boolean isInRange(String ip, String cidr) {
        String[] ips = ip.split("\\.");
        int ipAddr = (Integer.parseInt(ips[0]) << 24)
                | (Integer.parseInt(ips[1]) << 16)
                | (Integer.parseInt(ips[2]) << 8) | Integer.parseInt(ips[3]);
        int type = Integer.parseInt(cidr.replaceAll(".*/", ""));
        int mask = 0xFFFFFFFF << (32 - type);
        String cidrIp = cidr.replaceAll("/.*", "");
        String[] cidrIps = cidrIp.split("\\.");
        int cidrIpAddr = (Integer.parseInt(cidrIps[0]) << 24)
                | (Integer.parseInt(cidrIps[1]) << 16)
                | (Integer.parseInt(cidrIps[2]) << 8)
                | Integer.parseInt(cidrIps[3]);
 
        return (ipAddr & mask) == (cidrIpAddr & mask);
    }
	
	/**
	 * 把IP拆分位int数组
	 * 
	 * @param ip
	 * @return
	 * @throws Exception
	 */
	public static int[] getIntIPValue(String ip) throws Exception {
		String[] sip = ip.split("[.]");
		// if (sip.length != 4) {
		// throw new Exception("error IPAddress");
		// }
		int[] intIP = { Integer.parseInt(sip[0]), Integer.parseInt(sip[1]), Integer.parseInt(sip[2]),
				Integer.parseInt(sip[3]) };
		return intIP;
	}

	/**
	 * 把byte类型IP地址转化位字符串
	 * 
	 * @param address
	 * @return
	 * @throws Exception
	 */
	public static String getStringIPValue(byte[] address) throws Exception {
		int first = BitOperator.oneByteToInteger(address[0]);
		int second = BitOperator.oneByteToInteger(address[1]);
		int third = BitOperator.oneByteToInteger(address[2]);
		int fourth = BitOperator.oneByteToInteger(address[3]);
		
		return first + "." + second + "." + third + "." + fourth;
	}

	public static String getIp() {
		Enumeration netInterfaces;
		try {
			netInterfaces = NetworkInterface.getNetworkInterfaces();
		} catch (SocketException var6) {
			throw new RuntimeException(var6);
		}
		String localIpAddress = null;
		while(netInterfaces.hasMoreElements()) {
			NetworkInterface netInterface = (NetworkInterface)netInterfaces.nextElement();
			Enumeration<InetAddress> ipAddresses = netInterface.getInetAddresses();
			while(ipAddresses.hasMoreElements()) {
				InetAddress ipAddress = (InetAddress)ipAddresses.nextElement();
				if (isPublicIpAddress(ipAddress)) {
					String publicIpAddress = ipAddress.getHostAddress();
					return publicIpAddress;
				}
				if (isLocalIpAddress(ipAddress)) {
					localIpAddress = ipAddress.getHostAddress();
				}
			}
		}
		return localIpAddress;
	}

	private static boolean isPublicIpAddress(InetAddress ipAddress) {
		return !ipAddress.isSiteLocalAddress() && !ipAddress.isLoopbackAddress() && !isV6IpAddress(ipAddress);
	}

	private static boolean isLocalIpAddress(InetAddress ipAddress) {
		return ipAddress.isSiteLocalAddress() && !ipAddress.isLoopbackAddress() && !isV6IpAddress(ipAddress);
	}

	private static boolean isV6IpAddress(InetAddress ipAddress) {
		return ipAddress.getHostAddress().contains(":");
	}
	
}
