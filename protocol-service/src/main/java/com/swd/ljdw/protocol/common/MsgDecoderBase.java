package com.swd.ljdw.protocol.common;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.util.BCD8421Operater;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.Charset;

@Slf4j
public class MsgDecoderBase {
	
    protected byte[] getByteRange(byte[] data, int startIndex, int len) {
        byte[] tmp = new byte[len];
         System.arraycopy(data, startIndex, tmp, 0, len);
         return tmp;
    }
    protected String parseGT06DateString(byte[] data,int startIndex) {
    	byte[] tmp = new byte[6];
    	System.arraycopy(data, startIndex, tmp, 0, 6);
    	String dateString = tmp[0]+2000+"-"+tmp[1]+"-"+tmp[2]+" "+tmp[3]+":"+tmp[4]+":"+tmp[5];  
    	return dateString;
    }
    
    protected String parseS288DateString(byte[] data,int startIndex) {
    	byte[] tmp = new byte[6];
    	System.arraycopy(data, startIndex, tmp, 0, 6);
    	String[] hexStrings = HexStringUtils.splitHexString(tmp).split("-");   	
    	String dateString = Integer.parseInt(hexStrings[0])+2000+"-"+hexStrings[1]+"-"+hexStrings[2]+" "+hexStrings[3]+":"+hexStrings[4]+":"+hexStrings[5];  
    	return dateString;
    }
    
    protected String parseBcdStringFromBytes(byte[] data, int startIndex, int lenth) {
        return parseBcdStringFromBytes(data, startIndex, lenth, null);
    }

    protected int parseIntFromBytes(byte[] data, int startIndex, int length) {
        return parseIntFromBytes(data, startIndex, length, 0);
    }

    protected String parseUTF8StringFromBytes(byte[] data, int startIndex, int lenth) {
        return parseStringFromBytes(data, startIndex, lenth, null, PacketShare.STRING_UTF8);
    }
    public String parseASCLLStringFromBytes(byte[] data, int startIndex, int lenth) {
        return parseStringFromBytes(data, startIndex, lenth, null, PacketShare.STRING_ASCII);
    }
    protected String parseUnicodeStringFromBytes(byte[] data,int startIndex,int lenth) {
        return parseStringFromBytes(data, startIndex, lenth, null, PacketShare.STRING_UNICODE);
    }
    protected String parseGB2312StringFromBytes(byte[] data,int startIndex,int lenth) {
        return parseStringFromBytes(data, startIndex, lenth, null, PacketShare.STRING_GB2312);
    }
//    protected String parseUTF16StringFromBytes(byte[] data, int startIndex, int lenth) {
//        return parseStringFromBytes(data, startIndex, lenth, null, PacketShare.STRING_UTF16BE);
//    }
    
    protected String parseStringFromBytes(byte[] data, int startIndex, int lenth) {
        return parseStringFromBytes(data, startIndex, lenth, null, PacketShare.STRING_GBK);
    }
    
    protected int parseIntFromBytes(byte[] data, int startIndex, int length, int defaultVal) {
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
    
    public String parseStringFromBytes(byte[] data, int startIndex, int lenth, String defaultVal, Charset charset) {
        try {
            byte[] tmp = new byte[lenth];
            System.arraycopy(data, startIndex, tmp, 0, lenth);
            return new String(tmp, charset);
        } catch (Exception e) {
            log.error("解析字符串出错:{}", e.getMessage());
            e.printStackTrace();
            return defaultVal;
        }
    }

  
    protected String parseBcdStringFromBytes(byte[] data, int startIndex, int lenth, String defaultVal) {
        try {
            byte[] tmp = new byte[lenth];
            System.arraycopy(data, startIndex, tmp, 0, lenth);
            return BCD8421Operater.bcdString(tmp);
        } catch (Exception e) {
            log.error("解析BCD(8421码)出错:{}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * 解析时间 (6字节: 年-月-日-时-分-秒)
     */
    protected static String parseTimeFromBytes(byte[] data, int startIndex) {
        int year = data[startIndex] & 0xFF;
        int month = data[startIndex + 1] & 0xFF;
        int day = data[startIndex + 2] & 0xFF;
        int hour = data[startIndex + 3] & 0xFF;
        int minute = data[startIndex + 4] & 0xFF;
        int second = data[startIndex + 5] & 0xFF;
        return String.format("%02d-%02d-%02d %02d:%02d:%02d", year + 2000, month, day, hour, minute, second);
    }
       
}
