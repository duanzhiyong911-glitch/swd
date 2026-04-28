package com.swd.ljdw.device.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.location.RemoteMapService;
import com.swd.ljdw.base.core.service.address.AddressParser;
import com.swd.ljdw.base.core.service.address.AddressParserHandler;
import com.swd.ljdw.commons.constant.AddrParsePlatformConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.constant.SysConstant;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.service.MapService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MapServiceImpl implements MapService {

    private final RemoteMapService remoteMapService;
    @Value("${gpscache.url}")
    private String gpsCacheUrl;

    @Value("${spring.profiles.active}")
    private String profile;

    private String baiduKey="8QbITGGmBSGZdMpklHsmV2GWjIRo8gdT";

    @Value("${geokey.tencentKey}")
    private String tencentKey;

    public MapServiceImpl(RemoteMapService remoteMapService) {
        this.remoteMapService = remoteMapService;
    }

    @Override
    public String getAddress(Double lon, Double lat, String lang, Boolean customUser) {
        //先获取geoKey，避免重复获取
        String geoKey = tencentKey;
        String address = null;
        try {
            // 定制用户才需要解析具体地址信息,都是国内用户
            if(customUser){
                /**1.优先去自有的地址解析服务拿地址*/
                address = this.getAddress(lon, lat);
                if (address!=null&&!address.equals("位置描述失败")) {
                    return address;
                }
                /**2.使用腾讯接口获取地址*/
                address = getAddressByTencent(lat, lon, geoKey);
                if(CharSequenceUtil.isNotBlank(address)){
                    return address;
                }
                /**3.请求OSM接口*/
                address = getAddressByOSM(lat, lon);
                if(CharSequenceUtil.isNotBlank(address)){
                    return address;
                }
            }
            /**4。手动拼接*/
            address = getAddressByManualSpell(lat, lon, lang);
        } catch (Exception e) {
            log.error("getAddress error,lat:{}, lon:{}, lang:{}, customUser:{}", lat, lon, lang, customUser, e);
        }
        return address;
    }

    @Override
    public String getAddressForApi(Double lon, Double lat) {
        JsonResult<String> result = remoteMapService.getAddressForApi(lon, lat);
        return Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElse("");
    }

    public String getAddressByManualSpell(Double lat, Double lon, String lang){
        String location= PlatformConstant.foreignURL+lat+","+lon;
        if(lang.contains("CN")){ //国内
            //国内
            location = PlatformConstant.interiorURL+PlatformConstant.latStr+lat+"&"+PlatformConstant.lngStr+lon;
        }
        return location;
    }

    /**
     * 根据腾讯接口获取详细地址
     */
    public String getAddressByTencent(Double lat, Double lon, String geoKey){
        String address = "";
        if(CharSequenceUtil.isNotEmpty(geoKey)){
            //该接口的最大qps为5，在单线程下调用有效
            long intervalTime = 200;
            String url = String.format("%s?location=%s,%s&key=%s&output=json",PlatformConstant.tencentTakeAddressURL, lat, lon, geoKey);
            long start = System.currentTimeMillis();
            String result = HttpUtil.get(url);
            long speedTime = System.currentTimeMillis() - start;
            if(speedTime < intervalTime){
                try {
                    Thread.sleep(intervalTime - speedTime);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            if(CharSequenceUtil.isNotBlank(result)){
                JSONObject jsonObject = JSON.parseObject(result);
                address = jsonObject.getJSONObject("result") == null ? "" : jsonObject.getJSONObject("result").getString("address");
            }
        }
        return address;
    }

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
            if(SysConstant.PROFILE_TEST.equals(profile) || SysConstant.PROFILE_INTERNAL.equals(profile) || SysConstant.PROFILE_PRE.equals(profile)){
                AddressParser addressParser = AddressParserHandler.getAddressParser(AddrParsePlatformConstant.MAP_BAIDU);
                result = addressParser.getAddressByPlatform(lon, lat, baiduKey);
            }else{
                result = this.getAddressByOSM(lat,lon);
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

    public String getAddressByOSM(Double lat, Double lon){
        String url = String.format("%s?format=geocodejson&lat=%s&lon=%s", PlatformConstant.osmTakeAddressURL, lat, lon);
        try{
            String result = HttpUtil.get(url, 3000);
            JSONObject jsonObject = JSON.parseObject(result);
            String label = jsonObject.getJSONArray("features").getJSONObject(0).getJSONObject("properties").getJSONObject("geocoding").getString("label");
            List<String> addr = Arrays.asList(label.split(","));
            Collections.reverse(addr);
            return addr.stream().map(v -> v.trim()).collect(Collectors.joining());
        }catch (Exception e){
            log.error("请求osm接口失败！lat:{}, lon:{}", lat, lon, e);
        }
        return "";
    }
}
