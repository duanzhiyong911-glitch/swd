package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.service.MapService;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.constant.SysConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Slf4j
@Service
public class MapServiceImpl implements MapService {

    @Value("${alarm.gpscache.url}")
    private String gpsCacheUrl;

    @Value("${spring.profiles.active}")
    private String profile;

    private String baiduKey="8QbITGGmBSGZdMpklHsmV2GWjIRo8gdT";

    @Override
    public String getAddress(Double lon, Double lat) {
        String result=null;
        if(lon == null || lat == null){
            return "位置描述失败";
        }
        String requestUrl = getRequestUrl(lon,lat);
        String s = HttpUtil.get(requestUrl,3000);
        JSONObject jsonObject = JSONObject.parseObject(s);
        int code = jsonObject.getIntValue("code");
        if(code == 200){
            JSONObject data = jsonObject.getJSONObject("data");
            result = data.getString("address");
        }

        if(CharSequenceUtil.isBlank(result)){
            if(SysConstant.PROFILE_TEST.equals(profile) || SysConstant.PROFILE_INTERNAL.equals(profile)){
                result=	getAddressByBaidu(lon,lat);
            }else{
                result = getAddressByOSM(lat,lon);
            }
        }
        if(CharSequenceUtil.isBlank(result)){
            result ="位置描述失败";
        }
        return result;
    }

    private String getRequestUrl(Double lon, Double lat){
        String paramLon = fillZero(lon);
        String paramLat = fillZero(lat);
        return  CharSequenceUtil.format(gpsCacheUrl,paramLon,paramLat) ;
    }

    private String fillZero(double d){
        String paramLon = String.valueOf(d);
        String[] split = paramLon.split("\\.");
        int zeroNum = 6-split[1].length();
        if(zeroNum>0){
            for(int i=0;i<zeroNum;i++){
                paramLon=paramLon+"0";
            }
        }
        return paramLon;
    }

    /**
     * 通过百度api 查询
     *
     * @param lon 经度
     * @param lat 维度
     * @return 地址
     */
    private String getAddressByBaidu(double lon,double lat){
        String coordTypeStr = "wgs84ll";
        String urlTmp = "https://api.map.baidu.com/reverse_geocoding/v3/?ak={}&extensions_poi=1&output=json&coordtype={}&location={},{}";
        String url = CharSequenceUtil.format(urlTmp, baiduKey, coordTypeStr,lat, lon);
        String s = HttpUtil.get(url, 5000);
        JSONObject jsonObject = JSON.parseObject(s);
        int status = jsonObject.getIntValue("status");
        if (0 == status) {
            JSONObject result = jsonObject.getJSONObject("result");
            String formattedAddress = result.getString("formatted_address");
            String sematicDescription = result.getString("sematic_description");
            return formattedAddress + sematicDescription;
        } else {
            return null;
        }
    }

    private String getAddressByOSM(Double lat, Double lon){
        String url = String.format("%s?format=geocodejson&lat=%s&lon=%s", PlatformConstant.osmTakeAddressURL, lat, lon);
        String result = HttpUtil.get(url);
        try{
            JSONObject jsonObject = JSON.parseObject(result);
            String label = jsonObject.getJSONArray("features").getJSONObject(0).getJSONObject("properties").getJSONObject("geocoding").getString("label");
            List<String> addr = Arrays.asList(label.split(","));
            Collections.reverse(addr);
            return addr.stream().map(String::trim).collect(Collectors.joining());
        }catch (Exception e){
            log.error("请求osm接口失败！");
        }
        return "";
    }
}
