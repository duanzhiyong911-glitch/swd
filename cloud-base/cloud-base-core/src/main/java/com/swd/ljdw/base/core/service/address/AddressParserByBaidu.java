package com.swd.ljdw.base.core.service.address;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.AddrParsePlatformConstant;
import org.springframework.stereotype.Component;

/**
 * @author zcone
 */
@Component
public class AddressParserByBaidu implements AddressParser {

    AddressParserByBaidu(){
        super();
        addressParserMap.put(AddrParsePlatformConstant.MAP_BAIDU, this);
    }

    @Override
    public int getAddressParsePlatform() {
        return AddrParsePlatformConstant.MAP_BAIDU;
    }

    /**
     * 根据百度接口获取详细地址
     */
    @Override
    public String getAddressByPlatform(Double lon, Double lat, String geoKey) {
        String coordTypeStr = "wgs84ll";
        String urlTmp = "https://api.map.baidu.com/reverse_geocoding/v3/?ak={}&extensions_poi=1&output=json&coordtype={}&location={},{}";
        String url = CharSequenceUtil.format(urlTmp, geoKey, coordTypeStr,lat, lon);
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

}
