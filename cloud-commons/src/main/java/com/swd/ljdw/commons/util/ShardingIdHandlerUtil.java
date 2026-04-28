package com.swd.ljdw.commons.util;

import cn.hutool.core.lang.UUID;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.IdUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * 分库分表以后，id处理
 *
 * @author icxx
 * @version 1.0
 * @since 2023 -10-08 16:56:50
 */
public class ShardingIdHandlerUtil {

    private static final String SEPARATOR = StrPool.DASHED;

    private static final String POUND = "#";

    private static final String pound = "-";

    /**
     * Gen user msg digest id string.
     *
     * @param fkId     归属id
     * @param fkIdType 归属类型
     * @param kind     the kind
     * @return the string
     */
    public static String genUserMsgDigestId(Long fkId, Integer fkIdType, Integer kind) {
        Long id = IdUtil.getSnowflakeNextId();
        return fkId + SEPARATOR + fkIdType + SEPARATOR + kind + SEPARATOR + id;
    }

    /**
     * Gen car alarm id string.
     *
     * @param userId     the user id
     * @param utcNowTime the utc now time
     * @param alarmType  the alarm type
     * @return the string
     */
    public static String genCarAlarmId(Long userId, String utcNowTime,Integer alarmType){
        return userId+ SEPARATOR + UUID.fastUUID().toString().substring(0,10);
    }

    public static String genVoiceId(String imei){
        return imei+pound+ UUID.fastUUID().toString().substring(0,10);
    }

    public static Map<String,Object> carAlarmIdShardingHandler(String alarmId){
        //分库分表以后，alarmId 修改成 userId#alarmTime#alarmType
        if(CharSequenceUtil.isEmpty(alarmId)){
            return null;
        }
        Map<String,Object> map = new HashMap<>(3);
        if(alarmId.contains(POUND)){
            String[] split = alarmId.split(POUND);
            map.put("userId",Long.valueOf(split[0]));
        }else{
            String[] split = alarmId.split(SEPARATOR);
            map.put("userId",Long.valueOf(split[0]));
        }
        map.put("alarmId",alarmId);
        return map;
    }

    public static Map<String,Object> userMsgDigestIdShardingHandler(String digestId){
        //分库分表以后，digestId 修改成 userId + "#" + createUTCTime
        if(CharSequenceUtil.isEmpty(digestId)){
            return null;
        }
        Map<String,Object> map = new HashMap<>(3);
        if(digestId.contains(POUND)){
            String[] split = digestId.split(POUND);
            map.put("userId",Long.valueOf(split[0]));
        }else{
            String[] split = digestId.split(SEPARATOR);
            map.put("userId",Long.valueOf(split[0]));
        }
        map.put("digestId",digestId);
        return map;
    }

    public static Map<String,Object> userMsgDetailIdShardingHandler(String detailId){
        //分库分表以后，digestId 修改成 userId + "#" + createUTCTime
        if(CharSequenceUtil.isEmpty(detailId)){
            return null;
        }
        Map<String,Object> map = new HashMap<>(3);
        if(detailId.contains(POUND)){
            String[] split = detailId.split(POUND);
            map.put("userId",Long.valueOf(split[0]));
        }else{
            String[] split = detailId.split(SEPARATOR);
            map.put("userId",Long.valueOf(split[0]));
        }
        map.put("detailId",detailId);
        return map;
    }


    public static Map<String,Object> voiceIdShardingHandler(String voiceId){
        //分库分表以后，digestId 修改成 userId + "#" + createUTCTime
//        if(CharSequenceUtil.isEmpty(voiceId)){
//            return null;
//        }
        String[] split = voiceId.split(SEPARATOR);
        Map<String,Object> map = new HashMap<>(3);
        map.put("imei",split[0]);
        map.put("voiceId",voiceId);
        return map;
    }




}
