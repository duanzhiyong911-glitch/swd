package com.swd.ljdw.protocol.util;

import io.netty.buffer.ByteBuf;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;

@Slf4j
public class BitOperator {

	public static String byteToBit(byte b) {
		return ""
				+ (byte) ((b >> 7) & 0x1) + (byte) ((b >> 6) & 0x1)
				+ (byte) ((b >> 5) & 0x1) + (byte) ((b >> 4) & 0x1)
				+ (byte) ((b >> 3) & 0x1) + (byte) ((b >> 2) & 0x1)
				+ (byte) ((b >> 1) & 0x1) + (byte) ((b >> 0) & 0x1);
	}


	/**
	 * 2进制转10进制
	 *
	 * @param bytes
	 * @return
	 */
	public static int ByteToDecimal(String bytes) {
		return Integer.valueOf(bytes, 2);
	}


	/**
	 * 把一个整形该为byte
	 * 
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public static byte integerTo1Byte(int value) {
		return (byte) (value & 0xFF);
	}

	/**
	 * 把一个整形该为1位的byte数组
	 * 
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public static byte[] integerTo1Bytes(int value) {
		byte[] result = new byte[1];
		result[0] = (byte) (value & 0xFF);
		return result;
	}

	/**
	 * 把一个整形改为2位的byte数组
	 * 
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public static byte[] integerTo2Bytes(int value) {
		byte[] result = new byte[2];
		result[0] = (byte) ((value >>> 8) & 0xFF);
		result[1] = (byte) (value & 0xFF);
		return result;
	}

	/**
	 * 把一个整形改为3位的byte数组
	 * 
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public static byte[] integerTo3Bytes(int value) {
		byte[] result = new byte[3];
		result[0] = (byte) ((value >>> 16) & 0xFF);
		result[1] = (byte) ((value >>> 8) & 0xFF);
		result[2] = (byte) (value & 0xFF);
		return result;
	}

	/**
	 * 把一个整形改为4位的byte数组
	 * 
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public static byte[] integerTo4Bytes(int value){
		byte[] result = new byte[4];
		result[0] = (byte) ((value >>> 24) & 0xFF);
		result[1] = (byte) ((value >>> 16) & 0xFF);
		result[2] = (byte) ((value >>> 8) & 0xFF);
		result[3] = (byte) (value & 0xFF);
		return result;
	}
	/**
	 * 把一个long改为4位的byte数组
	 * 
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public static byte[] integerTo4Bytes(long value){
		byte[] result = new byte[4];
		result[0] = (byte) ((value >>> 24) & 0xFF);
		result[1] = (byte) ((value >>> 16) & 0xFF);
		result[2] = (byte) ((value >>> 8) & 0xFF);
		result[3] = (byte) (value & 0xFF);
		return result;
	}
	

	/**
	 * 把byte[]转化位整形,通常为指令用
	 * 
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public static int byteToInteger(byte[] value) {
		int result;
		if (value.length == 1) {
			result = oneByteToInteger(value[0]);
		} else if (value.length == 2) {
			result = twoBytesToInteger(value);
		} else if (value.length == 3) {
			result = threeBytesToInteger(value);
		} else if (value.length == 4) {
			result = fourBytesToInteger(value);
		} else {
			result = fourBytesToInteger(value);
		}
		return result;
	}

	/**
	 * 把一个byte转化位整形,通常为指令用
	 * 
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public static int oneByteToInteger(byte value) {
		return (int) value & 0xFF;
	}

	/**
	 * 把一个2位的数组转化位整形
	 * 
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public static int twoBytesToInteger(byte[] value) {
		// if (value.length < 2) {
		// throw new Exception("Byte array too short!");
		// }
		int temp0 = value[0] & 0xFF;
		int temp1 = value[1] & 0xFF;
		return ((temp0 << 8) + temp1);
	}

	/**
	 * 把一个3位的数组转化位整形
	 * 
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public static int threeBytesToInteger(byte[] value) {
		int temp0 = value[0] & 0xFF;
		int temp1 = value[1] & 0xFF;
		int temp2 = value[2] & 0xFF;
		return ((temp0 << 16) + (temp1 << 8) + temp2);
	}

	/**
	 * 把一个4位的数组转化位整形,通常为指令用
	 * 
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public static int fourBytesToInteger(byte[] value) {
		// if (value.length < 4) {
		// throw new Exception("Byte array too short!");
		// }
		int temp0 = value[0] & 0xFF;
		int temp1 = value[1] & 0xFF;
		int temp2 = value[2] & 0xFF;
		int temp3 = value[3] & 0xFF;
		return ((temp0 << 24) + (temp1 << 16) + (temp2 << 8) + temp3);
	}

	/**
	 * 把一个4位的数组转化位整形
	 * 
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public static long fourBytesToLong(byte[] value) throws Exception {
		// if (value.length < 4) {
		// throw new Exception("Byte array too short!");
		// }
		int temp0 = value[0] & 0xFF;
		int temp1 = value[1] & 0xFF;
		int temp2 = value[2] & 0xFF;
		int temp3 = value[3] & 0xFF;
		return (((long) temp0 << 24) + (temp1 << 16) + (temp2 << 8) + temp3);
	}

	/**
	 * 把一个数组转化长整形
	 * 
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public static long bytes2Long(byte[] value) {
		long result = 0;
		int len = value.length;
		int temp;
		for (int i = 0; i < len; i++) {
			temp = (len - 1 - i) * 8;
			if (temp == 0) {
				result += (value[i] & 0x0ff);
			} else {
				result += (value[i] & 0x0ff) << temp;
			}
		}
		return result;
	}
	public static long byteToLong(byte[] bytes){
		long result = ((long) (bytes[0] & 0xFF) << 56) |
				((long) (bytes[1] & 0xFF) << 48) |
				((long) (bytes[2] & 0xFF) << 40) |
				((long) (bytes[3] & 0xFF) << 32) |
				((long) (bytes[4] & 0xFF) << 24) |
				((long) (bytes[5] & 0xFF) << 16) |
				((long) (bytes[6] & 0xFF) << 8) |
				(bytes[7] & 0xFF);
		return result;
	}


	/**
	 * 把一个长整形改为byte数组
	 * 
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public static byte[] longToBytes(long value){
		return longToBytes(value, 8);
	}

	/**
	 * 把一个长整形改为byte数组
	 * 
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public static byte[] longToBytes(long value, int len) {
		byte[] result = new byte[len];
		int temp;
		for (int i = 0; i < len; i++) {
			temp = (len - 1 - i) * 8;
			if (temp == 0) {
				result[i] += (value & 0x0ff);
			} else {
				result[i] += (value >>> temp) & 0x0ff;
			}
		}
		return result;
	}

	/**
	 * 得到一个消息ID
	 * 
	 * @return
	 * @throws Exception
	 */
	public static byte[] generateTransactionID() throws Exception {
		byte[] id = new byte[16];
		System.arraycopy(integerTo2Bytes((int) (Math.random() * 65536)), 0, id, 0, 2);
		System.arraycopy(integerTo2Bytes((int) (Math.random() * 65536)), 0, id, 2, 2);
		System.arraycopy(integerTo2Bytes((int) (Math.random() * 65536)), 0, id, 4, 2);
		System.arraycopy(integerTo2Bytes((int) (Math.random() * 65536)), 0, id, 6, 2);
		System.arraycopy(integerTo2Bytes((int) (Math.random() * 65536)), 0, id, 8, 2);
		System.arraycopy(integerTo2Bytes((int) (Math.random() * 65536)), 0, id, 10, 2);
		System.arraycopy(integerTo2Bytes((int) (Math.random() * 65536)), 0, id, 12, 2);
		System.arraycopy(integerTo2Bytes((int) (Math.random() * 65536)), 0, id, 14, 2);
		return id;
	}
	
    public static int parseIntFromBytes(byte[] data, int startIndex, int length) {
        return parseIntFromBytes(data, startIndex, length, 0);
    }
	
	protected static int parseIntFromBytes(byte[] data, int startIndex, int length, int defaultVal) {
	        try {
	            // 字节数大于4,从起始索引开始向后处理4个字节,其余超出部分丢弃
	            final int len = length > 4 ? 4 : length;
	            byte[] tmp = new byte[len];
	            System.arraycopy(data, startIndex, tmp, 0, len);
	            return BitOperator.byteToInteger(tmp);
	        } catch (Exception e) {
	            log.error("解析整数出错:{}", e.getMessage());
	            throw new RuntimeException(e);
	        }
	    }

	/**
	 * 合并字节数组
	 * 
	 * @param first
	 * @param rest
	 * @return
	 */
	public static byte[] concatAll(byte[] first, byte[]... rest) {
		int totalLength = first.length;
		for (byte[] array : rest) {
			if (array != null) {
				totalLength += array.length;
			}
		}
		byte[] result = Arrays.copyOf(first, totalLength);
		int offset = first.length;
		for (byte[] array : rest) {
			if (array != null) {
				System.arraycopy(array, 0, result, offset, array.length);
				offset += array.length;
			}
		}
		return result;
	}

	/**
	 * 合并字节数组
	 * 
	 * @param rest
	 * @return
	 */
	public static byte[] concatAll(List<byte[]> rest) {
		int totalLength = 0;
		for (byte[] array : rest) {
			if (array != null) {
				totalLength += array.length;
			}
		}
		byte[] result = new byte[totalLength];
		int offset = 0;
		for (byte[] array : rest) {
			if (array != null) {
				System.arraycopy(array, 0, result, offset, array.length);
				offset += array.length;
			}
		}
		return result;
	}

	public static float byte2Float(byte[] bs) {
		return Float.intBitsToFloat(
				(((bs[3] & 0xFF) << 24) + ((bs[2] & 0xFF) << 16) + ((bs[1] & 0xFF) << 8) + (bs[0] & 0xFF)));
	}

	public static float byteBE2Float(byte[] bytes) {
		int l;
		l = bytes[0];
		l &= 0xff;
		l |= ((long) bytes[1] << 8);
		l &= 0xffff;
		l |= ((long) bytes[2] << 16);
		l &= 0xffffff;
		l |= ((long) bytes[3] << 24);
		return Float.intBitsToFloat(l);
	}
	
	/**
	 * @param start include 从0开始
	 * @param end include
	 */
	public static int getBitRange(byte[] bs, int start, int end) {
		return getBitRange(byteToInteger(bs), start, end);
	}

	public static int getBitRange(int number, int start, int end) {
		if (start < 0)
			throw new IndexOutOfBoundsException("min index is 0,but start = " + start);
		if (end >= Integer.SIZE)
			throw new IndexOutOfBoundsException("max index is " + (Integer.SIZE - 1) + ",but end = " + end);

		return (number << Integer.SIZE - (end + 1)) >>> Integer.SIZE - (end - start + 1);
	}

	/**
	 * long 版本的位区间提取（包含端点，位索引从0开始，0为最低位）
	 *
	 * @param number 要操作的 long 值
	 * @param start  起始位（inclusive, 0-based, LSB=0）
	 * @param end    结束位（inclusive）
	 * @return       提取出的位值（右对齐）
	 */
	public static long getBitRangeLong(long number, int start, int end) {
		if (start < 0)
			throw new IndexOutOfBoundsException("min index is 0,but start = " + start);
		if (end >= Long.SIZE)
			throw new IndexOutOfBoundsException("max index is " + (Long.SIZE - 1) + ",but end = " + end);

		return (number << (Long.SIZE - (end + 1))) >>> (Long.SIZE - (end - start + 1));
	}

	/**
	 * 从字节数组（大端）中提取位区间，适用于最多 8 字节的数据
	 *
	 * @param bs    源字节数组（按大端顺序）
	 * @param start 起始位（inclusive, 0-based, LSB=0）
	 * @param end   结束位（inclusive）
	 * @return      提取出的位值（右对齐）
	 */
	public static long getBitRangeLong(byte[] bs, int start, int end) {
		if (bs == null || bs.length == 0) return 0L;
		int len = Math.min(bs.length, 8);
		long val = 0L;
		for (int i = 0; i < len; i++) {
			val = (val << 8) | (bs[i] & 0xFFL);
		}
		return getBitRangeLong(val, start, end);
	}

	/**
	 * @param index 从0开始
	 */
	public static int getBitAt(byte[] bs, int index) {
		return getBitAt(byteToInteger(bs), index);
	}
	
	public static int getBitAt(int number, int index) {
		if (index < 0)
			throw new IndexOutOfBoundsException("min index is 0,but " + index);
		if (index >= Integer.SIZE)
			throw new IndexOutOfBoundsException("max index is " + (Integer.SIZE - 1) + ",but " + index);
		
		return ((1 << index) & number) >>> index;
	}

	public static int getBitAtBinaryString(byte[] bs, int index) {
		int totalBits = bs.length * 8;
		if (index < 0 || index >= totalBits) {
			throw new IndexOutOfBoundsException("Min index is 0, max index is " + (Integer.SIZE - 1) + ", but you want " + index);
		}
		int byteIndex = (totalBits - 1 - index) / 8;
		int bitIndex = (totalBits - 1 - index) % 8;

		return (bs[byteIndex] >> (8 - 1 - bitIndex)) & 1;
	}

	public static int getBitAtBinaryString(int number, int index) {
		String s = Integer.toBinaryString(number);
		return Integer.parseInt(s.charAt(index) + "");
	}

	/**
	 * @param start inclusive
	 * @param end inclusive
	 */
	public static int getChecksumXOR(byte[] bs, int start, int end) {
		byte cs = 0;
		for (int i = start; i <= end; i++) {
			cs ^= bs[i];
		}
		return cs & 0xff;
	}
	public static byte getChecksumXOR(ByteBuf byteBuf) {
		int length = byteBuf.readableBytes();
		byte[] arr = new byte[length];
		byteBuf.getBytes(0,arr);
		return (byte) getChecksumXOR(arr,0, length-1);
	}
	
	public static int getChecksumCRC16(byte[] bs, int start, int end) {
		int fcs = 0xffff;
		for (int i = start; i <= end; i++) {
			fcs = (fcs >> 8) ^ crctab16[(fcs ^ bs[i]) & 0xff];
		}
		//取反，截取地位2字节
		return ~fcs & 0xffff;
	}

	public static short getChecksumCRC16(ByteBuf byteBuf) {
		int length = byteBuf.readableBytes();
		byte[] arr = new byte[length];
		byteBuf.getBytes(0,arr);
		return (short) getChecksumCRC16(arr,0, length-1);
	}
	
	public static boolean byteMatch(byte[] data, int index, byte match) {
		boolean matchFlag = true;
		if(data[index]!=match) {
			matchFlag = false;
		}
		return matchFlag;
	}
	
	public static boolean byteMatch(byte[] data, int start, int end, byte[] match) {
		boolean matchFlag = true;
		int j =0;
		for(int i=start;i<=end;i++) {
			if(data[i]!=match[j]) {
				matchFlag = false;
				break;
			}
			j++;
		}
		return matchFlag;
	}
	
	public static int getCheckSumTotal(byte[] data, int start, int end) {
		int chk = 0;
		for (int i=start; i <= end; i++) {
			chk += data[i];
		}
		return chk & 0xFF;
	}
	
	public static int getCheckSumTotal(byte[] data) {
		int chk = 0;
		for (int i=0; i < data.length; i++) {
			chk += data[i];
		}
		return chk & 0xFF;
	}

	
    public static byte[] getByteRange(byte[] data, int startIndex, int len) {
        byte[] tmp = new byte[len];
         System.arraycopy(data, startIndex, tmp, 0, len);
         return tmp;
    }
    
    //CRC16,ITU的前身是CCITT
	private static int[] crctab16 = { 0X0000, 0X1189, 0X2312, 0X329B, 0X4624, 0X57AD, 0X6536, 0X74BF, 0X8C48, 0X9DC1,
			0XAF5A, 0XBED3, 0XCA6C, 0XDBE5, 0XE97E, 0XF8F7, 0X1081, 0X0108, 0X3393, 0X221A, 0X56A5, 0X472C, 0X75B7,
			0X643E, 0X9CC9, 0X8D40, 0XBFDB, 0XAE52, 0XDAED, 0XCB64, 0XF9FF, 0XE876, 0X2102, 0X308B, 0X0210, 0X1399,
			0X6726, 0X76AF, 0X4434, 0X55BD, 0XAD4A, 0XBCC3, 0X8E58, 0X9FD1, 0XEB6E, 0XFAE7, 0XC87C, 0XD9F5, 0X3183,
			0X200A, 0X1291, 0X0318, 0X77A7, 0X662E, 0X54B5, 0X453C, 0XBDCB, 0XAC42, 0X9ED9, 0X8F50, 0XFBEF, 0XEA66,
			0XD8FD, 0XC974, 0X4204, 0X538D, 0X6116, 0X709F, 0X0420, 0X15A9, 0X2732, 0X36BB, 0XCE4C, 0XDFC5, 0XED5E,
			0XFCD7, 0X8868, 0X99E1, 0XAB7A, 0XBAF3, 0X5285, 0X430C, 0X7197, 0X601E, 0X14A1, 0X0528, 0X37B3, 0X263A,
			0XDECD, 0XCF44, 0XFDDF, 0XEC56, 0X98E9, 0X8960, 0XBBFB, 0XAA72, 0X6306, 0X728F, 0X4014, 0X519D, 0X2522,
			0X34AB, 0X0630, 0X17B9, 0XEF4E, 0XFEC7, 0XCC5C, 0XDDD5, 0XA96A, 0XB8E3, 0X8A78, 0X9BF1, 0X7387, 0X620E,
			0X5095, 0X411C, 0X35A3, 0X242A, 0X16B1, 0X0738, 0XFFCF, 0XEE46, 0XDCDD, 0XCD54, 0XB9EB, 0XA862, 0X9AF9,
			0X8B70, 0X8408, 0X9581, 0XA71A, 0XB693, 0XC22C, 0XD3A5, 0XE13E, 0XF0B7, 0X0840, 0X19C9, 0X2B52, 0X3ADB,
			0X4E64, 0X5FED, 0X6D76, 0X7CFF, 0X9489, 0X8500, 0XB79B, 0XA612, 0XD2AD, 0XC324, 0XF1BF, 0XE036, 0X18C1,
			0X0948, 0X3BD3, 0X2A5A, 0X5EE5, 0X4F6C, 0X7DF7, 0X6C7E, 0XA50A, 0XB483, 0X8618, 0X9791, 0XE32E, 0XF2A7,
			0XC03C, 0XD1B5, 0X2942, 0X38CB, 0X0A50, 0X1BD9, 0X6F66, 0X7EEF, 0X4C74, 0X5DFD, 0XB58B, 0XA402, 0X9699,
			0X8710, 0XF3AF, 0XE226, 0XD0BD, 0XC134, 0X39C3, 0X284A, 0X1AD1, 0X0B58, 0X7FE7, 0X6E6E, 0X5CF5, 0X4D7C,
			0XC60C, 0XD785, 0XE51E, 0XF497, 0X8028, 0X91A1, 0XA33A, 0XB2B3, 0X4A44, 0X5BCD, 0X6956, 0X78DF, 0X0C60,
			0X1DE9, 0X2F72, 0X3EFB, 0XD68D, 0XC704, 0XF59F, 0XE416, 0X90A9, 0X8120, 0XB3BB, 0XA232, 0X5AC5, 0X4B4C,
			0X79D7, 0X685E, 0X1CE1, 0X0D68, 0X3FF3, 0X2E7A, 0XE70E, 0XF687, 0XC41C, 0XD595, 0XA12A, 0XB0A3, 0X8238,
			0X93B1, 0X6B46, 0X7ACF, 0X4854, 0X59DD, 0X2D62, 0X3CEB, 0X0E70, 0X1FF9, 0XF78F, 0XE606, 0XD49D, 0XC514,
			0XB1AB, 0XA022, 0X92B9, 0X8330, 0X7BC7, 0X6A4E, 0X58D5, 0X495C, 0X3DE3, 0X2C6A, 0X1EF1, 0X0F78};

	public static void main(String[] args) {
		System.out.println(HexStringUtils.toHexString(integerTo2Bytes(10916)));
		System.out.println(byteToInteger(HexStringUtils.hexString2Bytes("2AA4")));
	}

	/**
	 * 将字节数组转化为16进制，并获取16进制拼接的字符串
	 * @param tmp
	 * @return
	 */
	public static String bytesToHexString(byte[] tmp) {
		if (tmp == null) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		for(byte b : tmp) {
			// 将每个字节转换为两位的十六进制字符串，并追加到 StringBuilder 中
			sb.append(Character.forDigit((b >> 4) & 0xF, 16));
			sb.append(Character.forDigit(b & 0xF, 16));
		}
		return sb.toString();
	}
	
}
