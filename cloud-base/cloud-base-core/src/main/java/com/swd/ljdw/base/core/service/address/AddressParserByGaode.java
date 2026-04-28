package com.swd.ljdw.base.core.service.address;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.AddrParsePlatformConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * @author zcone
 */
@Slf4j
@Component
public class AddressParserByGaode implements AddressParser {

    AddressParserByGaode(){
        super();
        addressParserMap.put(AddrParsePlatformConstant.MAP_GAODE, this);
    }

    @Override
    public int getAddressParsePlatform() {
        return AddrParsePlatformConstant.MAP_GAODE;
    }

    /**
     * 根据高德接口获取详细地址
     */
    @Override
    public String getAddressByPlatform(Double lon, Double lat, String geoKey) {
        String address = "";
        if (StringUtils.isNotBlank(geoKey)) {
            String url = String.format("%s?key=%s&location=%s,%s", PlatformConstant.gaodeTakeAddressURL, geoKey, lat, lon);
            try {
                String result = HttpUtil.get(url, 3000);
                if (StringUtils.isNotBlank(result)) {
                    JSONObject jsonObject = JSON.parseObject(result);
                    String status = jsonObject.getString("status");
                    if ("1".equals(status)) {
                        JSONObject regeocode = jsonObject.getJSONObject("regeocode");
                        Object formattedAddress = regeocode.get("formatted_address");
                        // 高德在解析不出来地址时，会默认返回空数组，这里要多加一层判断
                        if (formattedAddress instanceof String) {
                            address = formattedAddress.toString();
                        }
                    }
                    return address;
                }
            } catch (Exception e) {
                log.error("调用高德接口解析地址异常,geoKey={},lon={},lat={}", geoKey, lon, lat, e);
            }
        }
        return address;
    }

}
