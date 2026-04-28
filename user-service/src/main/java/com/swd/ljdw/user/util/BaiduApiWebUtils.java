package com.swd.ljdw.user.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.entity.pojo.Position;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.*;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Slf4j
@Component
public class BaiduApiWebUtils {
    public static String Host = "https://yingyan.baidu.com";
    //添加定位点
    public static String ADDPOINTS_URI = "/api/v3/track/addpoints";
    //查询轨迹里程
    public static String DISTANCE_URI = "/api/v3/track/getdistance";

    public static String MILEAGE_AK = "WUWWyZWD9SWCQb25hiTAGbfQMEIfAROk";

    public static String MILEAGE_SK = "OhrYbc39QxmtsoyfntGE8IVV1PbEaH5o";

    public static String SERVICE_ID = "238703";

    public static String MARK = "?";



    public static void main(String[] args) throws Exception {
//        Position prePositon =new Position();
//        prePositon.setImei("1234777");
//        prePositon.setPointDt("2023-11-08 03:11:32");
//        prePositon.setLon(98.899589);
//        prePositon.setLat(24.871453);
//        Position positon =new Position();
//        positon.setImei("1234777");
//        positon.setPointDt("2023-11-08 03:22:26");
//        positon.setLon(98.918818);
//        positon.setLat(24.964919);
////
////        caculateMileage(prePositon,positon);
//        List<Position> list = new ArrayList<>();
//        list.add(prePositon);
//        list.add(positon);
//        addPoints(list);
//        String imei = "1234567";
//        Long startTime = DateTimeUtil.StringToNumber("2023-12-26 14:38:43") / 1000 ;
//        Long endTime = DateTimeUtil.StringToNumber("2023-12-26 14:39:43") / 1000;
//
        System.out.println(getMileage("864239064067357", DateTimeUtil.StringToNumber("2023-11-08 03:11:32") /1000, DateTimeUtil.StringToNumber("2023-11-08 03:22:26") /1000));

    }


    public static Integer addPoints(List<Position> positionList) throws Exception {
        Map<String,String> params = new TreeMap<>();
        params.put("ak", MILEAGE_AK);
        params.put("service_id", SERVICE_ID);
        List<List<Position>> partition = Lists.partition(positionList, 90);
        for (List<Position> positions : partition) {
            List<Map<String,Object>> pointList = new ArrayList<>();
            for (Position position : positions) {
                Map<String,Object> prePositionMap = new HashMap<>();
                prePositionMap.put("entity_name",position.getImei());
                prePositionMap.put("coord_type_input","bd09ll");
                prePositionMap.put("loc_time", DateTimeUtil.StringToNumber(position.getPointDt()) / 1000);
                prePositionMap.put("longitude", position.getLon());
                prePositionMap.put("latitude",position.getLat());
                pointList.add(prePositionMap);
            }
            params.put("point_list", JSON.toJSONString(pointList));
            String result = requestPost(Host, ADDPOINTS_URI, params, MILEAGE_SK);
            if (result.contains("并发量")){
                String result1 = requestPost(Host, ADDPOINTS_URI, params, MILEAGE_SK);
                if (result1.contains("并发量")){
                    String result2 = requestPost(Host, ADDPOINTS_URI, params, MILEAGE_SK);
                    JSONObject jsonObject = JSONObject.parseObject(result2);
                    if (jsonObject.get("status") != null && jsonObject.get("status").equals(0)){
                        return (Integer) jsonObject.get("success_num");
                    }
                    return null;
                }
                JSONObject jsonObject = JSONObject.parseObject(result1);
                if (jsonObject.get("status") != null && jsonObject.get("status").equals(0)){
                    return (Integer) jsonObject.get("success_num");
                }
                return null;
            }
            JSONObject jsonObject = JSONObject.parseObject(result);
            if (jsonObject.get("status") != null && jsonObject.get("status").equals(0)){
                return (Integer) jsonObject.get("success_num");
            }
            return null;

        }

        return null;
    }


    public static String getMileage(String imei,Long startTime,Long endTime) throws Exception {
        Map params = new LinkedHashMap<String, String>();
        params.put("ak", MILEAGE_AK);
        params.put("service_id", SERVICE_ID);
        params.put("entity_name", imei);
        params.put("is_processed", "1");
        params.put("process_option", "need_denoise=0,need_vacuate=0,need_mapmatch=0,transport_mode=auto,radius_threshold=20,vacuate_precision=500");
        params.put("supplement_mode", "driving");
        params.put("start_time", startTime.toString());
        params.put("end_time", endTime.toString());

        params.put("sn", caculateSn(DISTANCE_URI,toQueryString(params) , MILEAGE_SK));
        String result = requestGetSN(Host, DISTANCE_URI + MARK, params);
        if (result.contains("并发量")){
            result = requestGetSN(Host, DISTANCE_URI + MARK, params);
            if (result.contains("并发量")){
                result = requestGetSN(Host, DISTANCE_URI + MARK, params);
                if (result.contains("并发量")){
                    return null;
                }
            }
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        if(jsonObject.get("status") != null && jsonObject.get("status").equals(0)) {
            return  jsonObject.get("distance").toString();
        }
        return null;
    }

    public static Integer caculateMileage(Position prePosition,Position position){
        try{
            List<Position> list = new ArrayList<>();
            list.add(prePosition);
            list.add(position);
            Integer successSum = addPoints(list);
            if (successSum == null || successSum < 2){
                return null;
            }
            Long startTime = DateTimeUtil.StringToNumber(prePosition.getPointDt()) / 1000;
            Long endTime = DateTimeUtil.StringToNumber(position.getPointDt()) / 1000;
            String o = getMileage(prePosition.getImei(), startTime, endTime);
            if (o.equals(0)){
                return 0;
            }
            Double d = Double.parseDouble(o);
            BigDecimal mileage = new BigDecimal(String.valueOf(d)).setScale(0, BigDecimal.ROUND_UP);
            int i = mileage.intValue();
            return i;
        }catch (Exception e){
            log.info("百度鹰眼里程计算发生错误：{}",e);
            return null;
        }
    }

    /** 发送POST请求 */
    // 计算sn跟参数对出现顺序有关，
    // get请求请使用LinkedHashMap保存<key,value>，该方法根据key的插入顺序排序；
    // post请使用TreeMap保存<key,value>，该方法会自动将key按照字母a-z顺序排序。
    public static String requestPost(String host, String uri, Map<String, String> param, String sk) throws Exception {
        String strUrl = host + uri;
        if (strUrl == null || strUrl.length() <= 0 || param == null || param.size() <= 0) {
            return null;
        }

        // 构造x-www-form-urlencoded格式的字符串
        StringBuffer queryString = new StringBuffer();
        for (Map.Entry<?, ?> pair : param.entrySet()) {
            queryString.append(pair.getKey() + "=");
            queryString.append(URLEncoder.encode((String) pair.getValue(), "UTF-8") + "&");
        }
        if (queryString.length() > 0) {
            queryString.deleteCharAt(queryString.length() - 1);
        }
        String paramString = queryString.toString();

        // 计算sn
        String sn= caculateSn(uri, paramString, sk);
        paramString += "&sn=" + sn;

        String result = "";
        try {
            URL url = new URL(strUrl);
            HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
            urlConnection.setRequestMethod("POST");
            //设置连接的超时值为3000毫秒，超时将抛出SocketTimeoutException异常
            urlConnection.setConnectTimeout(3000);
            //设置读取的超时值为3000毫秒，超时将抛出SocketTimeoutException异常
            urlConnection.setReadTimeout(3000);
            //将url连接用于输出，这样才能使用getOutputStream()。getOutputStream()返回的输出流用于传输数据
            urlConnection.setDoOutput(true);
            //设置Content-Type
            urlConnection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            //getOutputStream()返回的输出流，用于写入参数数据。
            OutputStream outputStream = urlConnection.getOutputStream();
            outputStream.write(paramString.getBytes());
            outputStream.flush();
            outputStream.close();
            //此时将调用接口方法。getInputStream()返回的输入流可以读取返回的数据。
            InputStreamReader isr = new InputStreamReader(urlConnection.getInputStream());
            BufferedReader reader = new BufferedReader(isr);
            StringBuffer buffer = new StringBuffer();
            String line;
            while ((line = reader.readLine()) != null) {
                buffer.append(line);
            }
            reader.close();
            isr.close();

            System.out.println("返回的内容: " + buffer.toString());
            return  buffer.toString();
        } catch (IOException e) {
            e.printStackTrace();

        }
        return null;
    }

    /**
     * 发送GET请求
     * @param strUrl
     * @param param
     * @throws Exception
     */
    public static String requestGetSN(String host, String strUrl, Map<String, String> param) throws Exception {
        if (strUrl == null || strUrl.length() <= 0 || param == null || param.size() <= 0) {
            return null;
        }
        StringBuffer queryString = new StringBuffer();
        queryString.append(host);
        queryString.append(strUrl);
        for (Map.Entry<?, ?> pair : param.entrySet()) {
            queryString.append(pair.getKey() + "=");
            queryString.append(URLEncoder.encode((String) pair.getValue(),
                    "UTF-8") + "&");
        }

        if (queryString.length() > 0) {
            queryString.deleteCharAt(queryString.length() - 1);
        }

        URL url = new URL(queryString.toString());
        System.out.println(queryString.toString());
        URLConnection httpConnection = (HttpURLConnection) url.openConnection();
        httpConnection.connect();

        InputStreamReader isr = new InputStreamReader(httpConnection.getInputStream());
        BufferedReader reader = new BufferedReader(isr);
        StringBuffer buffer = new StringBuffer();
        String line;
        while ((line = reader.readLine()) != null) {
            buffer.append(line);
        }
        reader.close();
        isr.close();
        System.out.println("SN: " + buffer.toString());
        return buffer.toString();
    }

    // 对Map内所有value作utf8编码，拼接返回结果
    public static String toQueryString(Map<?, ?> data)
            throws UnsupportedEncodingException {
        StringBuffer queryString = new StringBuffer();
        for (Map.Entry<?, ?> pair : data.entrySet()) {
            queryString.append(pair.getKey() + "=");
            queryString.append(URLEncoder.encode((String) pair.getValue(),
                    "UTF-8") + "&");
        }
        if (queryString.length() > 0) {
            queryString.deleteCharAt(queryString.length() - 1);
        }
        return queryString.toString();
    }

    private static String caculateSn(String URI, String param, String SK)
            throws UnsupportedEncodingException, NoSuchAlgorithmException {
        // 对paramsStr前面拼接上uri，后面直接拼接sk
        String wholeStr = new String(URI + "?" + param + SK);
        // 对上面wholeStr再作utf8编码
        String tempStr = URLEncoder.encode(wholeStr, "UTF-8");
        // 调用下面的MD5方法得到最后的sn签名
        String sn = MD5(tempStr);
        return sn;
    }

    // 来自stackoverflow的MD5计算方法，调用了MessageDigest库函数，并把byte数组结果转换成16进制
    public static String MD5(String md5) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] array = md.digest(md5.getBytes());
            StringBuffer sb = new StringBuffer();
            for (int i = 0; i < array.length; ++i) {
                sb.append(Integer.toHexString((array[i] & 0xFF) | 0x100).substring(1, 3));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
        }
        return null;
    }

    public static Integer caculateTime(List<Position> positionList){
        if (positionList == null || positionList.size() == 0){
            return null;
        }
        if (positionList.size() <= 15){
            return caculateMap(positionList);

        }else {
            List<Position> positionList1 = positionList.subList(0, 15);
            return caculateMap(positionList1);
        }
    }

    public static Integer caculateMap(List<Position> positionList){
        List<Position> temp = new ArrayList<>();
        Map<Integer,Integer> map = new HashMap();
        for (Position position : positionList) {
            if (temp.size() == 0){
                temp.add(position);
                continue;
            }
            Long i = DateTimeUtil.StringToNumber(position.getPointDt()) / 1000 - DateTimeUtil.StringToNumber(temp.get(temp.size() - 1).getPointDt()) / 1000;
            Integer integer = Integer.valueOf(i.toString());
            if (map.get(integer) != null){
                //+1
                map.put(integer,map.get(integer) + 1);
            }else {
                //出现第一次
                map.put(integer,1);
            }
            temp.add(position);
        }

        Integer i = null;
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            if (i == null){
                i = entry.getValue();
            }
            if (entry.getValue() > i ){
                i = entry.getValue();
            }
        }
        Integer time = null;
        if (i == null || i <= 1){
            //大家都一样
            for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
                if (time == null){
                    time = entry.getKey();
                }
                if (entry.getKey() < time ){
                    time = entry.getKey();
                }
            }
            //取最小的时间
            return time;
        }
        Integer j = null;
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            if (entry.getValue().equals(i)){
                //如果次数一样的  取最小值的时间为时间间隔
                if (j == null){
                    j = entry.getKey();
                }else {
                    if (j > entry.getKey()){
                        j = entry.getKey();
                    }
                }
            }
        }
        if (j != null){
            return  j;
        }
        return null;
    }
}
