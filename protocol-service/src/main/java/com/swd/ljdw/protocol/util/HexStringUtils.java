package com.swd.ljdw.protocol.util;

import io.netty.buffer.ByteBuf;

import java.util.Objects;

public class HexStringUtils {

	private static final char[] DIGITS_HEX = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F' };

	public static char[] encodeHex(byte[] data) {
		int l = data.length;
		char[] out = new char[l << 1];
		for (int i = 0, j = 0; i < l; i++) {
			out[j++] = DIGITS_HEX[(0xF0 & data[i]) >>> 4];
			out[j++] = DIGITS_HEX[0x0F & data[i]];
		}
		return out;
	}

	protected static byte[] decodeHex(char[] data) {
		int len = data.length;
		if ((len & 0x01) != 0) {
			throw new RuntimeException("字符个数应该为偶数");
		}
		byte[] out = new byte[len >> 1];
		for (int i = 0, j = 0; j < len; i++) {
			int f = toDigit(data[j], j) << 4;
			j++;
			f |= toDigit(data[j], j);
			j++;
			out[i] = (byte) (f & 0xFF);
		}
		return out;
	}

	protected static int toDigit(char ch, int index) {
		int digit = Character.digit(ch, 16);
		if (digit == -1) {
			throw new RuntimeException("Illegal hexadecimal character " + ch + " at index " + index);
		}
		return digit;
	}

	public static String toHexString(byte[] bs) {
		return new String(encodeHex(bs));
	}

	public static byte[] hexString2Bytes(String hex) {
		return decodeHex(hex.toCharArray());
	}

	public static byte[] chars2Bytes(char[] bs) {
		return decodeHex(bs);
	}

	public static String splitHexString(byte[] bs) {
		String str = new String(encodeHex(bs));
		return splitHexString(str);
	}
	
	public static String toIntegerString(byte[] data, int startIndex, int len){
        byte[] value = new byte[len];
        System.arraycopy(data, startIndex, value, 0, len);
        
        StringBuilder str = new StringBuilder("");
		for(int i=0;i<value.length;i++) {
			str.append(NumberUtils.addZeroForNum(value[i] & 0xFF, 2));
		}
		return str.toString();
	}
	
	public static String splitIntegerString(byte[] data, int startIndex, int len) {
		return splitHexString(toIntegerString(data, startIndex, len));
	}
	
	public static String splitHexString(byte[] data, int startIndex, int len) {
        byte[] tmp = new byte[len];
        System.arraycopy(data, startIndex, tmp, 0, len);
		String str = new String(encodeHex(tmp));
		return splitHexString(str);
	}
	
	public static String splitHexString(String str) {
		StringBuilder strBuilder = new StringBuilder();
		for(int i=0; i<=str.length()-2; i=i+2) {
			if(i==str.length()-2) {
				strBuilder.append(str.charAt(i)).append(str.charAt(i+1));
				break;
			}
			strBuilder.append(str.charAt(i)).append(str.charAt(i+1)).append("-");
		}
		return strBuilder.toString();
	}
	
	
	public static String splitHexString(ByteBuf in) {
		int readerIndex = in.readerIndex();
		int readableBytes = in.readableBytes();
		byte[] dst = new byte[readableBytes];
		in.getBytes(readerIndex, dst);
		return splitHexString(dst);
	}

	public static String oneByteToHexString(byte bs) {
		char[] out = new char[2];
		out[0] = DIGITS_HEX[(0xF0 & bs) >>> 4];
		out[1] = DIGITS_HEX[0x0F & bs];
		return new String(out);
	}
	public static String adjustHexDump(String hexDump) {
		if (Objects.nonNull(hexDump) && (hexDump.length() & 0x01) != 0) {
			return "0" + hexDump;
		}
		return hexDump;
	}

	public static void main(String[] args) {
		/*String s = "abc你好";
		String hex = toHexString(s.getBytes());

		String decode = new String(hexString2Bytes(hex));
		System.out.println("原字符串:" + s);
		System.out.println("十六进制字符串:" + hex);
		System.out.println("还原:" + decode);*/


		/*byte[] b=new byte[]{0,0,-80,-111,-113,-15};
		String hex1 = toHexString(b);
		System.out.println("十六进制字符串:" + hex1);*/
		byte[] data=HexStringUtils.hexString2Bytes("113466574C");
		char[] chars=encodeHex(data);
		System.out.println("字符数组:" + chars);

	}
}