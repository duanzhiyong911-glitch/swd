package com.swd.ljdw.user.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.SysConstant;
import com.swd.ljdw.user.service.MapService;
import com.swd.ljdw.user.service.PositionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;

@Slf4j
@Service("mapService")  
public class MapServiceImpl implements MapService {

	@Value("${gpscache.url}")
	private String gpsCacheUrl;

	@Value("${spring.profiles.active}")
	private String profile;

	@Autowired
	private PositionService positionService;

	private String baiduKey="8QbITGGmBSGZdMpklHsmV2GWjIRo8gdT";

	@PostConstruct
	private void check(){
		double lat=23.172127;
		double lon=113.446790;
		String requestUrl = getRequestUrl(lon,lat);
		try{
			String s = HttpUtil.get(requestUrl,3000);
			log.info("地址解析库连接成功！返回信息为：{}",s);
		}catch (Exception e){
			log.error("地址解析库连接成功！返回信息为：{}",e);
		}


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
	
	@Override
	public String getAddress(Double lon, Double lat) {
		String result=null;
        try {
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
                if(! SysConstant.PROFILE_ABROAD.equals(profile)){
                    result=	getAddressByBaidu(lon,lat);
                }else{
                    result = positionService.getAddressByOSM(lat,lon);
                }
            }
            if(CharSequenceUtil.isBlank(result)){
                result ="位置描述失败";
            }
        } catch (Exception e) {
          log.error("位置描述失败",e);
        }
        return result;
	}

	/**
	 * 通过百度api 查询
	 *
	 * @param lon 经度
	 * @param lat 维度
	 * @return 地址
	 */
	private String getAddressByBaidu(double lon,double lat){
        try {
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
            }
        } catch (Exception e) {
			log.error("位置描述失败",e);
        }
        return null;
	}
}  