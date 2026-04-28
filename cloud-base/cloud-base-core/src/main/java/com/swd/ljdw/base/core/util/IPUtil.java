package com.swd.ljdw.base.core.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.server.reactive.ServerHttpRequest;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;
import java.util.Objects;

public class IPUtil {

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

	public static String getRemoteIp(ServerHttpRequest request) {
        // https://help.aliyun.com/zh/slb/application-load-balancer/use-cases/preserve-client-ip-addresses
        // 阿里云ALB传递真实客户端IP的请求头
        String realIp = request
                .getHeaders()
                .getFirst("X-Forwarded-For");

        if (StringUtils.isNotBlank(realIp)) {
            // 如果X-Forwarded-For有多个IP，取第一个为客户端真实IP
            String[] ips = realIp.split(",");
            realIp = ips[0].trim();
        }

        if (StringUtils.isBlank(realIp)){
            // fallback到RemoteIp
            realIp = request
                    .getHeaders()
                    .getFirst("RemoteIp");
        }

        if (StringUtils.isBlank(realIp)){
            // fallback到X-Real-IP
            realIp = request
                    .getHeaders()
                    .getFirst("X-Real-IP");
        }

        if (StringUtils.isBlank(realIp)) {
            // 最后的fallback方案
            InetAddress inetAddress = request
                    .getRemoteAddress()
                    .getAddress();

            realIp = Objects.isNull(inetAddress) ? null : inetAddress.getHostAddress();
        }
        return realIp;
	}
}
