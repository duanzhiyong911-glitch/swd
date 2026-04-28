package com.swd.ljdw.protocol.util;

public class BCD8421Operater {

	/**
	 * BCD字节数组===>String
	 * 
	 * @param bytes
	 * @return 十进制字符串
	 */
	public static String bcdString(byte[] bytes) {
		StringBuilder temp = new StringBuilder(bytes.length * 2);
		for (int i = 0; i < bytes.length; i++) {
			// 高四位
			int high = (bytes[i] & 0xf0) >>> 4;
			if(high>=10) {
				throw new RuntimeException(Integer.toHexString(bytes[i])+" high out of bcd range");
			}
			temp.append(high);
			// 低四位
			int low = bytes[i] & 0x0f;
			if(low>=10) {
				throw new RuntimeException(Integer.toHexString(bytes[i])+" low out of bcd range");
			}
			temp.append(low);
		}
		return temp.toString();
//		return temp.toString().substring(0, 1).equalsIgnoreCase("0") ? temp.toString().substring(1) : temp.toString();
	}

	public static String byteArrayToBcdHexString(byte[] input) {
		StringBuilder sb = new StringBuilder();

		for (int i = 0; i < input.length; i++) {
			int higher = (input[i] >> 4) & 0x0F;
			int lower = input[i] & 0x0F;

			sb.append(Integer.toHexString(higher));
			sb.append(Integer.toHexString(lower));
		}

		return sb.toString();
	}


	/**
	 * 字符串==>BCD字节数组
	 * 
	 * @param str
	 * @return BCD字节数组
	 */
	public static byte[] stringBcd(String str) {
		// 奇数,前补零
//		if ((str.length() & 0x1) == 1) {
//			str = "0" + str;
//		}
		if ((str.length() & 0x01) != 0) {
			throw new RuntimeException("字符个数应该为偶数");
		}

		byte ret[] = new byte[str.length() / 2];
		byte bs[] = str.getBytes();
		for (int i = 0; i < ret.length; i++) {
			byte high = ASCIIBcd(bs[2 * i]);
			byte low = ASCIIBcd(bs[2 * i + 1]);
			ret[i] = (byte) ((high << 4) | low);
		}
		return ret;
	}

	private static byte ASCIIBcd(byte asc) {
		if ((asc >= '0') && (asc <= '9'))
			return (byte) (asc - '0');
//		else if ((asc >= 'A') && (asc <= 'F'))
//			return (byte) (asc - 'A' + 10);
//		else if ((asc >= 'a') && (asc <= 'f'))
//			return (byte) (asc - 'a' + 10);
		else
			throw new RuntimeException("字符为"+(char)asc + " 数值为" +asc +" out of bcd range");
//			return (byte) (asc - 48);
	}
	
	public static void main(String[] args) {
		try {
			System.out.println(HexStringUtils.splitHexString(stringBcd("123}")));
		} catch (Exception e) {
			e.printStackTrace();
		}
		try {
			System.out.println(bcdString(HexStringUtils.hexString2Bytes("1A")));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
}
