package com.swd.ljdw.protocol.protoHC11.common;

import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.ImeiHead;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.LbsInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.WifiInfo;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11PositionMsg;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.HexStringUtils;
import com.swd.ljdw.protocol.util.PositionUtil;
import io.netty.util.CharsetUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.io.ByteArrayOutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
public class PacketUtil {
    /**
     * 终端设备id转为imei号
     *
     * @param deviceId 终端手机号
     * @return imei号
     */
    public static String deviceIdToImei(String deviceId) {
        return ImeiHead.HC11 + deviceId;
    }


    /**
     * 将消息体转换成字符串且按分隔符切割
     *
     * @param msgBodyBytes
     * @return
     */
    public static String[] getStrMsgBodyArr(byte[] msgBodyBytes) {
        return getStrMsgBodyArr(msgBodyBytes,",");
    }

    /**
     * 将消息体转换成字符串且按分隔符切割
     *
     * @param msgBodyBytes
     * @return
     */
    public static String[] getStrMsgBodyArr(byte[] msgBodyBytes,String decollator) {
        String msgBody = new String(msgBodyBytes, CharsetUtil.US_ASCII);
        String[] msgBodyArr = msgBody.split(",");
        return msgBodyArr;
    }

    public static String Int2FourHexStr(Integer len) {
        String hexString = Integer.toHexString(len);
        return String.format("%4s", hexString).replace(' ', '0');
    }

    public static String imeiToDeviceId(String imei) {
        return imei.replaceFirst("^0+", "");
    }

    public static byte[] transcode(byte[] bytes) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        for (byte b : bytes) {
            if (b == 0x7D) {
                outputStream.write(0x7D);
                outputStream.write(0x01);
            } else if (b == 0x5B) {
                outputStream.write(0x7D);
                outputStream.write(0x02);
            } else if (b == 0x5D) {
                outputStream.write(0x7D);
                outputStream.write(0x03);
            } else if (b == 0x2C) {
                outputStream.write(0x7D);
                outputStream.write(0x04);
            } else if (b == 0x2A) {
                outputStream.write(0x7D);
                outputStream.write(0x05);
            } else {
                outputStream.write(b);
            }
        }
        return outputStream.toByteArray();
    }

    /**
     * 解码位置信息
     *
     * @param imei
     * @param msgBodyArr
     * @return
     */
    public static Hc11PositionMsg positionMsgDecode(String imei, String[] msgBodyArr) {
        Hc11PositionMsg positionMsg = Hc11PositionMsg.builder()
                .imei(imei)
                .date(msgBodyArr[1])
                .time(msgBodyArr[2])
                .pointed(msgBodyArr[3].equals("A"))
                .lat(Double.valueOf(msgBodyArr[4]))
                .latIdentifying(msgBodyArr[5])
                .lon(Double.valueOf(msgBodyArr[6]))
                .lonIdentifying(msgBodyArr[7])
                .speed(msgBodyArr[8])
                .dir(Integer.valueOf(msgBodyArr[9]))
                .altitude(Integer.valueOf(msgBodyArr[10]))
                .gpsCnt(Integer.valueOf(msgBodyArr[11]))
                .gsmLevel(Integer.valueOf(msgBodyArr[12]))
                .power(Integer.valueOf(msgBodyArr[13]))
                .stepCount(msgBodyArr[14])
                .rollCount(msgBodyArr[15]).build();

        positionMsg.setStatus(msgBodyArr[16]);
        String terminalState = msgBodyArr[16];
        // 终端状态解码
        terminalStateDecode(terminalState, positionMsg);

        Map<String, String> exDataMap = positionMsg.getExDataMap();
        if (CollectionUtils.isEmpty(exDataMap)) {
            exDataMap = new HashMap<>();
            exDataMap.put(LocationEumDef.Ext_Power_Percent, positionMsg.getPower() + "");
            exDataMap.put(LocationEumDef.STEP_NUMBER, positionMsg.getStepCount());
            positionMsg.setExDataMap(exDataMap);
        }
        positionMsg.setPointType(LocationEumDef.POINT_TYPE_GPS);

        // Lbs基站解码
        int lbsEndIndex = LbsDecodeAndRespEndIndex(msgBodyArr, positionMsg);
        // wifi解码
        wifiDecode(msgBodyArr, positionMsg, lbsEndIndex);
        return positionMsg;
    }

    /**
     * 解码wifi信息
     *
     * @param msgBodyArr
     * @param positionMsg
     * @param lbsEndIndex
     */
    private static void wifiDecode(String[] msgBodyArr, Hc11PositionMsg positionMsg, int lbsEndIndex) {
        int wifiCountIndex = lbsEndIndex + 1;
        Integer wifiCount = Integer.valueOf(msgBodyArr[wifiCountIndex]);
        if (wifiCount > 0) {
            wifiCountIndex = wifiCountIndex + 1;
            List<WifiInfo> wifiInfoList = new LinkedList<>();
            for (int i = 0; i < wifiCount; i++) {
                WifiInfo wifiInfo = new WifiInfo();
                wifiInfo.setMac(msgBodyArr[wifiCountIndex + i * 3 + 1]);
                wifiInfo.setOrgMac(HexStringUtils.hexString2Bytes(msgBodyArr[wifiCountIndex + i * 3 + 1].replace(":", "")));
                wifiInfo.setSignal(Integer.valueOf(msgBodyArr[wifiCountIndex + i * 3 + 2]));
                wifiInfoList.add(wifiInfo);
            }
            positionMsg.setPointType(LocationEumDef.POINT_TYPE_WIFI);
            positionMsg.setWifiInfoList(wifiInfoList);
        }
    }

    /**
     * 解码终端状态
     *
     * @param terminalState
     * @param positionMsg
     */
    private static void terminalStateDecode(String terminalState, Hc11PositionMsg positionMsg) {

        char sosAlarm = terminalState.charAt(3);
        if (CollectionUtils.isEmpty(positionMsg.getAlarmSet())) {
            positionMsg.setAlarmSet(new HashSet<Integer>());
        }
        if (sosAlarm == '1') {
            positionMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SOS);
        }
        char tearDownAlarm = terminalState.charAt(2);
        if (tearDownAlarm == '1') {
            positionMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
        }
        char shakeAlarm = terminalState.charAt(6);
        if (shakeAlarm == '1') {
            positionMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
        }
    }

    /**
     * LBS解码
     *
     * @param msgBodyArr
     * @param positionMsg
     * @return
     */
    private static int LbsDecodeAndRespEndIndex(String[] msgBodyArr, Hc11PositionMsg positionMsg) {
        positionMsg.setLbsCount(Integer.valueOf(msgBodyArr[17]));
        int lbsEndIndex = 17;
        if (positionMsg.getLbsCount() > 0) {
            List<LbsInfo> lbsList = new ArrayList<>();
            for (int i = 0; i < positionMsg.getLbsCount(); i++) {
                LbsInfo lbsInfo = new LbsInfo();
                lbsInfo.setMcc(Integer.valueOf(msgBodyArr[19]));
                lbsInfo.setMnc(Integer.valueOf(msgBodyArr[20]));
                int lbsStartIndex = 21;
                lbsInfo.setLac(Integer.valueOf(msgBodyArr[lbsStartIndex + i * 3]));
                lbsInfo.setCellId(Integer.valueOf(msgBodyArr[lbsStartIndex + i * 3 + 1]));
                lbsInfo.setSignal(Integer.valueOf(msgBodyArr[lbsStartIndex + i * 3 + 2]));
                lbsList.add(lbsInfo);
                lbsEndIndex = lbsStartIndex + i * 3 + 2;
            }
            if (!CollectionUtils.isEmpty(lbsList)) {
                lbsList.stream().sorted(Comparator.comparing(LbsInfo::getSignal));
                positionMsg.setPointType(LocationEumDef.POINT_TYPE_CELL);
                positionMsg.setLbsInfo(lbsList.get(0));
            }
        }
        return lbsEndIndex;
    }


    /**
     * Hc11PositionMsg 转 Position
     *
     * @param msg
     * @return
     */
    public static Position getPosition(Hc11PositionMsg msg) {
        Position position = new Position();
        Long dateTime = timeConvert(msg.getDate(), msg.getTime());
        position.setImei(msg.getImei());
        position.setLongTime(dateTime);
        position.setPointDt(DateTimeUtil.getUTCTime(dateTime));
        position.setLon(msg.getLon());
        position.setLat(msg.getLat());
        position.setDir(msg.getDir());
        position.setPointType(msg.getPointType());
        if (!CollectionUtils.isEmpty(msg.getStatusSet())) {
            position.setStatus(PositionUtil.statusSet2String(msg.getStatusSet()));
        }
        if (!CollectionUtils.isEmpty(msg.getAlarmSet())) {
            position.setAlarmSet(msg.getAlarmSet());
        }
        if (!CollectionUtils.isEmpty(msg.getExDataMap())) {
            position.setExDataMap(msg.getExDataMap());
        }
        position.setSpeed(Integer.valueOf(msg.getSpeed()));
        position.setAltitude(msg.getAltitude());
        position.setIsPointed(msg.getPointed());
        position.setLbsInfo(msg.getLbsInfo());
        position.setWifiInfoList(msg.getWifiInfoList());
        return position;
    }

    /**
     * 时间处理
     *
     * @param date
     * @param time
     * @return
     */
    private static Long timeConvert(String date, String time) {
        // 定义日期和时间的格式
        SimpleDateFormat dateFormat = new SimpleDateFormat("ddMMyyHHmmss");
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            // 将字符串解析为Date对象
            Date dateTime = dateFormat.parse(date + time);
            // 获取时间戳
            return dateTime.getTime();
        } catch (ParseException e) {
            log.error("时间转换失败！");
        }
        return null;
    }


    /**
     * 将字节转换为十六进制字符串
     * @param value
     * @return
     */
    public static String byteToHex(byte value) {
        // 将字节转换为无符号整数
        int intValue = value & 0xFF;
        // 将整数格式化为两位的十六进制字符串
        return String.format("%02X", intValue);
    }

    // 将字节数组转换为带有前缀的十六进制字符串
    public static String byteArrayToHexStr(byte[] byteArray) {
        StringBuilder hexString = new StringBuilder("0x");
        for (byte b : byteArray) {
            hexString.append(byteToHex(b));
        }
        return hexString.toString();
    }


}
