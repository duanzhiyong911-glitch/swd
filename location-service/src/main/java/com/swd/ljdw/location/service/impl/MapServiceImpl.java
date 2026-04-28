package com.swd.ljdw.location.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.feign.user.RemoteGeoKeyService;
import com.swd.ljdw.api.pojo.user.userdto.GeoKeyDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.service.address.AddressParser;
import com.swd.ljdw.base.core.service.address.AddressParserHandler;
import com.swd.ljdw.commons.constant.AddrParsePlatformConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.constant.SysConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.constant.address.AddressParseEnum;
import com.swd.ljdw.location.service.address.AddressParserFactory;
import com.swd.ljdw.location.entity.address.AddressPosition;
import com.swd.ljdw.location.entity.dto.position.CacheGpsSitVO;
import com.swd.ljdw.location.entity.vo.AddressVO;
import com.swd.ljdw.location.service.MapService;
import com.swd.ljdw.location.service.PositionService;
import com.swd.ljdw.location.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class MapServiceImpl implements MapService {

    @Value("${gpscache.url}")
    private String gpsCacheUrl;

    @Value("${gpscache.save}")
    private String gpsCacheSaveUrl;

    @Value("${gpscache.batch-url}")
    private String gpsCacheBatchUrl;

    @Value("${spring.profiles.active}")
    private String profile;

    @Autowired
    RemoteGeoKeyService remoteGeoKeyService;
    private String baiduKey="8QbITGGmBSGZdMpklHsmV2GWjIRo8gdT";

    @Autowired
    private PositionService positionService;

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

        if (code == 404){
            throw new BaseException(ErrorTranslateCode.MAP_DATA_NOT_EXIT);
        }

        if(CharSequenceUtil.isBlank(result)){
            if(SysConstant.PROFILE_TEST.equals(profile) || SysConstant.PROFILE_INTERNAL.equals(profile) || SysConstant.PROFILE_PRE.equals(profile)){
                AddressParser addressParser = AddressParserHandler.getAddressParser(AddrParsePlatformConstant.MAP_BAIDU);
                result = addressParser.getAddressByPlatform(lon, lat, baiduKey);
            }else{
                result = positionService.getAddressByOSM(lat,lon);
            }
        }
        if(CharSequenceUtil.isBlank(result)){
            result ="位置描述失败";
        }
        return result;
    }

    @Override
    public Object save(Double lon, Double lat, String address, String mapType) {
        CacheGpsSitVO cacheGpsSitVO = new CacheGpsSitVO();
        cacheGpsSitVO.setLon(String.valueOf(lon));
        cacheGpsSitVO.setLat(String.valueOf(lat));
        cacheGpsSitVO.setAddress(address);
        cacheGpsSitVO.setMapType(mapType);
        String jsonString = JSONObject.toJSONString(cacheGpsSitVO);
        String respJson = HttpUtil.post(gpsCacheSaveUrl, jsonString, 3000);
        return JSON.parseObject(respJson, JSONObject.class);
    }

    /**
     * 批量解析地址,自动过滤掉lat或lon为空的
     *
     * @param addressVOList
     * @param entId
     * @param lang
     * @return
     */
    @Override
    public Map<String, String> parseAddressBatch(List<AddressVO> addressVOList, Long entId, String lang) {
        if (addressVOList == null) {
            return Collections.emptyMap();
        }

        // 这里开始过滤异常经纬度值，后面无需再过滤
        addressVOList.removeIf(addressVO -> addressVO.getLat() == null || addressVO.getLon() == null);

        Map<String, String> originAddressMap = new HashMap<>();
        addressVOList.forEach(addressVO -> originAddressMap.put(addressVO.getLon() + "," + addressVO.getLat(), ""));

        Map<String, String> addressMap = new HashMap<>();

        // 远程调用得到的地址Map，可能已经被过滤掉一部分
        Map<String, String> addressCacheMap = getAddressCacheBatch(addressVOList);

        for (Map.Entry<String, String> originEntry : originAddressMap.entrySet()) {
            String key = originEntry.getKey();
            String[] keySplit = key.split(",");
            String lon = keySplit[0];
            String lat = keySplit[1];

            String address = addressCacheMap.get(key);

            if (StrUtil.isBlank(address)) {
                if (SysConstant.PROFILE_ABROAD.equals(profile)) {
                    // 获取geoKey并递减库存
                    GeoKeyDto customGeoKey = getGeoKeyPriority(entId);
                    if (Objects.nonNull(customGeoKey)) {
                        AddressParser addressParser = AddressParserHandler.getAddressParser(customGeoKey.getAddressParsePlatform());
                        address = addressParser.getAddressByPlatform(Double.parseDouble(lon), Double.parseDouble(lat), customGeoKey.getGeoKey());
                    }
                } else if (SysConstant.PROFILE_INTERNAL.equals(profile) || SysConstant.PROFILE_TEST.equals(profile)) {
                    AddressParser addressParser = AddressParserHandler.getAddressParser(AddrParsePlatformConstant.MAP_BAIDU);
                    address = addressParser.getAddressByPlatform(Double.parseDouble(lon), Double.parseDouble(lat), baiduKey);
                } else {
                    address = positionService.getAddressByOSM(Double.parseDouble(lat), Double.parseDouble(lon));
                }
            }

            if (StrUtil.isBlank(address)) {
                address = PlatformConstant.foreignURL + lat + "," + lon;
                // 国内
                if (isChina(lang)) {
                    address = PlatformConstant.interiorURL + PlatformConstant.latStr + lat + "&" + PlatformConstant.lngStr + lon;
                }
            }

            addressMap.put(key, address);
        }

        return addressMap;
    }


    /**
     * 批量远程获取地址缓存,可能被过滤掉一部分
     *
     * @param addressVOList
     * @return
     */
    @Override
    public Map<String, String> getAddressCacheBatch(List<AddressVO> addressVOList) {
        if (addressVOList.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, String> addressCacheMap = new HashMap<>();
        String s = HttpUtil.post(gpsCacheBatchUrl, JSON.toJSONString(addressVOList), addressVOList.size() * 3000);
        log.info("远程获取地址接口调用结果: {}", s);
        JSONObject jsonObject = JSONObject.parseObject(s);
        int code = jsonObject.getIntValue("code");
        if (code == 200) {
            JSONArray dataArr = jsonObject.getJSONArray("data");
            for (Object o : dataArr) {
                try {
                    JSONObject dataObj = (JSONObject) o;
                    String lon = dataObj.getString("lon");
                    String lat = dataObj.getString("lat");
                    String address = dataObj.getString("address");
                    if (StrUtil.isNotBlank(address)) {
                        addressCacheMap.put(lon + "," + lat, address); // 经度 - 纬度
                    }
                } catch (Exception ex) {
                    log.error("远程获取地址接口调用异常: {}", ex.getMessage(), ex); // 某个地址反序列化异常不能影响其他地址，但源头返回需要排除null
                }
            }
        }
        return addressCacheMap;
    }

    @Override
    public String getAddress(Double lon, Double lat, String geoKey) {
        AddressPosition addressPosition = new AddressPosition().setLon(lon).setLat(lat);
        //google 地址解析
        return AddressParserFactory.getAddressByPlatformType(addressPosition, AddressParseEnum.GOOGLE.getPlatformType());
    }

    public static void main(String[] args) {
        String url = "https://www.gpsnow.net/gpsapi/cache/gps/save";


        CacheGpsSitVO cacheGpsSitVO = new CacheGpsSitVO();
        cacheGpsSitVO.setLon(String.valueOf(113.434427D));
        cacheGpsSitVO.setLat(String.valueOf(23.168105D));
        cacheGpsSitVO.setAddress("广东省广州市黄埔区科学大道121号科城大厦内%2C海明轩红木古典家具艺术会所南61米");
        cacheGpsSitVO.setMapType("M1");
        String jsonString = JSONObject.toJSONString(cacheGpsSitVO);
        String respJson = HttpUtil.post(url, jsonString, 3000);
        JSONObject jsonObject1 = JSON.parseObject(respJson, JSONObject.class);
        log.info("接口调用结果: {}", respJson);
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

    private GeoKeyDto getGeoKeyPriority(Long entId) {
        // todo 目前仅针对国外做的处理，后续迭代优化
        Integer platformCode = 2;
        // geoKey获取优先级：谷歌>pickPoint>百度>腾讯
        String parsePlatforms = "2,5,3,1,6";
        List<Integer> parsePlatformList = StringUtil.getIntegerList(parsePlatforms);
        for (Integer addressParsePlatform : parsePlatformList) {
            JsonResult<GeoKeyDto> customGeoKey = remoteGeoKeyService.getCustomGeoKey(entId, platformCode, addressParsePlatform);

            GeoKeyDto geoKeyDto = Optional.ofNullable(customGeoKey)
                    .map(JsonResult::getData)
                    .orElse(null);

            if (Objects.nonNull(geoKeyDto)) {
                return geoKeyDto;
            }
        }
        return null;
    }

    //是否国内
    private boolean isChina(String lang) {
        return lang.toLowerCase().contains("cn");
    }
}
