package com.swd.ljdw.base.core.service.address;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.AddrParsePlatformConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * @author zcone
 */
@Component
@Slf4j
public class AddressParserByGoogle implements AddressParser {

    AddressParserByGoogle(){
        super();
        addressParserMap.put(AddrParsePlatformConstant.MAP_GOOGLE, this);
    }

    @Override
    public int getAddressParsePlatform() {
        return AddrParsePlatformConstant.MAP_GOOGLE;
    }

    /**
     * 根据谷歌接口获取详细地址
     */
    @Override
    public String getAddressByPlatform(Double lon, Double lat, String geoKey) {
        String address = "";
        if (StringUtils.isNotBlank(geoKey)) {
            String url = String.format("%s?latlng=%s,%s&key=%s", PlatformConstant.googleTakeAddressURL, lat, lon, geoKey);
            try {
                String result = HttpUtil.get(url, 3000);
                if (StringUtils.isNotBlank(result)) {
                    JSONObject jsonObject = JSON.parseObject(result);
                    JSONArray results = jsonObject.getJSONArray("results");
                    if (results.size() > 0) {
                        address = results.getJSONObject(0).getString("formatted_address");
                    }
                }
            } catch (Exception e) {
                log.error("调用谷歌接口解析地址异常,lon={},lat={},geoKey={}", lon, lat, geoKey, e);
            }
        }
        return address;
    }
}
