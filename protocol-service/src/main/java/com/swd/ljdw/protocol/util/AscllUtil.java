/**
 * 
 */
package com.swd.ljdw.protocol.util;

/**
 *  @author gsb
 *
 * @date 2020年4月22日  
 */
public class AscllUtil {
	
	
	/* 字符串转byte数组 */
	public static byte[] ToAscllByte(String s) {

		 byte[] bytes = new byte[s.length()];
		if (s.length() ==0) {
			 return null;
		}
		char[] cs = s.toCharArray();
        for (int i = 0; i < cs.length; i++) {
        	int num = cs[i];
			bytes[i] = BitOperator.integerTo1Byte(num);
		}
		return bytes;
	}

	/* 获取字符串字节数 */
	public static int getLength(String s) {
	 int length = 0;
       for (int i = 0; i < s.length(); i++) {
		   int ascii = Character.codePointAt(s, i);
		  if (ascii >= 0 && ascii <= 255) {
		          length++;
		   } else {
		      length += 2;
		         }
		   }
		 return length;
	 }
	
	public static byte[] toByte(String[] str) {
		 byte[] bytes = new byte[str.length];
		 for (int i = 0; i < str.length; i++) {
			bytes[i] = Byte.parseByte(str[i]);
		}
		 return bytes;
	}
	
	
	public static void main(String[] args) {
		byte num = BitOperator.integerTo1Byte(89);
	  System.out.println(num);
	  byte[] data = ToAscllByte("12");
	  System.out.println(data[1]);
	
	}
	


}
