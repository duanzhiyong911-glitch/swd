package com.swd.ljdw.base.core.service.address;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.AddrParsePlatformConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author zcone
 */
@Component
public class AddressParserByPickPoint implements AddressParser {

    AddressParserByPickPoint(){
        super();
        addressParserMap.put(AddrParsePlatformConstant.MAP_POICKPOINT, this);
    }

    @Override
    public int getAddressParsePlatform() {
        return AddrParsePlatformConstant.MAP_POICKPOINT;
    }

    /**
     * 根据pickPoint接口获取详细地址
     */
    @Override
    public String getAddressByPlatform(Double lon, Double lat, String geoKey) {
        String address = "";
        if (StringUtils.isNotBlank(geoKey)) {
            String url = String.format("%s?key=%s&lat=%s&lon=%s", PlatformConstant.pickPointTakeAddressURL, geoKey, lat, lon);
            String result = HttpUtil.get(url, 3000);
            if (StringUtils.isNotBlank(result)) {
                JSONObject jsonObject = JSON.parseObject(result);
                address = Objects.nonNull(jsonObject) ? jsonObject.getString("display_name") : "";
            }
        }
        return address;
    }

}
