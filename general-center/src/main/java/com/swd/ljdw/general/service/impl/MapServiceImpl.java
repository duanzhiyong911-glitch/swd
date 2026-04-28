package com.swd.ljdw.general.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.user.RemoteGeoKeyService;
import com.swd.ljdw.api.pojo.user.userdto.GeoKeyDto;
import com.swd.ljdw.base.core.service.address.AddressParser;
import com.swd.ljdw.base.core.service.address.AddressParserHandler;
import com.swd.ljdw.commons.constant.AddrParsePlatformConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.constant.SysConstant;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.api.taobao.PointDto;
import com.swd.ljdw.general.entity.pojo.AddressVO;
import com.swd.ljdw.general.feign.PositionService;
import com.swd.ljdw.general.service.MapService;
import com.swd.ljdw.general.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Map service.
 *
 * @author icxx
 * @version 1.0
 * @since 2023 -03-14 10:26:44
 */
@Service
@Slf4j
public class MapServiceImpl implements MapService {

    /**
     * The Gps cache url.
     */
    @Value("${gpscache.url}")
    private String gpsCacheUrl;
    /**
     * The Profiles.
     */
    @Value("${client.profiles.active}")
    private String profiles;

    @Autowired
    RemoteGeoKeyService remoteGeoKeyService;
    @Autowired
    PositionService positionService;
    @Value("${gpscache.batch-url}")
    private String gpsCacheBatchUrl;
    @Value("${spring.profiles.active}")
    private String profile;

    /**
     * The Baidu key.
     */
    private final String baiduKey="8QbITGGmBSGZdMpklHsmV2GWjIRo8gdT";

    /**
     * The Osm take address url.
     */
    private final String osmTakeAddressURL = "https://nominatim.openstreetmap.org/reverse";

    /**
     * Check.
     */
    @PostConstruct
    private void check(){
        double lat=23.172127;
        double lon=113.446790;
        String requestUrl = getRequestUrl(lon,lat);
        log.info("requestUrl:{}", requestUrl);
        String s = HttpUtil.get(requestUrl,3000);
        log.info("地址解析库连接成功！返回信息为：{}",s);
    }

    /**
     * Get request url string.
     *
     * @param lon the lon
     * @param lat the lat
     * @return the string
     */
    private String getRequestUrl(Double lon, Double lat){
        String paramLon = fillZero(lon);
        String paramLat = fillZero(lat);
        return  CharSequenceUtil.format(gpsCacheUrl,paramLon,paramLat) ;
    }

    /**
     * Fill zero string.
     *
     * @param d the d
     * @return the string
     */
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

    @Override
    public String getAddress(Double lon, Double lat) {
        String result = null;
        if(lon == null || lat == null){
            return "位置描述失败";
        }
        String requestUrl = getRequestUrl(lon,lat);
        try {
            String s = HttpUtil.get(requestUrl,3000);
            JSONObject jsonObject = JSONObject.parseObject(s);
            int code = jsonObject.getIntValue("code");
            if(code == 200){
                JSONObject data = jsonObject.getJSONObject("data");
                result = data.getString("address");
            }
        }catch (Exception e){
            log.info("地址解析库连接失败！");
        }

        if(CharSequenceUtil.isBlank(result)){
            // develop：开发环境； internal：国内环境；abroad：国外环境
            if(Objects.equals("abroad", profiles)){
                result = getAddressByOSM(lat,lon);
            }else {
                result=	getAddressByBaidu(lon,lat);
            }
        }
        if(CharSequenceUtil.isBlank(result)){
            result ="位置描述失败";
        }
        return result;
    }

    @Override
    public List<String> getAddress(List<JSONObject> pointDtoList) {
        if (CollectionUtils.isEmpty(pointDtoList) || pointDtoList.size() > 500) {
            return null;
        }
        List<String> addressList = new ArrayList<>();
        for (JSONObject jsonObject : pointDtoList) {
            PointDto pointDto = JSONObject.toJavaObject(jsonObject, PointDto.class);
            String address = getAddress(pointDto.getLon(), pointDto.getLat());
            addressList.add(address);
        }
        return addressList;
    }

    /**
     * Get address by osm string.
     *
     * @param lat the lat
     * @param lon the lon
     * @return the string
     */
    private String getAddressByOSM(Double lat, Double lon){

        String url = String.format("%s?format=geocodejson&lat=%s&lon=%s", osmTakeAddressURL, lat, lon);
        String result = HttpUtil.get(url);
        try{
            JSONObject jsonObject = JSON.parseObject(result);
            String label = jsonObject.getJSONArray("features").getJSONObject(0).getJSONObject("properties").getJSONObject("geocoding").getString("label");
            List<String> addr = Arrays.asList(label.split(","));
            Collections.reverse(addr);
            return addr.stream().map(v -> v.trim()).collect(Collectors.joining());
        }catch (Exception e){
            e.printStackTrace();
            System.out.println("请求osm接口失败！");
        }
        return "";
    }

    /**
     * 通过百度api 查询
     *
     * @param lon 经度
     * @param lat 维度
     * @return 地址 string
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